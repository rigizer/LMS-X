#!/usr/bin/env python3
"""같은 대상에 요청이 겹쳐도 서버 오류가 없고 조회수 등이 빠지지 않는지 확인하는 스크립트 (표준 라이브러리만 사용).

데모 데이터를 넣은 로컬 서버에서 실행한다. 확인용 글이 남으므로 운영 서버에서는 실행하지 않는다.
조회수와 로그인 기록을 세므로 다른 점검과 동시에 실행하지 않는다.
security_check.py는 일부 계정의 로그인을 10분 동안 막으므로 그보다 먼저 실행한다.
환경변수는 smoke.py와 같다. 원인과 해결 방법은 docs/troubleshooting/concurrent-update.md를 참고한다.

사용법
  python3 scripts/concurrency_check.py
"""
import concurrent.futures
import datetime
import http.client
import json
import os
import random
import re
import sys
import threading
import time
import urllib.parse

import smoke
from smoke import CTX, Client, check

THREADS = 16
ROUNDS = 10
PASSWORD = os.environ.get("DEMO_PASSWORD")
TAG = "동시" + time.strftime("%m%d%H%M%S")
FORM = {"Content-Type": "application/x-www-form-urlencoded; charset=UTF-8"}


def view(client, path):
    return lambda: client.raw("GET", CTX + path)[0].status


def send(client, path, fields=None):
    body = urllib.parse.urlencode({"_csrf": client.token(), **(fields or {})})
    return lambda: client.raw("POST", CTX + path, body, FORM)[0].status


def upload(client, path, fields, name):
    """작은 첨부파일 하나를 함께 보낸다."""
    mark, out = "----concurrency", b""
    for k, v in {"_csrf": client.token(), **fields}.items():
        out += f'--{mark}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n'.encode()
    out += (f'--{mark}\r\nContent-Disposition: form-data; name="{name}"; filename="추가.txt"\r\n'
            f"Content-Type: text/plain\r\n\r\nextra\r\n--{mark}--\r\n").encode()
    return lambda: client.raw("POST", CTX + path, out, {"Content-Type": f"multipart/form-data; boundary={mark}"})[0].status


def together(jobs):
    """모든 요청을 준비한 뒤 동시에 보내고 상태 코드를 순서대로 돌려준다."""
    gate = threading.Barrier(len(jobs))

    def run(job):
        gate.wait()
        try:
            return job()
        except (OSError, http.client.HTTPException):
            return 599
    with concurrent.futures.ThreadPoolExecutor(len(jobs)) as pool:
        return list(pool.map(run, jobs))


def report(name, codes):
    errors = [c for c in codes if c >= 500]
    print(f"  {name} : 요청 {len(codes)}건, 서버 오류 {len(errors)}건 ({len(errors) / len(codes):.1%})")
    check("동시", f"{name} 서버 오류 없음", not errors, f"{len(errors)}건")


def count(client, path):
    """상세 화면의 조회수. 이 조회도 1회로 센다."""
    return int(re.search(r'<td width="40%">\s*(\d+)\s*</td>', client.text(path))[1])


def login(role, account, level):
    client = Client(role)
    if not client.login(account, PASSWORD, level):
        sys.exit("로그인할 수 없습니다 : " + account)
    return client


def notices(s1, s2, teacher, manager):
    print("공지사항 조회")
    manager.post("/auth/manager/lmsNotice/insertLmsNoticeOne", {"accountId": "manager01", "lmsNoticeWriter": "남기훈", "lmsNoticeTitle": TAG, "lmsNoticeContent": "점검"})
    no = manager.newest("/auth/manager/lmsNotice/lmsNoticeList/1", r"lmsNoticeOne/(\d+)")
    path = "/auth/%s/lmsNotice/lmsNoticeOne/" + str(no)
    before = count(manager, path % "manager")
    jobs = [view(c, path % role) for c, role in ((s1, "student"), (s2, "student"), (teacher, "teacher"), (manager, "manager"))] * (THREADS // 4)
    codes = [c for _ in range(ROUNDS) for c in together(jobs)]
    report("공지사항 조회", codes)
    added = count(manager, path % "manager") - before - 1
    check("동시", "공지사항 조회수", added == len(codes), f"조회 {len(codes)}회, 증가 {added}회")
    manager.post(f"/auth/manager/lmsNotice/deleteLmsNoticeOne/{no}")


def notes(student, teacher, manager):
    print("쪽지 첫 조회")
    people = {"student": (student, "student01", "김태겸"), "teacher": (teacher, "teacher01", "강은정"), "manager": (manager, "manager01", "남기훈")}
    for sender, receiver in (("manager", "student"), ("student", "teacher"), ("teacher", "manager")):
        (source, _, _), (target, target_id, target_name) = people[sender], people[receiver]
        base, codes, read = f"/auth/{receiver}/note", [], 0
        for _ in range(ROUNDS):
            source.post(f"/auth/{sender}/note/insertNote", {"noteReceiverId": target_id, "noteReceiverName": target_name, "noteTitle": TAG, "noteContent": "점검"})
            no = target.newest(f"{base}/noteReceiveList/1", r"noteReceiveOne/(\d+)")
            row = lambda: smoke.cells(target.text(f"{base}/noteReceiveList/1"), f'noteReceiveOne/{no}"')
            unread = {"!", "N"} & set(row())
            codes += together([view(target, f"{base}/noteReceiveOne/{no}")] * THREADS)
            read += bool(unread and {"읽음", "Y"} & set(row()))
        report(f"{target.role} 쪽지 조회", codes)
        check("동시", f"{target.role} 쪽지 읽음 표시", read == ROUNDS, f"{ROUNDS}건 중 {read}건")


def logins(manager):
    print("로그인")
    today = datetime.date.today().isoformat()
    logs = lambda: sum(int(v) for r in json.loads(manager.get("/auth/manager/chart/latestLoginLog")[1]) if today in map(str, r.values()) for v in r.values() if str(v).isdigit())
    before, codes = logs(), []
    for account, level in [(f"student{n:02d}", 1) for n in range(3, 12)] + [("teacher02", 2), ("teacher03", 2), ("manager02", 3), ("manager03", 3)]:
        guests = [Client("비로그인") for _ in range(THREADS)]
        codes += together([send(g, "/login", {"accountId": account, "accountPw": PASSWORD, "accountLevel": level}) for g in guests])
    report("로그인", codes)
    added = logs() - before
    check("동시", "로그인 기록", added == len(codes), f"로그인 {len(codes)}회, 기록 {added}건")


def questions(s1, s2, teacher, manager):
    print("질문 조회 중 답변과 삭제")
    q, tq, mq = "/auth/student/lecture/1/qna", "/auth/teacher/lecture/1/question", "/auth/manager/lecture/1/question"

    def write():
        s1.post(f"{q}/insertQna", {"lectureNo": 1, "questionTitle": TAG, "questionContent": "점검", "questionPassword": ""}, [("questionFile", "질문.txt", b"extra", "text/plain")])
        return s1.newest(f"{q}/qnaList/1", r"qnaOne/(\d+)")
    no = write()
    one = f"{tq}/questionOne/{no}"
    views = [view(s2, f"{q}/qnaOne/{no}/1"), view(teacher, f"{one}/1")] * (THREADS // 4)
    before, codes, expected = count(teacher, f"{one}/1"), [], 0
    for _ in range(ROUNDS):
        codes += together(views + [send(teacher, f"{one}/insertTeacherQuestionComment", {"questionNo": no, "questionCommentContent": TAG})] * (THREADS // 2))
        expected += len(views)
    report("질문 조회와 답변 등록", codes)
    added = count(teacher, f"{one}/1") - before - 1
    check("동시", "질문 조회수", added == expected, f"조회 {expected}회, 증가 {added}회")
    codes = []
    for _ in range(ROUNDS):
        no = write()
        codes += together([view(s2, f"{q}/qnaOne/{no}/1")] * (THREADS - 1) + [send(manager, f"{mq}/deleteQuestion/{no}")])
        check("동시", "질문 삭제", s1.raw("GET", f"{CTX}{q}/qnaOne/{no}/1")[0].status == 404, "삭제되지 않음")
    report("질문 조회와 삭제", codes)
    # 학생은 댓글이 없을 때만, 운영자는 댓글이 있어도 삭제할 수 있다
    for name, client, base in (("학생", s1, q), ("운영자", manager, mq)):
        codes, wrong = [], 0
        for n in range(ROUNDS * 2):
            no = write()
            reply = [send(teacher, f"{tq}/questionOne/{no}/insertTeacherQuestionComment", {"questionNo": no, "questionCommentContent": TAG}),
                     send(s2, f"{q}/qnaOne/{no}/insertStduentQuestionComment", {"questionNo": no, "questionCommentContent": TAG})] * 3
            if client is manager:
                codes += [reply[0](), reply[1]()]
                mine, theirs = sorted(int(c) for c in set(re.findall(r"deleteQuestionComment/(\d+)", manager.text(f"{mq}/questionOne/{no}/1"))))
                reply = reply[:2] + [send(teacher, f"{tq}/questionOne/{no}/updateQuestionComment/{mine}", {"questionCommentNo": mine, "questionNo": no, "questionCommentContent": TAG})] * 3
                reply += [send(s2, f"{q}/qnaOne/{no}/updateStduentQuestionComment", {"questionCommentNo": theirs, "questionNo": no, "questionCommentContent": TAG})] * 3
                reply += [send(s2, f"{q}/qnaOne/{no}/deleteQuestionComment/{theirs}"), send(manager, f"{mq}/questionOne/{no}/deleteQuestionComment/{mine}")]
            jobs = reply + [send(client, f"{base}/deleteQuestion/{no}")]
            order = random.sample(range(len(jobs)), len(jobs))
            found = dict(zip(order, together([jobs[i] for i in order])))
            deleted = s1.raw("GET", f"{CTX}{q}/qnaOne/{no}/1")[0].status == 404
            wrong += found[len(reply)] != (302 if deleted else 409) or (client is manager and not deleted)
            codes += found.values()
        report(f"{name}의 질문 삭제와 댓글 저장", codes)
        check("동시", f"{name}의 질문 삭제 결과", not wrong, f"응답과 다른 질문 {wrong}건")


def archives(s1, teacher):
    print("강좌 자료 조회 중 삭제")
    t, codes = "/auth/teacher/lecture/1/archive", []
    for _ in range(ROUNDS):
        teacher.post(f"{t}/insertArchive", {"lectureNo": 1, "accountId": "teacher01", "lectureArchiveWriter": "강은정", "lectureArchiveTitle": TAG, "lectureArchiveContent": "점검"},
                     [("lectureArchiveFileList", "자료.txt", b"extra", "text/plain")])
        no = teacher.newest(f"{t}/archiveList/1", r"archiveOne/(\d+)")
        file = re.search(r"/resource/archiveFile/([0-9a-f]{32}\.\w+)", teacher.text(f"{t}/archiveOne/{no}"))[1]
        jobs = [view(s1, f"/auth/student/lecture/1/archive/archiveOne/{no}"), send(s1, f"/auth/student/lecture/archive/archiveFileCount/{file}")] * (THREADS // 2)
        codes += together(jobs[:-1] + [send(teacher, f"{t}/deleteArchive/{no}")])
        check("동시", "강좌 자료 삭제", teacher.raw("GET", f"{CTX}{t}/archiveOne/{no}")[0].status == 404, "삭제되지 않음")
    report("강좌 자료 조회, 내려받기와 삭제", codes)


def submits(student, teacher):
    print("과제와 답안 저장")
    s, r = "/auth/student/lecture/1/report", "/auth/teacher/lecture/1/report/reportOne/2"
    no = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', student.text(f"{s}/updateReport/2"))[1]
    save = lambda n: send(student, f"{s}/updateReport", {"lectureNo": 1, "reportNo": 2, "reportSubmitNo": no, "reportSubmitTitle": f"{TAG} {n}", "reportSubmitContent": "점검"})
    codes = []
    for n in range(ROUNDS):
        point = send(teacher, f"{r}/updateReportSubmit/{no}", {"reportSubmitPoint": 50 + n, "reportSubmitFeedback": TAG})
        codes += together([save(i) for i in range(THREADS - 1)] + [point])
    report("과제 저장과 채점", codes)
    page = teacher.text(f"{r}/reportSubmitOne/{no}")
    check("동시", "마지막 채점 결과 유지", re.search(rf"\b{50 + ROUNDS - 1}\b", page) and TAG in page, "점수 없음")
    x, codes = "/auth/student/lecture/test/updateAnswersheet", []
    for _ in range(ROUNDS):
        codes += together([send(student, x, {"multiplechoiceNo": 1, "lectureNo": 1, "answerSelect": 1 + i % 5}) for i in range(THREADS)])
    report("답안 저장", codes)
    student.post(x, {"multiplechoiceNo": 1, "lectureNo": 1, "answerSelect": 1})


def first_submits(student):
    print("과제 첫 제출")
    s, codes, wrong = "/auth/student/lecture/1/report", [], False
    form = {"lectureNo": 1, "reportNo": 2, "reportSubmitTitle": TAG, "reportSubmitContent": "점검"}
    for _ in range(ROUNDS):
        found = together([upload(student, f"{s}/insertReport", form, "reportSubmitFileList")] * (THREADS // 2))
        files = set(re.findall(r"/resource/reportSubmitFile/([0-9a-f]{32}\.\w+)", student.text(f"{s}/reportOne/2")))
        codes += found
        if found.count(302) != 1 or found.count(409) != len(found) - 1 or len(files) != 1:
            wrong = True
            break
        no = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', student.text(f"{s}/updateReport/2"))[1]
        student.post(f"{s}/2/deleteReport/{no}")
    report("과제 첫 제출", codes)
    check("동시", "과제는 한 번만 제출", not wrong, "응답이나 첨부파일이 한 건이 아님")


def deletes(s1, s2, teacher, manager):
    """글과 첨부파일을 함께 잠그는 요청이 겹쳐도 교착 상태가 되지 않는지 확인한다."""
    print("수정, 내려받기와 삭제")
    files = lambda name: [(name, f"{n}.txt", b"extra", "text/plain") for n in range(3)]
    s, q, t = "/auth/student/lecture/1/report", "/auth/student/lecture/1/qna", "/auth/teacher/lecture/1/archive"
    saved = lambda client, path, folder: sorted(set(re.findall(rf"/resource/{folder}/([0-9a-f]{{32}}\.\w+)", client.text(path))))[:3]
    codes, left = {"과제": [], "질문": [], "강좌 자료": [], "운영자의 강좌 자료": []}, 0

    def run(name, client, folder, uuids, jobs):
        nonlocal left
        random.shuffle(jobs)
        codes[name] += together(jobs)
        left += any(client.raw("GET", f"{CTX}/resource/{folder}/{u}")[0].status != 404 for u in uuids)
    for _ in range(ROUNDS * 2):
        form = {"lectureNo": 1, "reportNo": 2, "reportSubmitTitle": TAG, "reportSubmitContent": "점검"}
        s1.post(f"{s}/insertReport", form, files("reportSubmitFileList"))
        no = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', s1.text(f"{s}/updateReport/2"))[1]
        uuids = saved(s1, f"{s}/reportOne/2", "reportSubmitFile")
        run("과제", s1, "reportSubmitFile", uuids,
            [send(s1, f"/auth/student/lecture/report/reportSubmitFileCount/{u}") for u in uuids] * 3
            + [send(s1, f"/auth/student/lecture/report/deleteReportSubmitFileOne/{uuids[0]}")] * 2
            + [upload(s1, f"{s}/updateReport", {**form, "reportSubmitNo": no}, "reportSubmitFileList")] * 2
            + [send(s1, f"{s}/2/deleteReport/{no}")])

        form = {"lectureNo": 1, "questionTitle": TAG, "questionContent": "점검", "questionPassword": ""}
        s1.post(f"{q}/insertQna", form, files("questionFile"))
        no = s1.newest(f"{q}/qnaList/1", r"qnaOne/(\d+)")
        uuids = saved(s1, f"{q}/qnaOne/{no}/1", "questionFile")
        run("질문", s1, "questionFile", uuids,
            [send(s2, f"/auth/student/lecture/qna/studentQnaFileCount/{u}") for u in uuids] * 2
            + [send(teacher, f"/auth/teacher/lecture/1/question/questionSubmitFileCount/{u}") for u in uuids]
            + [send(s1, f"/auth/student/lecture/qna/deleteQnaFileOne/{uuids[0]}")] * 2
            + [upload(s1, f"{q}/updateQna/{no}", {**form, "questionNo": no}, "questionFile")] * 3
            + [send(s1, f"{q}/deleteQuestion/{no}")])

        form = {"lectureNo": 1, "accountId": "teacher01", "lectureArchiveWriter": "강은정", "lectureArchiveTitle": TAG, "lectureArchiveContent": "점검"}
        teacher.post(f"{t}/insertArchive", form, files("lectureArchiveFileList"))
        no = teacher.newest(f"{t}/archiveList/1", r"archiveOne/(\d+)")
        uuids = saved(teacher, f"{t}/archiveOne/{no}", "archiveFile")
        run("강좌 자료", teacher, "archiveFile", uuids,
            [send(s2, f"/auth/student/lecture/archive/archiveFileCount/{u}") for u in uuids] * 2
            + [send(teacher, f"{t}/archiveSubmitFileCount/{u}") for u in uuids]
            + [send(teacher, f"{t}/deleteArchiveFileOne/{uuids[0]}")] * 2
            + [upload(teacher, f"{t}/updateArchive", {**form, "lectureArchiveNo": no}, "lectureArchiveFileList")] * 3
            + [send(teacher, f"{t}/deleteArchive/{no}")])

        teacher.post(f"{t}/insertArchive", form, files("lectureArchiveFileList"))
        no = teacher.newest(f"{t}/archiveList/1", r"archiveOne/(\d+)")
        uuids = saved(teacher, f"{t}/archiveOne/{no}", "archiveFile")
        run("운영자의 강좌 자료", teacher, "archiveFile", uuids,
            [send(manager, f"/auth/manager/lecture/1/archive/archiveFileCount/{u}") for u in uuids] * 2
            + [send(teacher, f"{t}/deleteArchiveFileOne/{uuids[0]}")]
            + [upload(teacher, f"{t}/updateArchive", {**form, "lectureArchiveNo": no}, "lectureArchiveFileList")] * 4
            + [send(teacher, f"{t}/deleteArchive/{no}")]
            + [send(manager, f"/auth/manager/lecture/1/archive/archiveOne/deleteArchive/{no}")] * 2)
    for name, found in codes.items():
        report(f"{name} 수정, 내려받기와 삭제", found)
    check("동시", "글을 삭제하면 첨부파일도 삭제", not left, f"파일이 남은 글 {left}건")


def answers(teacher):
    print("답안 첫 저장 중 문제 삭제")
    t, codes, left = "/auth/teacher/lecture/1/test", [], 0
    takers = [login("학생", f"student{n:02d}", 1) for n in range(3, 9)]
    for _ in range(ROUNDS):
        teacher.post(f"{t}/insertMultiplechoice", {"multiplechoiceQuestion": TAG, "multiplechoiceAnswer": 1, "multiplechoiceScore": 5,
                                                   "multiplechoiceExampleId": [1, 2, 3, 4, 5], "multiplechoiceExampleContent": ["가", "나", "다", "라", "마"]})
        no = teacher.newest(f"{t}/multiplechoiceList/1", r"multiplechoiceOne/(\d+)")
        jobs = [send(c, "/auth/student/lecture/test/insertAnswersheet", {"multiplechoiceNo": no, "lectureNo": 1, "answerSelect": 1}) for c in takers] * 2
        jobs.append(send(teacher, f"{t}/deleteMultiplechoice/{no}"))
        random.shuffle(jobs)
        codes += together(jobs)
        left += teacher.newest(f"{t}/multiplechoiceList/1", r"multiplechoiceOne/(\d+)") == no
    report("답안 첫 저장과 문제 삭제", codes)
    check("동시", "문제 삭제", not left, f"삭제되지 않은 문제 {left}건")


def approvals(manager):
    print("수강 승인")
    total, codes, wrong = 3, [], []
    second = login("운영자", "manager02", 3)
    students = [f"student{n:02d}" for n in range(3, 11)]
    applicants = [login("학생", s, 1) for s in students]
    day = lambda n: (datetime.date.today() + datetime.timedelta(days=n)).isoformat()
    base = "/auth/manager/lecture"
    for n in range(ROUNDS):
        manager.post(f"{base}/insertLecture", {"lectureName": f"{TAG} {n}", "accountId": "teacher01", "subjectNo": 1, "lectureTotal": total, "textbookIsbn": "9790000000011",
                                               "classroomNo": 1, "lectureStartdate": day(5), "lectureEnddate": day(30)})
        no = manager.newest(f"{base}/lectureList/1", r"lectureOne/(\d+)")
        for c in applicants[2:]:
            c.post("/auth/student/lecture/registrationClass", {"lectureNo": no})
        jobs = [send(m, f"{base}/{no}/updateStudentClassState/{s}/" + urllib.parse.quote("수강중")) for s in students for m in (manager, second)]
        jobs += [send(c, "/auth/student/lecture/registrationClass", {"lectureNo": no}) for c in applicants[:2]]
        random.shuffle(jobs)
        codes += together(jobs)
        states = smoke.cells(manager.text(f"{base}/{no}/studentManagement"))
        if states.count("수강중") != total or states.count("대기") != len(students) - total:
            wrong.append(states.count("수강중"))
    report("수강 승인", codes)
    check("동시", f"정원 {total}명 유지", not wrong, f"승인된 인원 {wrong}")


def main():
    if not PASSWORD:
        sys.exit("환경변수가 필요합니다 : DEMO_PASSWORD")
    s1, s2 = login("학생", "student01", 1), login("학생", "student02", 1)
    teacher, manager = login("강사", "teacher01", 2), login("운영자", "manager01", 3)

    notices(s1, s2, teacher, manager)
    notes(s1, teacher, manager)
    logins(manager)
    questions(s1, s2, teacher, manager)
    archives(s1, teacher)
    submits(s2, teacher)
    first_submits(s1)
    deletes(s1, s2, teacher, manager)
    answers(teacher)
    approvals(manager)

    failed = [r for r in smoke.results if r[4]]
    print(f"\n확인 {len([r for r in smoke.results if r[1] == '확인'])}건, 실패 {len(failed)}건")
    for role, method, path, status, problem in failed:
        print(f"  [{role}] {method} {path} -> {status} {problem}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""다른 사용자의 자원과 허용되지 않은 요청이 거부되는지 확인하는 스크립트 (표준 라이브러리만 사용).

데모 데이터를 새로 넣은 로컬 서버에서 실행한다. 확인용 글과 파일이 남으므로 운영 서버에서는 실행하지 않는다.
환경변수는 smoke.py와 같다. 정상 기능은 smoke.py --write로 확인한다.

사용법
  python3 scripts/security_check.py
"""
import base64
import datetime
import os
import re
import sys
import time

import smoke
from smoke import CTX, Client, WebSocket, check

PNG = base64.b64decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==")
PASSWORD = os.environ.get("DEMO_PASSWORD")
TAG = "보안" + time.strftime("%m%d%H%M%S")
REFUSED = (403, 404)


class Probe(Client):
    """리다이렉트를 따라가지 않고 응답을 그대로 돌려준다."""

    def __init__(self, client):
        super().__init__(client.role)
        self.cookies = client.cookies

    def request(self, method, path, body=None, headers=None, denied_ok=False):
        return self.raw(method, CTX + path, body, headers)


def refused(client, name, path, fields=None, files=None, status=REFUSED):
    """요청이 거부되는지 확인한다. fields가 있으면 POST로 보낸다."""
    probe = Probe(client)
    res, _ = probe.get(path) if fields is None else probe.post(path, fields, files)
    check(client.role, f"{name} 거부", res.status in status, f"{path} -> {res.status}")


def allowed(client, name, path, fields=None, files=None):
    probe = Probe(client)
    res, data = probe.get(path) if fields is None else probe.post(path, fields, files)
    home = (res.getheader("Location") or "").rstrip("/").endswith((CTX, "/login"))
    check(client.role, f"{name} 허용", res.status < 400 and not home, f"{path} -> {res.status}")
    return res, data


def login(role, account, level):
    client = Client(role)
    return client if client.login(account, PASSWORD, level) else sys.exit(f"{account} 로그인에 실패했습니다")


def login_refused(name, account, password, level):
    client = Client("비로그인")
    probe = Probe(client)
    probe.post("/login", {"accountId": account, "accountPw": password, "accountLevel": level})
    home = {1: "/auth/student/index/1", 2: "/auth/teacher/index/1", 3: "/auth/manager/index", 4: "/auth/admin/index/1"}[level]
    res, _ = probe.get(home)
    check("비로그인", f"{name} 거부", res.status == 302 and "/auth/" not in (res.getheader("Location") or ""), str(res.status))


def numbers(client, path, pattern):
    return sorted({int(n) for n in re.findall(pattern, client.text(path))})


def accounts(s1, manager, admin):
    print("가입과 로그인")
    aid = "sec" + time.strftime("%d%H%M%S")
    guest = Client("비로그인")
    form = {
        "accountId": aid, "accountPw": PASSWORD, "accountState": "활성화", "accountLevel": 4, "studentEmail": aid + "@example.com",
        "studentName": TAG, "studentPhone": "010-0000-9999", "studentGender": "남", "studentBirth": "2000-01-01",
        "studentAddressMain": "가상시", "studentAddressSub": "1호"}
    for bad in ("abc", "a/b/c/d", "id'<b>", "가나다라"):
        refused(guest, f"아이디 {bad} 가입", "/student/signup", {**form, "accountId": bad}, status=(400,))
    for bad in ("..", "가/나", "<b>이름"):
        refused(guest, f"이름 {bad} 가입", "/student/signup", {**form, "studentName": bad}, status=(400,))
    guest.post("/student/signup", form)
    for level in (1, 4):
        login_refused(f"승인 전 계정 로그인(권한 {level})", aid, PASSWORD, level)
    check("운영자", "가입 계정은 학생 승인 대기로 등록", aid in manager.text("/auth/manager/student/studentQueueList/1"))
    login_refused("다른 권한으로 로그인", "student01", PASSWORD, 3)
    login_refused("틀린 비밀번호", "student01", PASSWORD + "x", 1)
    refused(s1, "현재 비밀번호 확인 없는 비밀번호 변경", "/auth/pwUpdate/updatePw/changed1234")
    for _ in range(10):
        Probe(guest).post("/login", {"accountId": "student11", "accountPw": "wrong", "accountLevel": 1})
    login_refused("반복 실패한 계정 로그인", "student11", PASSWORD, 1)
    login("학생", "student10", 1)

    print("회원 승인과 탈퇴 대상")
    base = "/auth/manager"
    refused(manager, "강사 계정을 학생으로 승인", f"{base}/student/accessStudent/1/teacher91")
    refused(manager, "운영자 계정을 강사로 승인", f"{base}/teacher/accessTeacher/1/manager91")
    refused(manager, "이미 승인된 계정 거절", f"{base}/student/negativeStudent/student01")
    refused(manager, "운영자 계정 거절", f"{base}/teacher/negativeTeacher/manager02")
    refused(manager, "승인 대기 계정 휴면 해제", f"{base}/student/dormantStudent/1/student92")
    refused(manager, "운영자 계정을 학생으로 탈퇴 처리", f"{base}/student/deleteStudent/1/manager02")
    refused(manager, "관리자 계정을 강사로 탈퇴 처리", f"{base}/teacher/deleteTeacher/1/{os.environ['ADMIN_ID']}")
    refused(admin, "학생 계정을 운영자로 탈퇴 처리", "/auth/admin/deleteManager/1/student02")
    refused(manager, "허용하지 않은 수강 상태", f"{base}/lecture/3/updateStudentClassState/student01/수료")
    refused(manager, "승인 대기가 아닌 수강 신청 취소", f"{base}/lecture/1/updateStudentClassState/student01/취소")
    manager.get(f"{base}/student/negativeStudent/{aid}")
    login("운영자", "manager02", 3)
    allowed(s1, "거부된 처리 이후 기존 계정 사용", "/auth/student/index/1")


def students(s1, s2, s9, teacher, manager):
    print("학생 마이페이지와 쪽지")
    fields = {"studentId": "student01", "studentEmail": "student02@example.com", "studentName": TAG, "studentPhone": "010-0000-1002",
              "studentGender": "여", "studentBirth": "1998-07-14", "studentAddressMain": "가상시", "studentAddressSub": "2호"}
    s2.post("/auth/student/mypage/updateMypage", fields, [("studentImage", "", b"", "application/octet-stream")])
    check("학생", "다른 학생 정보는 그대로", TAG not in manager.text("/auth/manager/student/studentOne/student01"))
    check("학생", "본인 정보만 수정", TAG in manager.text("/auth/manager/student/studentOne/student02"))
    refused(s2, "이미지가 아닌 프로필 사진", "/auth/student/mypage/updateMypage", fields, [("studentImage", "a.png", b"<html></html>", "image/png")], (400,))
    mypage = "/auth/student/mypage/updateMypageCareerAndLicense"
    license_no = numbers(s1, mypage, r"deleteMypageLicense/(\d+)")[0]
    refused(s2, "다른 학생 자격증 삭제", f"/auth/student/mypage/deleteMypageLicense/{license_no}")
    s2.post("/auth/student/mypage/insertMypageLicense", {"accountId": "student01", "licenseNumber": "S", "licenseName": TAG, "licenseAgency": "가상", "licenseGetdate": "2020-01-01"})
    check("학생", "자격증은 본인 계정에만 추가", TAG in s2.text(mypage) and TAG not in s1.text(mypage))
    note = numbers(s1, "/auth/student/note/noteReceiveList/1", r"noteReceiveOne/(\d+)")[0]
    refused(s2, "다른 사람 쪽지 조회", f"/auth/student/note/noteReceiveOne/{note}")
    refused(s2, "다른 사람 쪽지 삭제", f"/auth/student/note/deleteNote/{note}/receiver")
    allowed(s1, "본인 쪽지 조회", f"/auth/student/note/noteReceiveOne/{note}")

    print("수강")
    for path in ("report/reportList/1", "qna/qnaList/1", "archive/archiveList/1", "notice/noticeList/1", "test/testList"):
        refused(s9, "미수강 강좌", f"/auth/student/lecture/1/{path}")
    refused(s1, "승인 대기 강좌", "/auth/student/lecture/3/qna/qnaList/1")
    allowed(s1, "승인 대기 강좌 신청 내역", "/auth/student/lecture/classOne/3")
    refused(s9, "이미 시작한 강좌 신청", "/auth/student/lecture/registrationClass", {"lectureNo": 1}, status=(400,))
    reg = lambda client, lecture: re.search(r'name="classRegistrationNo"[^>]*value="(\d+)"', client.text(f"/auth/student/lecture/classOne/{lecture}"))[1]
    refused(s2, "다른 학생 수강평 수정", "/auth/student/lecture/updateClassReview", {"classRegistrationNo": reg(s1, 4), "lectureNo": 4, "classRegistrationPoint": 1, "classRegistrationReview": TAG})
    refused(s2, "다른 학생 수강 신청 취소", "/auth/student/lecture/cancelClass", {"classRegistrationNo": reg(s1, 3), "lectureNo": 3, "cancelContent": TAG})

    print("질문")
    q = "/auth/student/lecture/1/qna"
    secret = "과제 제출 관련 문의입니다"
    allowed(s2, "본인 비밀글 조회", f"{q}/qnaOne/2/1/demo")
    _, data = Probe(s1).get(f"{q}/qnaOne/2/1/0")
    check("학생", "비밀번호 없는 비밀글 내용 숨김", secret not in data.decode("utf-8", "replace"))
    refused(s1, "다른 학생 질문 수정", f"{q}/updateQna/2", {"questionNo": 2, "questionTitle": TAG, "questionContent": TAG, "questionPassword": ""}, [("questionFile", "", b"", "application/octet-stream")])
    refused(s1, "다른 학생 질문 수정 화면", f"{q}/updateQna/2/demo")
    refused(s1, "다른 학생 질문 삭제", f"{q}/deleteQuestion/2")
    refused(s2, "다른 학생 댓글 삭제", f"{q}/qnaOne/1/deleteQuestionComment/2/0")
    refused(s2, "다른 학생 댓글 수정", f"{q}/qnaOne/1/updateStduentQuestionComment/0", {"questionCommentNo": 2, "questionNo": 1, "questionCommentContent": TAG})
    refused(s1, "다른 강좌 질문 조회", f"{q}/qnaOne/3/1/0")
    check("학생", "질문이 그대로 유지", secret in s2.text(f"{q}/qnaOne/2/1/demo"))

    print("과제")
    r = "/auth/student/lecture/1/report"
    sub = numbers(teacher, "/auth/teacher/lecture/1/report/reportOne/2", r"reportSubmitOne/([1-9]\d*)")[0]
    form = {"lectureNo": 1, "reportNo": 2, "reportSubmitNo": sub, "reportSubmitTitle": TAG, "reportSubmitContent": TAG}
    empty = [("reportSubmitFileList", "", b"", "application/octet-stream")]
    refused(s1, "다른 학생 과제 수정", f"{r}/updateReport", form, empty)
    refused(s1, "다른 학생 과제 삭제", f"{r}/2/deleteReport/{sub}")
    refused(s1, "다른 강좌 과제 제출", f"{r}/insertReport", {**form, "reportNo": 3}, empty)
    s7 = login("학생", "student07", 1)
    refused(s7, "기간이 지난 과제 제출", f"{r}/insertReport", {**form, "reportNo": 1}, empty)
    refused(s1, "기간이 지난 과제 수정", f"{r}/updateReport", {**form, "reportNo": 1, "reportSubmitNo": 1}, empty)
    check("강사", "과제가 그대로 유지", TAG not in teacher.text(f"/auth/teacher/lecture/1/report/reportOne/2/reportSubmitOne/{sub}"))


def files(s1, s2, s9, teacher, other, manager):
    print("첨부파일")
    q = "/auth/student/lecture/1/qna"
    guest = Client("비로그인")
    form = {"lectureNo": 1, "questionTitle": TAG, "questionContent": TAG, "questionPassword": "1234"}
    for name in ("a.html", "a.svg", "a.jsp", "a.exe", "이름만"):
        refused(s2, f"{name} 첨부", f"{q}/insertQna", form, [("questionFile", name, b"<script></script>", "text/plain")], (400,))
    s2.post(f"{q}/insertQna", form, [("questionFile", "비밀 자료.txt", b"secret", "image/png")])
    no = s2.newest(f"{q}/qnaList/1", r"(?:qnaOne|qnaPassword)/(\d+)")
    path = "/resource/questionFile/" + re.search(r"/resource/questionFile/([0-9a-f]{32}\.\w+)", s2.text(f"{q}/qnaOne/{no}/1/1234"))[1]
    res, data = allowed(s2, "본인 첨부파일", path)
    check("학생", "첨부파일 응답 헤더", data == b"secret" and res.getheader("X-Content-Type-Options") == "nosniff"
          and (res.getheader("Content-Disposition") or "").startswith("attachment"), str(res.getheaders()))
    allowed(teacher, "담당 강좌 첨부파일", path)
    allowed(manager, "첨부파일", path)
    refused(s1, "열지 않은 비밀글 첨부파일", path)
    refused(s9, "미수강 강좌 첨부파일", path)
    refused(other, "담당하지 않는 강좌 첨부파일", path)
    res, _ = Probe(guest).get(path)
    check("비로그인", "첨부파일 거부", res.status == 302 and (res.getheader("Location") or "").endswith("/login"), str(res.status))
    s1.get(f"{q}/qnaOne/{no}/1/1234")
    allowed(s1, "비밀번호를 확인한 비밀글 첨부파일", path)
    refused(s1, "다른 학생 첨부파일 삭제", "/auth/student/lecture/qna/deleteQnaFileOne/" + path.rsplit("/", 1)[1])
    r = "/auth/student/lecture/1/report"
    s2_sub = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', s2.text(f"{r}/updateReport/2"))[1]
    s2.post(f"{r}/updateReport", {"lectureNo": 1, "reportNo": 2, "reportSubmitNo": s2_sub, "reportSubmitTitle": "과제", "reportSubmitContent": "과제"}, [("reportSubmitFileList", "과제.zip", b"zip", "application/zip")])
    path = "/resource/reportSubmitFile/" + re.search(r"/resource/reportSubmitFile/([0-9a-f]{32}\.\w+)", s2.text(f"{r}/reportOne/2"))[1]
    allowed(s2, "본인 과제 파일", path)
    allowed(teacher, "담당 강좌 과제 파일", path)
    refused(s1, "다른 학생 과제 파일", path)
    refused(other, "담당하지 않는 강좌 과제 파일", path)
    for bad in ("/resource/reportSubmitFile/", "/resource/reportSubmitFile/default.png", "/resource/questionFile/" + "0" * 32 + ".txt",
                "/resource/mypageImage/%2e%2e/reportSubmitFile/" + path.rsplit("/", 1)[1]):
        refused(s1, "등록되지 않은 파일 주소", bad, status=(400, 403, 404))
    allowed(s1, "기본 프로필 이미지", "/resource/mypageImage/default.png")


def teachers(teacher, other, s1, s9):
    print("강사")
    t = "/auth/teacher/lecture/1"
    for path in ("", "/report/reportList/1", "/question/questionList/1", "/student/studentList/1", "/test/answersheetList", "/archive/archiveList/1"):
        refused(other, "담당하지 않는 강좌", t + path)
    notice = numbers(other, "/auth/teacher/lecture/2/notice/noticeList/1", r"noticeOne/(\d+)")[0]
    archive = numbers(other, "/auth/teacher/lecture/2/archive/archiveList/1", r"archiveOne/(\d+)")[0]
    sub = numbers(other, "/auth/teacher/lecture/2/report/reportOne/3", r"reportSubmitOne/([1-9]\d*)")[0]
    for name, path in (("공지 조회", f"notice/noticeOne/{notice}"), ("공지 삭제", f"notice/deleteNotice/{notice}"), ("자료 조회", f"archive/archiveOne/{archive}"),
                       ("자료 삭제", f"archive/deleteArchive/{archive}"), ("과제 조회", "report/reportOne/3"), ("과제 제출 조회", f"report/reportOne/3/reportSubmitOne/{sub}"),
                       ("질문 조회", "question/questionOne/3/1"), ("학생 조회", "student/studentOne/student09/-1/-1")):
        refused(teacher, f"다른 강좌 {name}", f"{t}/{path}")
    refused(teacher, "다른 강좌 과제 채점", f"{t}/report/reportOne/3/updateReportSubmit/{sub}", {"reportSubmitPoint": 1, "reportSubmitFeedback": TAG})
    refused(teacher, "다른 강좌 공지 수정", f"{t}/notice/updateNotice/{notice}", {"lectureNo": 2, "lectureNoticeNo": notice, "lectureNoticeTitle": TAG, "lectureNoticeContent": TAG})
    refused(teacher, "학생 댓글 삭제", f"{t}/question/questionOne/1/deleteQuestionComment/2")
    refused(teacher, "수강생이 아닌 학생 출석 입력", f"{t}/attendance/insertAttendance/2024/1/2/student09?attendanceState=출석")
    # 이름이 같은 강사가 있어도 담당 강좌의 학생 정보가 한 번만 조회되어야 한다
    mypage = {"teacherEmail": "teacher02@example.com", "teacherPhone": "010-0000-2002", "teacherGender": "남", "teacherBirth": "1979-09-09",
              "teacherAddressMain": "가상시 견본구 연습로 12", "teacherAddressSub": "102호", "teacherInfo": "실습 중심의 데이터베이스 수업입니다."}
    empty = [("teacherImage", "", b"", "application/octet-stream")]
    allowed(other, "이름 변경", "/auth/teacher/mypage/updateMypage", {**mypage, "teacherName": "강예시"}, empty)
    allowed(teacher, "이름이 같은 강사가 있을 때 학생 조회", f"{t}/student/studentOne/student01/-1/-1")
    _, data = allowed(teacher, "이름이 같은 강사가 있을 때 학생 목록", f"{t}/student/studentList/1")
    check("강사", "학생 수가 중복되지 않음", "studentList/2" not in data.decode("utf-8", "replace"))
    refused(other, "이름이 같은 다른 강사의 강좌", f"{t}/student/studentOne/student01/-1/-1")
    allowed(other, "이름 되돌리기", "/auth/teacher/mypage/updateMypage", {**mypage, "teacherName": "윤예시"}, empty)
    refused(other, "다른 강좌 문제 조회", "/auth/teacher/lecture/2/test/multiplechoiceOne/1")
    refused(other, "다른 강좌 문제 삭제", "/auth/teacher/lecture/2/test/deleteMultiplechoice/1")
    allowed(teacher, "담당 강좌 문제 조회", f"{t}/test/multiplechoiceOne/1")

    print("강좌 번호와 본문 정화")
    body = '<p style="text-align:center"><b>굵게</b></p><script>window.bad=1</script><img src="x" onerror="window.bad=1">'
    teacher.post(f"{t}/notice/insertNotice", {"lectureNo": 2, "lectureNoticeTitle": TAG, "lectureNoticeContent": body})
    check("강사", "입력한 강좌 번호 대신 주소의 강좌에 등록", TAG in teacher.text(f"{t}/notice/noticeList/1") and TAG not in s9.text("/auth/student/lecture/2/notice/noticeList/1"))
    no = numbers(teacher, f"{t}/notice/noticeList/1", r"noticeOne/(\d+)")[-1]
    shown = s1.text(f"/auth/student/lecture/1/notice/noticeOne/{no}")
    check("학생", "본문의 서식 유지와 스크립트 제거", "text-align:center" in shown and "<b>굵게</b>" in shown and "window.bad" not in shown)
    teacher.get(f"{t}/notice/deleteNotice/{no}")


def tests(s1, s9, teacher):
    print("평가 기간")
    x = "/auth/student/lecture/test"
    answer = {"multiplechoiceNo": 1, "lectureNo": 1, "answerSelect": 1}
    refused(s9, "미수강 강좌 답안 제출", f"{x}/insertAnswersheet", answer)
    refused(s9, "수강 강좌 번호로 바꾼 답안 제출", f"{x}/insertAnswersheet", {**answer, "lectureNo": 2})
    day = lambda n: (datetime.date.today() + datetime.timedelta(days=n)).isoformat() + "T00:00"
    period = {"testContent": "Java 기초 중간 평가"}
    t = "/auth/teacher/lecture/1/test/updateTest"
    for name, start, end in (("종료된", -5, -1), ("시작하지 않은", 1, 5)):
        teacher.post(t, {**period, "testStartdate": day(start), "testEnddate": day(end)})
        refused(s1, f"{name} 평가 답안 제출", f"{x}/insertAnswersheet", answer)
    refused(s1, "시작하지 않은 평가 화면", "/auth/student/lecture/1/test/testOne/1")
    teacher.post(t, {**period, "testStartdate": day(-2), "testEnddate": day(14)})
    allowed(s1, "진행 중인 평가 화면", "/auth/student/lecture/1/test/testOne/1")


def chat(s1, s2, teacher, other):
    print("채팅")
    room = "demo-chatroom-01"
    refused(s2, "참여하지 않은 채팅방 조회", f"/auth/rooms/{room}")
    refused(s2, "다른 사람끼리의 채팅방 생성", "/auth/room/new/student01/김샘플/teacher03/임예시")
    refused(s2, "참여하지 않은 채팅방 저장", "/auth/chat/insertChatList", {"chatroomUuid": room, "chatSendId": "teacher01", "chatSendName": "강예시", "chatReceiveId": "student01", "chatReceiveName": "김샘플", "chatText": TAG})
    check("채팅", "비로그인 연결 거부", WebSocket(Client("비로그인")).status == 403)
    talk = lambda kind, who="student01", **kw: {"chatRoomId": room, "type": kind, "writerId": who, "writerName": "이름", **kw}

    def closed(sock):
        try:
            head, _ = sock._read(2)
            return head & 0x0F == 8
        except OSError:
            return True

    outsider = WebSocket(s2)
    outsider.send(talk("ENTER"))
    check("채팅", "참여하지 않은 채팅방 입장 거부", closed(outsider))
    outsider = WebSocket(s2)
    outsider.send(talk("CHAT", message=TAG))
    check("채팅", "입장하지 않은 채팅방 전송 거부", closed(outsider))
    a, b = WebSocket(s1), WebSocket(teacher)
    a.send(talk("ENTER"))
    b.send(talk("ENTER", "teacher01"))
    time.sleep(0.5)
    a.send(talk("CHAT", "teacher01", message=TAG + "작성자"))
    text = b.receive()
    check("채팅", "작성자는 로그인한 사용자로 표시", text.startswith('"student01,김샘플,') and TAG in text, text)
    # 정상 종료 메세지 없이 끊겨도 나머지 사용자는 계속 사용
    a.close()
    time.sleep(0.5)
    b.send(talk("CHAT", "teacher01", message=TAG + "계속"))
    check("채팅", "상대 연결이 끊긴 뒤에도 전송", TAG + "계속" in b.receive())
    b.close()


def main():
    need = ["DEMO_PASSWORD", "ADMIN_ID", "ADMIN_PASSWORD"]
    if any(not os.environ.get(k) for k in need):
        sys.exit("환경변수가 필요합니다 : " + ", ".join(need))
    s1, s2, s9 = login("학생", "student01", 1), login("학생", "student02", 1), login("학생", "student09", 1)
    teacher, other = login("강사", "teacher01", 2), login("강사", "teacher02", 2)
    manager, admin = login("운영자", "manager01", 3), Client("관리자")
    admin.login(os.environ["ADMIN_ID"], os.environ["ADMIN_PASSWORD"], 4)

    accounts(s1, manager, admin)
    students(s1, s2, s9, teacher, manager)
    files(s1, s2, s9, teacher, other, manager)
    teachers(teacher, other, s1, s9)
    tests(s1, s9, teacher)
    chat(s1, s2, teacher, other)

    failed = [r for r in smoke.results if r[4]]
    print(f"\n확인 {len([r for r in smoke.results if r[1] == '확인'])}건, 실패 {len(failed)}건")
    for role, method, path, status, problem in failed:
        print(f"  [{role}] {method} {path} -> {status} {problem}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()

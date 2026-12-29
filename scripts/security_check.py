#!/usr/bin/env python3
"""다른 사용자의 자원과 허용되지 않은 요청이 거부되는지 확인하는 스크립트 (표준 라이브러리만 사용).

데모 데이터를 새로 넣은 로컬 서버에서 실행한다. 확인용 글과 파일이 남으므로 운영 서버에서는 실행하지 않는다.
요청 횟수 제한도 확인하므로 실행한 뒤 10분에서 1시간 동안 같은 IP의 중복 확인과 비밀번호 찾기가 제한된다 (앱을 다시 시작하면 풀림).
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
import urllib.parse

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


def token_refused(res, data):
    """토큰 확인(CsrfFilter)에서 거부한 응답인지 확인한다. 권한이 없어 거부한 403과 구분한다."""
    text = data.decode("utf-8", "replace")
    return res.status == 403 and bool(res.getheader("X-Notice")) and ("화면이 오래되어" in text or "로그인 시간이 만료" in text)


def refused(client, name, path, fields=None, files=None, status=REFUSED):
    """요청이 거부되는지 확인한다. fields가 있으면 POST로 보낸다."""
    probe = Probe(client)
    res, data = probe.get(path) if fields is None else probe.post(path, fields, files)
    # 토큰 확인에서 막히면 권한을 확인하지 못한 것이므로 실패로 센다
    stopped = token_refused(res, data)
    check(client.role, f"{name} 거부", res.status in status and not stopped, f"{path} -> {res.status}{' (토큰)' if stopped else ''}")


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
        "studentAddressMain": "한빛시", "studentAddressSub": "1호"}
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
    for bad in ("abc123", "abcdefgh", "12345678", "abcd1234!", "a1" * 10):
        refused(guest, f"비밀번호 규칙에 맞지 않는 가입({len(bad)}자)", "/student/signup", {**form, "accountId": aid[:-1] + "x", "accountPw": bad}, status=(400,))
    for _ in range(10):
        Probe(guest).post("/login", {"accountId": "student11", "accountPw": "wrong", "accountLevel": 1})
    login_refused("반복 실패한 계정 로그인", "student11", PASSWORD, 1)
    login("학생", "student10", 1)

    print("회원 승인과 탈퇴 대상")
    base = "/auth/manager"
    refused(manager, "강사 계정을 학생으로 승인", f"{base}/student/accessStudent/1/teacher91", {})
    refused(manager, "운영자 계정을 강사로 승인", f"{base}/teacher/accessTeacher/1/manager91", {})
    refused(manager, "이미 승인된 계정 거절", f"{base}/student/negativeStudent/student01", {})
    refused(manager, "운영자 계정 거절", f"{base}/teacher/negativeTeacher/manager02", {})
    refused(manager, "승인 대기 계정 휴면 해제", f"{base}/student/dormantStudent/1/student92", {})
    refused(manager, "운영자 계정을 학생으로 탈퇴 처리", f"{base}/student/deleteStudent/1/manager02", {})
    refused(manager, "관리자 계정을 강사로 탈퇴 처리", f"{base}/teacher/deleteTeacher/1/{os.environ['ADMIN_ID']}", {})
    refused(admin, "학생 계정을 운영자로 탈퇴 처리", "/auth/admin/deleteManager/1/student02", {})
    refused(manager, "허용하지 않은 수강 상태", f"{base}/lecture/3/updateStudentClassState/student01/수료", {})
    refused(manager, "승인 대기가 아닌 수강 신청 취소", f"{base}/lecture/1/updateStudentClassState/student01/취소", {})
    manager.post(f"{base}/student/negativeStudent/{aid}")
    login("운영자", "manager02", 3)
    allowed(s1, "거부된 처리 이후 기존 계정 사용", "/auth/student/index/1")


def students(s1, s2, s9, teacher, manager):
    print("학생 마이페이지와 쪽지")
    fields = {"studentId": "student01", "studentEmail": "student02@example.com", "studentName": TAG, "studentPhone": "010-0000-1002",
              "studentGender": "여", "studentBirth": "1998-07-14", "studentAddressMain": "한빛시", "studentAddressSub": "2호"}
    s2.post("/auth/student/mypage/updateMypage", fields, [("studentImage", "", b"", "application/octet-stream")])
    check("학생", "다른 학생 정보는 그대로", TAG not in manager.text("/auth/manager/student/studentOne/student01"))
    check("학생", "본인 정보만 수정", TAG in manager.text("/auth/manager/student/studentOne/student02"))
    refused(s2, "이미지가 아닌 프로필 사진", "/auth/student/mypage/updateMypage", fields, [("studentImage", "a.png", b"<html></html>", "image/png")], (400,))
    mypage = "/auth/student/mypage/updateMypageCareerAndLicense"
    license_no = numbers(s1, mypage, r"deleteMypageLicense/(\d+)")[0]
    refused(s2, "다른 학생 자격증 삭제", f"/auth/student/mypage/deleteMypageLicense/{license_no}", {})
    s2.post("/auth/student/mypage/insertMypageLicense", {"accountId": "student01", "licenseNumber": "S", "licenseName": TAG, "licenseAgency": "가상", "licenseGetdate": "2020-01-01"})
    check("학생", "자격증은 본인 계정에만 추가", TAG in s2.text(mypage) and TAG not in s1.text(mypage))
    note = numbers(s1, "/auth/student/note/noteReceiveList/1", r"noteReceiveOne/(\d+)")[0]
    refused(s2, "다른 사람 쪽지 조회", f"/auth/student/note/noteReceiveOne/{note}")
    refused(s2, "다른 사람 쪽지 삭제", f"/auth/student/note/deleteNote/{note}/receiver", {})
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
    allowed(s2, "본인 비밀글 조회", f"{q}/qnaOne/2/1")
    _, data = Probe(s1).get(f"{q}/qnaOne/2/1")
    check("학생", "비밀번호 없는 비밀글 내용 숨김", secret not in data.decode("utf-8", "replace"))
    refused(s1, "다른 학생 질문 수정", f"{q}/updateQna/2", {"questionNo": 2, "questionTitle": TAG, "questionContent": TAG, "questionPassword": ""}, [("questionFile", "", b"", "application/octet-stream")])
    refused(s1, "다른 학생 질문 수정 화면", f"{q}/updateQna/2")
    refused(s1, "다른 학생 질문 삭제", f"{q}/deleteQuestion/2", {})
    refused(s2, "다른 학생 댓글 삭제", f"{q}/qnaOne/1/deleteQuestionComment/2", {})
    refused(s2, "다른 학생 댓글 수정", f"{q}/qnaOne/1/updateStduentQuestionComment", {"questionCommentNo": 2, "questionNo": 1, "questionCommentContent": TAG})
    refused(s1, "다른 강좌 질문 조회", f"{q}/qnaOne/3/1")
    check("학생", "질문이 그대로 유지", secret in s2.text(f"{q}/qnaOne/2/1"))

    print("과제")
    r = "/auth/student/lecture/1/report"
    sub = numbers(teacher, "/auth/teacher/lecture/1/report/reportOne/2", r"reportSubmitOne/([1-9]\d*)")[0]
    form = {"lectureNo": 1, "reportNo": 2, "reportSubmitNo": sub, "reportSubmitTitle": TAG, "reportSubmitContent": TAG}
    empty = [("reportSubmitFileList", "", b"", "application/octet-stream")]
    refused(s1, "다른 학생 과제 수정", f"{r}/updateReport", form, empty)
    refused(s1, "다른 학생 과제 삭제", f"{r}/2/deleteReport/{sub}", {})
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
    path = "/resource/questionFile/" + re.search(r"/resource/questionFile/([0-9a-f]{32}\.\w+)", s2.text(f"{q}/qnaOne/{no}/1"))[1]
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
    _, done = s1.post(f"/auth/student/lecture/qna/checkQnaPassword/{no}", {"questionPassword": "1234"})
    check("학생", "비밀글 비밀번호 확인", done == b"true")
    check("학생", "비밀번호를 확인한 비밀글 조회", TAG in s1.text(f"{q}/qnaOne/{no}/1"))
    allowed(s1, "비밀번호를 확인한 비밀글 첨부파일", path)
    refused(s1, "다른 학생 첨부파일 삭제", "/auth/student/lecture/qna/deleteQnaFileOne/" + path.rsplit("/", 1)[1], {})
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
        refused(teacher, f"다른 강좌 {name}", f"{t}/{path}", {} if "삭제" in name else None)
    refused(teacher, "다른 강좌 과제 채점", f"{t}/report/reportOne/3/updateReportSubmit/{sub}", {"reportSubmitPoint": 1, "reportSubmitFeedback": TAG})
    refused(teacher, "다른 강좌 공지 수정", f"{t}/notice/updateNotice/{notice}", {"lectureNo": 2, "lectureNoticeNo": notice, "lectureNoticeTitle": TAG, "lectureNoticeContent": TAG})
    refused(teacher, "학생 댓글 삭제", f"{t}/question/questionOne/1/deleteQuestionComment/2", {})
    refused(teacher, "수강생이 아닌 학생 출석 입력", f"{t}/attendance/insertAttendance/2024/1/2/student09", {"attendanceState": "출석"})
    # 이름이 같은 강사가 있어도 담당 강좌의 학생 정보가 한 번만 조회되어야 한다
    mypage = {"teacherEmail": "teacher02@example.com", "teacherPhone": "010-0000-2002", "teacherGender": "남", "teacherBirth": "1979-09-09",
              "teacherAddressMain": "한빛시 늘봄구 느티나무로 12", "teacherAddressSub": "102호", "teacherInfo": "실습 중심의 데이터베이스 수업입니다."}
    empty = [("teacherImage", "", b"", "application/octet-stream")]
    allowed(other, "이름 변경", "/auth/teacher/mypage/updateMypage", {**mypage, "teacherName": "강은정"}, empty)
    allowed(teacher, "이름이 같은 강사가 있을 때 학생 조회", f"{t}/student/studentOne/student01/-1/-1")
    _, data = allowed(teacher, "이름이 같은 강사가 있을 때 학생 목록", f"{t}/student/studentList/1")
    check("강사", "학생 수가 중복되지 않음", "studentList/2" not in data.decode("utf-8", "replace"))
    refused(other, "이름이 같은 다른 강사의 강좌", f"{t}/student/studentOne/student01/-1/-1")
    allowed(other, "이름 되돌리기", "/auth/teacher/mypage/updateMypage", {**mypage, "teacherName": "윤성훈"}, empty)
    refused(other, "다른 강좌 문제 조회", "/auth/teacher/lecture/2/test/multiplechoiceOne/1")
    refused(other, "다른 강좌 문제 삭제", "/auth/teacher/lecture/2/test/deleteMultiplechoice/1", {})
    allowed(teacher, "담당 강좌 문제 조회", f"{t}/test/multiplechoiceOne/1")

    print("강좌 번호와 본문 정화")
    body = '<p style="text-align:center"><b>굵게</b></p><script>window.bad=1</script><img src="x" onerror="window.bad=1">'
    teacher.post(f"{t}/notice/insertNotice", {"lectureNo": 2, "lectureNoticeTitle": TAG, "lectureNoticeContent": body})
    check("강사", "입력한 강좌 번호 대신 주소의 강좌에 등록", TAG in teacher.text(f"{t}/notice/noticeList/1") and TAG not in s9.text("/auth/student/lecture/2/notice/noticeList/1"))
    no = numbers(teacher, f"{t}/notice/noticeList/1", r"noticeOne/(\d+)")[-1]
    shown = s1.text(f"/auth/student/lecture/1/notice/noticeOne/{no}")
    check("학생", "본문의 서식 유지와 스크립트 제거", "text-align:center" in shown and "<b>굵게</b>" in shown and "window.bad" not in shown)
    teacher.post(f"{t}/notice/deleteNotice/{no}")


def passwords():
    print("비밀번호 변경")
    first, second = login("학생", "student08", 1), login("학생", "student08", 1)
    url, home, changed = "/auth/pwUpdate/updatePw", "/auth/student/index/1", "Changed1234"
    _, data = Probe(first).post(url, {"nowPw": PASSWORD + "x", "nextPw": changed})
    check("학생", "현재 비밀번호가 다르면 변경 거부", data == b"false", str(data[:50]))
    refused(first, "규칙에 맞지 않는 비밀번호로 변경", url, {"nowPw": PASSWORD, "nextPw": "short1"}, status=(400,))
    refused(first, "현재 비밀번호 없는 변경", url, {"nextPw": changed}, status=(400,))
    login("학생", "student08", 1)
    _, data = Probe(first).post(url, {"nowPw": PASSWORD, "nextPw": changed})
    check("학생", "비밀번호 변경", data == b"true", str(data[:50]))
    allowed(first, "변경한 세션 유지", home)
    check("학생", "다른 세션 로그아웃", Probe(second).get(home)[0].status == 302)
    login_refused("이전 비밀번호 로그인", "student08", PASSWORD, 1)
    # 토큰을 헤더로 보내는 방식(화면의 AJAX)도 함께 확인
    body = urllib.parse.urlencode({"nowPw": changed, "nextPw": PASSWORD})
    _, data = Probe(first).request("POST", url, body, {"Content-Type": "application/x-www-form-urlencoded", "X-CSRF-Token": first.token()})
    check("학생", "비밀번호 되돌리기", data == b"true", str(data[:50]))
    login("학생", "student08", 1)


def secrets(s1, s2):
    print("비밀글")
    q, secret = "/auth/student/lecture/1/qna", "과제 제출 관련 문의입니다"
    answer = lambda client, pw: Probe(client).post("/auth/student/lecture/qna/checkQnaPassword/2", {"questionPassword": pw})
    hidden = lambda client: secret not in Probe(client).get(f"{q}/qnaOne/2/1")[1].decode("utf-8", "replace")
    form = {"questionNo": 2, "questionTitle": secret, "questionContent": secret}
    empty = [("questionFile", "", b"", "application/octet-stream")]
    refused(s1, "주소에 비밀번호를 넣은 요청", f"{q}/qnaOne/2/1/demo")
    refused(s1, "비밀번호를 확인하지 않은 비밀글 댓글", f"{q}/qnaOne/2/insertStduentQuestionComment", {"questionNo": 2, "questionCommentContent": TAG})
    check("학생", "빈 비밀번호와 0 거부", all(answer(s1, pw)[1] == b"false" for pw in ("", "0")) and hidden(s1))
    check("학생", "비밀번호 확인 뒤 열람", answer(s1, "demo")[1] == b"true" and not hidden(s1))
    s1b = login("학생", "student01", 1)
    check("학생", "다른 세션에서는 다시 확인", hidden(s1b))
    page = s2.text(f"{q}/updateQna/2")
    check("학생", "수정 화면에 저장된 비밀번호 없음", "$2a$" not in page and 'value="demo"' not in page)
    s2.post(f"{q}/updateQna/2", {**form, "questionPassword": ""}, empty)
    check("학생", "비워두고 수정하면 기존 비밀번호 유지", hidden(s1b) and not hidden(s1))
    s2.post(f"{q}/updateQna/2", {**form, "questionPassword": "가" * 60}, empty)
    check("학생", "비밀번호를 바꾸면 다시 확인", hidden(s1) and answer(s1, "demo")[1] == b"false")
    check("학생", "긴 비밀번호 확인", answer(s1, "가" * 60)[1] == b"true" and not hidden(s1))
    s2.post(f"{q}/updateQna/2", {**form, "questionPassword": "", "secretOff": "true"}, empty)
    check("학생", "비밀글 해제", not hidden(s1b))
    s2.post(f"{q}/updateQna/2", {**form, "questionPassword": "demo"}, empty)
    # 시도 횟수 제한 (계정과 질문별 10회)
    s7 = login("학생", "student07", 1)
    tries = [answer(s7, "wrong")[1] for _ in range(10)]
    check("학생", "비밀글 비밀번호 10회 실패", all(t == b"false" for t in tries))
    check("학생", "반복 실패한 비밀글 확인 제한", answer(s7, "demo")[0].status == 429 and hidden(s7))
    check("학생", "다른 학생은 계속 확인 가능", answer(s1b, "demo")[1] == b"true")


# GET 요청과 토큰 확인에 쓰는 실제 데모 데이터 번호
VALUES = {
    "lectureNo": 1, "questionNo": 1, "questionCommentNo": 2, "reportNo": 1, "reportSubmitNo": 1, "faqNo": 1, "lmsNoticeNo": 1,
    "lectureNoticeNo": 1, "noteNo": 1, "noteDelete": "receiver", "classroomNo": 1, "subjectNo": 1, "textbookIsbn": "9790000000011",
    "multiplechoiceNo": 1, "licenseNo": 1, "careerNo": 1, "currentPage": 1, "studentId": "student12", "managerId": "manager02",
    "teacherId": "teacher02", "state": "수강중", "chatroomPerson1Id": "student01", "chatroomPerson1Name": "김태겸",
    "chatroomPerson2Id": "teacher03", "chatroomPerson2Name": "임소영"}
# 값을 주소에 넣어 GET으로 보내는 요청. 모두 거부해야 한다
OLD_GET = [
    "/auth/pwUpdate/selectPw/changed1234", "/auth/pwUpdate/updatePw/changed1234", "/login/stateCheck/student01/wrong/1",
    "/student/forgotCheck/student01@example.com/김태겸/010-0000-1001", "/signup/accountIdCheck/student01", "/signup/emailCheck/student01@example.com",
    "/auth/student/lecture/1/qna/qnaOne/1/deleteQuestionComment/1/0", "/auth/student/lecture/1/qna/updateQna/1/0"]


def example(url):
    """매핑의 변수를 실제 데이터 번호로 바꾼다."""
    def value(m):
        if m[1] == "accountId":
            return {"Student": "student91", "Teacher": "teacher91", "Manager": "manager91"}.get((re.search(r"/(?:access|negative)(\w+?)/", url) or [0, ""])[1],
                                                                                              "teacher02" if "deleteTeacher" in url else "student01")
        return str(VALUES.get(m[1], "0" * 32 + ".txt" if "uuid" in m[1].lower() else 1))
    return re.sub(r"\{(\w+)\}", value, url)


def csrf(s1, s2, teacher, manager, admin):
    print("요청 토큰")
    guest, guest2 = Client("비로그인"), Client("비로그인")

    def owner(url):
        for prefix, client in (("/auth/teacher/", teacher), ("/auth/manager/", manager), ("/auth/admin/", admin), ("/auth/", s1)):
            if url.startswith(prefix):
                return client
        return guest

    def state():
        """목록 화면의 내용. 요청이 처리되면 달라진다."""
        screens = [(s1, p) for p in ("note/noteReceiveList/1", "note/noteDispatchList/1", "mypage/updateMypageCareerAndLicense", "lecture/lectureList/1",
                                     "lecture/1/qna/qnaList/1", "lecture/1/report/reportList/1", "lecture/1/notice/noticeList/1", "lecture/1/archive/archiveList/1")]
        screens += [(teacher, p) for p in ("lecture/1/test/multiplechoiceList/1", "lecture/1/student/studentList/1", "note/noteReceiveList/1",
                                           "mypage/updateMypageCareerAndLicense", f"lecture/1/attendance/attendanceCalendarByMonth/{datetime.date.today():%Y/%m}")]
        screens += [(manager, p) for p in ("faq/faqList/1", "lmsNotice/lmsNoticeList/1", "classroom/classroomList/1", "subject/subjectList/1", "textbook/textbookList/1",
                                           "lecture/lectureList/1", "student/studentList/1", "student/studentQueueList/1", "teacher/teacherList/1", "teacher/teacherQueueList/1",
                                           "mypage/updateMypageCareerAndLicense", "note/noteReceiveList/1", "lecture/1/studentManagement")]
        screens += [(admin, p) for p in ("index/1", "managerQueue/1")]
        role = {id(s1): "student", id(teacher): "teacher", id(manager): "manager", id(admin): "admin"}
        # 접속 중 표시와 시각은 요청과 관계없이 바뀔 수 있어 제외
        return {(role[id(c)], p): re.sub(r"\d{2}:\d{2}(:\d{2})?", "", c.text(f"/auth/{role[id(c)]}/{p}")) for c, p in screens}

    before = state()
    urls = smoke.mappings()
    posts = sorted({url for kind, url in urls if kind == "POST"})
    check("공통", "모든 메소드를 받는 매핑 없음", not [url for kind, url in urls if kind == "REQUEST"])
    bad = []
    for url in posts:
        client = owner(url)
        other = guest2 if client is guest else s2
        for name, token in (("없음", ""), ("틀림", "0" * 43), ("다른 세션", other.token())):
            res, data = Probe(client).post(example(url), {}, token=token)
            if not token_refused(res, data):
                bad.append(f"{url} 토큰 {name} -> {res.status}")
        res, data = Probe(client).post(example(url), {}, [("file", "a.txt", b"x", "text/plain")], token="")
        if not token_refused(res, data):
            bad.append(f"{url} multipart 토큰 없음 -> {res.status}")
    check("공통", f"토큰이 맞지 않는 POST {len(posts)}개 주소 거부", len(posts) > 90 and not bad, "; ".join(bad))
    bad = []
    for url in [u for u in posts if u.startswith("/auth/")]:
        res, data = Probe(guest).post(example(url), {})
        if not token_refused(res, data):
            bad.append(f"{url} -> {res.status}")
    check("비로그인", "로그인이 필요한 POST 전체 거부", not bad, "; ".join(bad))

    # 같은 주소에 화면(GET)이 있는 것을 빼고 모두 GET으로 요청한다
    gets = [re.compile("[^/]+".join(re.escape(p) for p in re.split(r"\{\w+\}", url)) + "$") for kind, url in urls if kind == "GET"]
    twins = {url for kind, url in urls if kind == "GET"}
    old, bad = [example(url) for url in posts if url not in twins] + OLD_GET, []
    for path in old:
        res, _ = Probe(owner(path)).get(path)
        if res.status not in ((400, 404, 405) if path in OLD_GET or any(rx.match(path) for rx in gets) else (405,)):
            bad.append(f"{path} -> {res.status}")
    check("공통", f"값을 바꾸는 주소 {len(old)}개의 GET 요청 거부", len(old) > 70 and not bad, "; ".join(bad))
    after = state()
    check("공통", "거부된 요청 이후 데이터 유지", before == after, str([k for k in before if before[k] != after[k]]))
    login("학생", "student01", 1)

    visitor = Client("비로그인")
    token = visitor.token()
    visitor.login("student10", PASSWORD, 1)
    res, _ = Probe(visitor).post("/auth/logout", {}, token=token)
    check("학생", "로그인 전 토큰 거부", res.status == 403 and visitor.token() != token)
    res, data = Probe(s1).post("/auth/logout", {}, token="")
    check("학생", "일반 요청 안내 화면", "text/html" in res.getheader("Content-Type") and "새로고침" in data.decode(), data.decode()[:200])
    try:
        status = WebSocket(s1, origin="http://other.example").status
    except (OSError, IndexError, ValueError):
        status = 0
    check("채팅", "다른 사이트의 채팅 연결 거부", status != 101, str(status))

    print("화면의 폼")
    bad, count = [], 0
    for folder, _, names in os.walk(os.path.join(smoke.ROOT, "lms/src/main/webapp/WEB-INF/view")):
        for name in names:
            with open(os.path.join(folder, name), encoding="utf-8") as f:
                text = f.read()
            for attrs, body in re.findall(r"<form\b((?:[^>\"']|\"[^\"]*\"|'[^']*')*)>(.*?)</form>", text, re.S | re.I):
                if re.search(r"method\s*=\s*[\"']?post", attrs, re.I):
                    count += 1
                    if 'name="_csrf"' not in body:
                        bad.append(name)
    check("공통", f"POST 폼 {count}개에 토큰 포함", count > 50 and not bad, str(bad))


def limits():
    print("요청 횟수 제한")
    guest = Client("비로그인")
    person = {"email": "none@example.com", "name": "없는사람", "phone": "010-0000-0000"}
    for name, path, fields, limit in (("비밀번호 찾기 정보 확인", "/student/forgotCheck", person, 20), ("비밀번호 찾기", "/forgotIdAndPassword", {**person, "level": 1}, 20),
                                      ("아이디 중복 확인", "/signup/accountIdCheck", {"accountId": "student01"}, 100)):
        codes = [Probe(guest).post(path, fields)[0].status for _ in range(limit + 1)]
        check("비로그인", f"{name} 반복 제한", codes[0] < 400 and codes[-1] == 429, str(codes))
    res, _ = Probe(Client("비로그인")).post("/signup/emailCheck", {"email": "student01@example.com"})
    check("비로그인", "세션을 바꿔도 중복 확인 제한", res.status == 429, str(res.status))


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
    refused(s2, "다른 사람끼리의 채팅방 생성", "/auth/room/new/student01/김태겸/teacher03/임소영", {})
    refused(s2, "참여하지 않은 채팅방 저장", "/auth/chat/insertChatList", {"chatroomUuid": room, "chatSendId": "teacher01", "chatSendName": "강은정", "chatReceiveId": "student01", "chatReceiveName": "김태겸", "chatText": TAG})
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
    check("채팅", "작성자는 로그인한 사용자로 표시", text.startswith('"student01,김태겸,') and TAG in text, text)
    # 정상 종료 메세지 없이 끊겨도 나머지 사용자는 계속 사용
    a.close()
    time.sleep(0.5)
    b.send(talk("CHAT", "teacher01", message=TAG + "계속"))
    check("채팅", "상대 연결이 끊긴 뒤에도 전송", TAG + "계속" in b.receive())
    b.close()


def too_large(client):
    """용량을 넘은 요청은 오류 화면이 아니라 안내 문구를 보여주고 작성하던 화면으로 돌아간다."""
    print("용량 초과")
    probe = Probe(client)
    for name, res, data in (
            ("첨부파일", *probe.post("/auth/student/mypage/updateMypage", {"studentId": "student01"}, [("studentImage", "사진.png", b"0" * (11 << 20), "image/png")])),
            ("긴 내용", *probe.post("/auth/student/note/insertNote", {"noteReceiverId": "teacher01", "noteReceiverName": "강은정", "noteTitle": TAG, "noteContent": "0" * (3 << 20)}))):
        text = data.decode("utf-8", "replace")
        check(client.role, f"{name} 용량 초과 안내", res.status == 413 and bool(res.getheader("X-Notice")) and "history.back()" in text, f"{res.status} {text[:80]}")


def main():
    need = ["DEMO_PASSWORD", "ADMIN_ID", "ADMIN_PASSWORD"]
    if any(not os.environ.get(k) for k in need):
        sys.exit("환경변수가 필요합니다 : " + ", ".join(need))
    s1, s2, s9 = login("학생", "student01", 1), login("학생", "student02", 1), login("학생", "student09", 1)
    teacher, other = login("강사", "teacher01", 2), login("강사", "teacher02", 2)
    manager, admin = login("운영자", "manager01", 3), Client("관리자")
    admin.login(os.environ["ADMIN_ID"], os.environ["ADMIN_PASSWORD"], 4)

    csrf(s1, s2, teacher, manager, admin)
    accounts(s1, manager, admin)
    passwords()
    students(s1, s2, s9, teacher, manager)
    files(s1, s2, s9, teacher, other, manager)
    secrets(s1, s2)
    teachers(teacher, other, s1, s9)
    tests(s1, s9, teacher)
    chat(s1, s2, teacher, other)
    too_large(s1)
    limits()

    failed = [r for r in smoke.results if r[4]]
    print(f"\n확인 {len([r for r in smoke.results if r[1] == '확인'])}건, 실패 {len(failed)}건")
    for role, method, path, status, problem in failed:
        print(f"  [{role}] {method} {path} -> {status} {problem}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()

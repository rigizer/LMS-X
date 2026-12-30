#!/usr/bin/env python3
"""역할별 화면과 주요 기능을 HTTP로 훑는 회귀 확인 스크립트 (표준 라이브러리만 사용).

데모 데이터(docker/db/demo)를 넣은 로컬 서버를 대상으로 한다.

환경변수
  SMOKE_BASE_URL   기본값 http://localhost:8080/lms
  DEMO_PASSWORD    데모 계정 공통 비밀번호 (가입 규칙에 맞는 영문, 숫자 8~18자)
  ADMIN_ID         관리자 아이디
  ADMIN_PASSWORD   관리자 비밀번호

사용법
  python3 scripts/smoke.py                  조회 화면만 확인
  python3 scripts/smoke.py --write          등록/수정/삭제, 업로드, 채점, 채팅까지 확인 (데이터가 바뀜)
  python3 scripts/smoke.py --state FILE     업로드한 파일 정보를 FILE에 저장 (--write와 함께)
  python3 scripts/smoke.py --verify FILE    저장해 둔 파일이 그대로 내려받아지는지 확인
"""
import argparse
import base64
import datetime
import hashlib
import html
import http.client
import json
import os
import re
import socket
import struct
import sys
import time
import urllib.parse

BASE = urllib.parse.urlsplit(os.environ.get("SMOKE_BASE_URL") or "http://localhost:8080/lms")
CTX = BASE.path.rstrip("/")
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/87.0 Safari/537.36"

# 화면이 아니라 스크립트로만 쓰는 주소는 훑지 않는다 (값을 바꾸는 요청은 POST이므로 링크에 있으면 405로 실패한다)
SKIP = re.compile(r"/reportSubmitOne/0$|One/s\d{8}|FileCount", re.I)
LINK = re.compile(r"""(?:href|src)\s*=\s*["']([^"'#]+)["']|location(?:\.href)?\s*=\s*["']([^"']+)["']""")
PATTERN_LIMIT = 6
# 데모 데이터에서 권한이 없는 강좌. 링크를 따라가면 403이어야 하고, 열리면 실패로 센다
# (student01은 3번 강좌 승인 대기, 3번 강좌 담당은 teacher03)
DENIED = {
    "학생": re.compile(r"/auth/student/lecture/(3/|syllabus/syllabus/3$)"),
    "강사": re.compile(r"/auth/teacher/lecture/3(/|$)"),
}
# 알려진 문제. 실패로 세지 않고 따로 표시한다
KNOWN = []

results = []   # (구분, 메소드, URL, 상태, 문제)
known_hits = []
visited = set()


def record(role, method, path, status, problem=""):
    known = next((text for rx, text in KNOWN if problem and rx.search(path)), None)
    if known:
        known_hits.append(f"[{role}] {method} {path} -> {status} ({known})")
        problem = ""
    results.append((role, method, path, status, problem))
    if problem:
        print(f"  실패 [{role}] {method} {path} -> {status} {problem}")


def check(role, name, ok, detail=""):
    record(role, "확인", name, "성공" if ok else "실패", "" if ok else (detail or "기대와 다름"))
    if ok:
        print(f"  성공 [{role}] {name}")
    return ok


class Client:
    def __init__(self, role):
        self.role = role
        self.cookies = {}

    def raw(self, method, path, body=None, headers=None):
        cls = http.client.HTTPSConnection if BASE.scheme == "https" else http.client.HTTPConnection
        conn = cls(BASE.hostname, BASE.port, timeout=30)
        h = {"User-Agent": AGENT, **(headers or {})}
        if self.cookies:
            h["Cookie"] = "; ".join(f"{k}={v}" for k, v in self.cookies.items())
        conn.request(method, urllib.parse.quote(path, safe="/%?&=:;,+@!~*'()"), body, h)
        res = conn.getresponse()
        data = res.read()
        for name, value in res.getheaders():
            if name.lower() == "set-cookie":
                k, _, v = value.split(";")[0].partition("=")
                self.cookies[k] = v
        conn.close()
        return res, data

    def request(self, method, path, body=None, headers=None, denied_ok=False):
        """리다이렉트를 따라가며 단계마다 결과를 기록하고 (최종 경로, 본문)을 돌려준다."""
        for _ in range(5):
            try:
                res, data = self.raw(method, CTX + path, body, headers)
            except (OSError, http.client.HTTPException) as e:
                record(self.role, method, path, "-", f"응답 없음 ({type(e).__name__})")
                return path, b""
            visited.add((method, path.split("?")[0]))
            problem = ""
            if self.role in DENIED and DENIED[self.role].match(path):
                problem = "" if res.status == 403 else "권한 없는 강좌가 열림"
            elif res.status >= 400:
                problem = "오류 응답"
            elif "text/html" in (res.getheader("Content-Type") or "") and res.status == 200:
                text = data.decode("utf-8", "replace")
                if re.search(r"java\.sql\.|SQLSyntaxError|Whitelabel Error|JasperException", text):
                    problem = "본문에 오류 내용"
                elif re.search(r"<html", text, re.I) and not re.search(r"</html>", text, re.I):
                    problem = "화면이 중간에 끊김"
                elif re.search(r"\d{2}:\d{2}:\d{2}\.\d", text):
                    problem = "시각에 소수점 초 표시"
            location = res.getheader("Location")
            if location and res.status in (301, 302, 303, 307, 308):
                target = urllib.parse.urlsplit(urllib.parse.urljoin(CTX + path, location))
                target = target.path[len(CTX):] + ("?" + target.query if target.query else "")
                target = re.sub(r";jsessionid=[^?]*", "", target)
                if path.startswith("/auth/") and target in ("/", "/login") and not denied_ok and "logout" not in path:
                    problem = "로그인 화면으로 이동"
                record(self.role, method, path, res.status, problem)
                method, path, body, headers = "GET", target, None, None
                continue
            record(self.role, method, path, res.status, problem)
            return path, data
        record(self.role, method, path, "-", "리다이렉트 반복")
        return path, b""

    def get(self, path, **kw):
        return self.request("GET", path, **kw)

    def text(self, path):
        return html.unescape(self.get(path)[1].decode("utf-8", "replace"))

    def token(self):
        """세션의 CSRF 토큰. 로그인하면 바뀌므로 필요할 때마다 가져온다."""
        visited.add(("GET", "/csrfToken"))
        return json.loads(self.raw("GET", CTX + "/csrfToken")[1])["token"]

    def check_forms(self, path, data):
        """화면의 모든 POST 폼에 이 세션의 토큰이 있는지 확인한다."""
        for attrs, body in re.findall(r"<form\b([^>]*)>(.*?)</form>", data.decode("utf-8", "replace"), re.S | re.I):
            if re.search(r"method\s*=\s*[\"']?post", attrs, re.I) and f'name="_csrf" value="{self.token()}"' not in body:
                record(self.role, "GET", path, "-", "토큰이 없는 폼")

    def post(self, path, fields=None, files=None, token=None):
        """files : [(필드명, 파일명, 내용, 타입)], token : 기본값은 이 세션의 토큰"""
        fields = {"_csrf": self.token() if token is None else token, **(fields or {})}
        if files is None:
            return self.request("POST", path, urllib.parse.urlencode(fields, doseq=True),
                                {"Content-Type": "application/x-www-form-urlencoded; charset=UTF-8"})
        mark = "----smoke" + hashlib.md5(path.encode()).hexdigest()
        out = b""
        for k, v in fields.items():
            out += f'--{mark}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n'.encode()
        for k, name, content, ctype in files:
            out += (f'--{mark}\r\nContent-Disposition: form-data; name="{k}"; filename="{name}"\r\n'
                    f'Content-Type: {ctype}\r\n\r\n').encode() + content + b"\r\n"
        out += f"--{mark}--\r\n".encode()
        return self.request("POST", path, out, {"Content-Type": f"multipart/form-data; boundary={mark}"})

    def login(self, account, password, level):
        path, _ = self.post("/login", {"accountId": account, "accountPw": password, "accountLevel": level})
        home = {1: "/auth/student/", 2: "/auth/teacher/", 3: "/auth/manager/", 4: "/auth/admin/"}[level]
        return check(self.role, f"{account} 로그인", path.startswith(home), f"도착 화면 {path}")

    def newest(self, list_path, pattern):
        """목록 화면에서 가장 최근에 등록한 번호를 찾는다."""
        found = [int(n) for n in re.findall(pattern, self.text(list_path))]
        return max(found) if found else None


def cells(page, row=""):
    """표의 칸을 글자만 남겨 돌려준다. row를 주면 그 글자가 있는 행만 본다."""
    rows = [r for r in re.findall(r"<tr\b.*?</tr>", page, re.S | re.I) if row in r]
    return [" ".join(re.sub(r"<[^>]+>", " ", c).split()) for r in rows for c in re.findall(r"<td\b[^>]*>(.*?)</td>", r, re.S | re.I)]


def score(page):
    """학생 평가 화면의 점수 칸. 등록 시각 등 다른 숫자를 점수로 읽지 않도록 칸을 지정해 읽는다."""
    found = re.search(r'<td id="totalScore"[^>]*>(.*?)</td>', page, re.S)
    return found and " ".join(re.sub(r"<[^>]+>", " ", found[1]).split())


def score_hidden(page, point):
    """점수 칸은 안내 문구이고, 다른 칸에도 점수만 적힌 곳이 없어야 한다."""
    return score(page) == "평가 종료 후 공개" and not any(re.fullmatch(rf"{point}(\.0+)?\s*점?", c) for c in cells(page))


def normalize(path):
    path = re.sub(r"[0-9a-f]{32}(\.\w+)?", "{uuid}", path.split("?")[0])
    path = re.sub(r"(student|teacher|manager)\d+\b", r"{\1}", path)
    return re.sub(r"\d+", "{n}", path)


def crawl(client, starts, scopes):
    """허용한 경로 안의 링크를 따라가며 조회 화면을 확인한다."""
    queue, seen, count = list(starts), set(), {}
    while queue:
        path = queue.pop(0)
        key = normalize(path)
        if path in seen or (path not in starts and count.get(key, 0) >= PATTERN_LIMIT):
            continue
        seen.add(path)
        count[key] = count.get(key, 0) + 1
        final, data = client.get(path)
        client.check_forms(final, data)
        for a, b in LINK.findall(html.unescape(data.decode("utf-8", "replace"))):
            link = urllib.parse.urlsplit(urllib.parse.urljoin(CTX + final, a or b))
            if (link.netloc and link.netloc != BASE.netloc) or not link.path.startswith(CTX + "/"):
                continue
            target = re.sub(r";jsessionid=[^/?]*", "", link.path[len(CTX):])
            if "${" in target or "'" in target or "location.href" in target or SKIP.search(target):
                continue
            if any(target.startswith(s) for s in scopes):
                queue.append(target + ("?" + link.query if link.query else ""))
    print(f"  [{client.role}] 화면 {len(seen)}개 확인")


# ---------------------------------------------------------------- WebSocket

class WebSocket:
    def __init__(self, client, path="/chat", origin=None):
        port = BASE.port or (443 if BASE.scheme == "https" else 80)
        self.sock = socket.create_connection((BASE.hostname, port), timeout=10)
        if BASE.scheme == "https":
            import ssl
            self.sock = ssl.create_default_context().wrap_socket(self.sock, server_hostname=BASE.hostname)
        key = base64.b64encode(os.urandom(16)).decode()
        cookie = "; ".join(f"{k}={v}" for k, v in client.cookies.items())
        self.sock.sendall((
            f"GET {CTX}{path} HTTP/1.1\r\nHost: {BASE.netloc}\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n"
            f"Sec-WebSocket-Key: {key}\r\nSec-WebSocket-Version: 13\r\nOrigin: {origin or f'{BASE.scheme}://{BASE.netloc}'}\r\n"
            f"Cookie: {cookie}\r\n\r\n").encode())
        self.buf = b""
        while b"\r\n\r\n" not in self.buf:
            self.buf += self.sock.recv(4096)
        head, self.buf = self.buf.split(b"\r\n\r\n", 1)
        self.status = int(head.split()[1])

    def send(self, message):
        data = json.dumps(message, ensure_ascii=False).encode()
        mask = os.urandom(4)
        size = bytes([0x80 | len(data)]) if len(data) < 126 else b"\xfe" + struct.pack(">H", len(data))
        self.sock.sendall(b"\x81" + size + mask + bytes(c ^ mask[i % 4] for i, c in enumerate(data)))

    def _read(self, n):
        while len(self.buf) < n:
            chunk = self.sock.recv(4096)
            if not chunk:
                raise OSError("연결 종료")
            self.buf += chunk
        out, self.buf = self.buf[:n], self.buf[n:]
        return out

    def receive(self):
        _, size = self._read(2)
        size &= 0x7F
        if size == 126:
            size = struct.unpack(">H", self._read(2))[0]
        return self._read(size).decode("utf-8", "replace")

    def close(self):
        self.sock.close()


# ---------------------------------------------------------------- 조회

def read_only(clients, admin_id):
    guest = Client("비로그인")
    now = datetime.date.today()
    print("비로그인 화면")
    for path in ["/", "/login", "/student/signup", "/teacher/signup", "/manager/signup",
                 "/student/forgotIdAndPassword", "/teacher/forgotIdAndPassword", "/manager/forgotIdAndPassword",
                 "/signup/address/단풍나무로/1/1", "/signup/address/단풍나무로/1/0", "/signup/address/단풍나무로/0/0",
                 "/assets/css/argon-dashboard.css", "/assets/js/lms/request.js"]:
        guest.check_forms(path, guest.get(path)[1])
    for path, fields, answer in [
            ("/signup/accountIdCheck", {"accountId": "student01"}, b"false"), ("/signup/accountIdCheck", {"accountId": "newaccount"}, b"true"),
            ("/signup/emailCheck", {"email": "student01@example.com"}, b"false"),
            ("/login/stateCheck", {"accountId": "student01", "accountPw": "wrong", "accountLevel": 1}, b"none"),
            ("/student/forgotCheck", {"email": "student01@example.com", "name": "김태겸", "phone": "010-0000-1001"}, b"true"),
            ("/teacher/forgotCheck", {"email": "teacher01@example.com", "name": "강은정", "phone": "010-0000-2001"}, b"true"),
            ("/manager/forgotCheck", {"email": "manager01@example.com", "name": "남기훈", "phone": "010-0000-3001"}, b"true"),
            ("/student/forgotCheck", {"email": "student01@example.com", "name": "없는사람", "phone": "010-0000-1001"}, b"false")]:
        _, data = guest.post(path, fields)
        check("비로그인", f"{path} 응답", data == answer, data.decode("utf-8", "replace")[:50])
    # 주소 검색은 두 글자부터 가능하고, 와일드카드나 부번만 지정해도 전체를 조회하지 않는다
    for street in ["대", "%20대%20", "%25"]:
        res, data = guest.raw("GET", f"{CTX}/signup/address/{street}/null/null", headers={"X-Requested-With": "XMLHttpRequest"})
        check("비로그인", f"주소 검색 두 글자 미만 거부 ({urllib.parse.unquote(street)})",
              res.status == 400 and data.decode("utf-8", "replace") == "도로명을 두 글자 이상 입력해 주세요.", f"{res.status}")
    for path in ["%25%25/null/null", "__/null/null", "없는도로명/null/1"]:
        _, data = guest.get(f"/signup/address/{path}")
        check("비로그인", f"주소 검색 결과 없음 ({urllib.parse.unquote(path)})", data == b"[]", f"{len(data)}바이트")
    # 일치하는 회원이 없으면 메일을 보내지 않고 처음 화면으로 이동
    guest.post("/forgotIdAndPassword", {"email": "none@example.com", "name": "없는사람", "phone": "010-0000-0000", "level": 1})
    # 업로드 파일은 로그인한 사용자만 볼 수 있다
    for path in ["/auth/student/index/1", "/auth/admin/index/1", "/resource/mypageImage/default.png"]:
        final, _ = guest.get(path, denied_ok=True)
        check("비로그인", f"{path} 접근 차단", final in ("/", "/login"), final)
    final, _ = clients["학생"].get("/auth/manager/index", denied_ok=True)
    check("학생", "운영자 화면 접근 차단", final.startswith("/auth/student/"), final)

    print("역할별 화면")
    crawl(clients["학생"], [
        "/auth/student/index/1", "/auth/chatroomList", "/auth/rooms/demo-chatroom-01",
        "/auth/student/lecture/lectureList/1", "/auth/student/lecture/classOne/3", "/auth/student/lecture/classOne/4",
        "/auth/student/lecture/1/qna/qnaPassword/2", "/auth/student/lecture/1/qna/updateQna/1",
        "/auth/student/lecture/1/test/testOne/1", "/auth/student/lecture/1/test/testOne/2",
        "/auth/student/lecture/1/report/insertReport/2",
        f"/auth/student/lecture/1/attendance/attendanceByMonth/{now.year}/{now.month}",
        "/auth/student/faq/faqList/1?searchCategory=계정&searchOption=titleContent&searchText=비밀",
        "/auth/student/faq/faqList/1?searchOption=title&searchText=수강",
        "/auth/student/faq/faqList/1?searchOption=content&searchText=수강",
        "/auth/student/note/noteReceiveList/1?searchText=상담", "/auth/student/note/noteDispatchList/1?searchText=상담",
        "/auth/student/note/insertNote", "/auth/student/note/insertNote/teacher01/강은정",
        "/auth/student/note/accountList/강"], ["/auth/student/", "/resource/"])
    crawl(clients["강사"], [
        "/auth/teacher/index/1", "/auth/chatroomList", "/auth/rooms/demo-chatroom-01", "/auth/teacher/lecture/1",
        "/auth/teacher/lecture/3", "/auth/teacher/lecture/1/test/testIndex", "/auth/teacher/lecture/5/test/insertTest",
        "/auth/teacher/lecture/1/syllabus/insertSyllabus",
        f"/auth/teacher/lecture/1/attendance/attendanceCalendarByMonth/{now.year}/{now.month}",
        f"/auth/teacher/lecture/1/attendance/attendanceCalendarByDay/pre/{now.year}/{now.month}/{now.day}",
        f"/auth/teacher/lecture/1/attendance/attendanceCalendarByDay/next/{now.year}/{now.month}/{now.day}",
        f"/auth/teacher/lecture/1/student/studentOne/student01/{now.year}/{now.month}",
        "/auth/teacher/lecture/1/question/questionOne/1/updateQuestionComment/1",
        "/auth/teacher/lecture/1/report/reportOne/1/insertReportSubmit/1",
        "/auth/teacher/faq/faqList/1?searchCategory=계정&searchOption=titleContent&searchText=비밀",
        "/auth/teacher/faq/faqList/1?searchOption=title&searchText=수강",
        "/auth/teacher/faq/faqList/1?searchOption=content&searchText=수강",
        "/auth/teacher/note/noteReceiveList/1?searchText=상담", "/auth/teacher/note/noteDispatchList/1?searchText=상담",
        "/auth/teacher/note/insertNote", "/auth/teacher/note/insertNote/student01/김태겸",
        "/auth/teacher/note/accountList/김"], ["/auth/teacher/", "/resource/"])
    chart = "/auth/manager/chart/"
    crawl(clients["운영자"], [
        "/auth/manager/index", "/auth/chatroomList", "/auth/rooms/demo-chatroom-02",
        *[f"{chart}chart{i}" for i in range(1, 11)],
        *[chart + p for p in ("reportListByLectureNo/1", "latestLoginLog", "avgGradeByLecture", "minMaxGradeByLecture",
                              "gradeBySubject/1", "attendanceRateByStudent/1", "starRatingByLecture",
                              "attendanceCountByLecture/1/1", "reportSubmissionRateByLecture/1",
                              f"loginCountByMonth/{now.year}/{now.month}", "avgReportByLecture/1",
                              "avgReportByStudent/1", "studentStarRatingScore/4")],
        "/auth/manager/lecture/1/isLectureTotalFull/1", "/auth/manager/lecture/1/studentManagement",
        "/auth/manager/lecture/updateLecture/3", "/auth/manager/note/accountList/김",
        "/auth/manager/note/insertNote", "/auth/manager/note/insertNote/teacher01/강은정",
        "/auth/manager/textbook/textbookCheck/9790000000011", "/auth/manager/subject/subjectOne/1",
        "/auth/manager/subject/updateSubject/1", "/auth/manager/classroom/updateClassroom/1",
        "/auth/manager/textbook/updateTextbook/9790000000011", "/auth/manager/faq/updateFaq/1",
        "/auth/manager/lmsNotice/updateLmsNoticeOne/1",
        "/auth/manager/student/studentList/1?searchText=김", "/auth/manager/teacher/teacherList/1?searchText=강",
        "/auth/manager/access/accessList/1?searchText=student01&searchDate=date",
        f"/auth/manager/access/accessList/1?searchText=&searchDate={now}"], ["/auth/manager/", "/resource/"])
    crawl(clients["관리자"], [
        "/auth/admin/index/1", "/auth/admin/managerQueue/1", "/auth/admin/managerOne/manager01",
        "/auth/admin/index/1?managerPosition=팀장", "/auth/admin/index/1?managerName=한",
        "/auth/admin/index/1?managerPosition=팀장&managerName=한"], ["/auth/admin/", "/resource/"])
    rows = json.loads(clients["운영자"].text(f"{chart}loginCountByMonth/{now.year}/{now.month}"))
    check("운영자", "월별 로그인 횟수", any(r["account_id"] == "manager01" and r["COUNT(*)"] > 0 for r in rows), f"{len(rows)}건")


# ---------------------------------------------------------------- 등록, 수정, 삭제

def write_flow(clients, admin_id, password, state):
    student, teacher, manager, admin = (clients[k] for k in ("학생", "강사", "운영자", "관리자"))
    tag = "점검" + time.strftime("%m%d%H%M%S")
    # 가입 화면의 아이디 규칙(영문, 숫자 4~12자)에 맞춘다
    acc = "s" + time.strftime("%d%H%M%S")
    today = datetime.date.today()
    later = lambda days: (today + datetime.timedelta(days=days)).isoformat()
    sample = ("업로드 확인 " + tag + "\n").encode() * 200
    png = base64.b64decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==")

    def download(client, name, page, folder, content):
        found = re.findall(r"/resource/%s/([0-9a-f]{32}\.\w+)" % folder, client.text(page))
        if not check(client.role, f"{name} 업로드", bool(found), "내려받기 링크 없음"):
            return None
        path = f"/resource/{folder}/{found[-1]}"
        _, data = client.get(path)
        check(client.role, f"{name} 내려받기", data == content, f"{len(data)}바이트")
        state["files"][path] = hashlib.sha256(content).hexdigest()
        return found[-1]

    def shown(client, name, path, text):
        return check(client.role, name, text in client.text(path), "등록한 내용이 화면에 없음")

    def listed(client, name, path, text, row=""):
        """버튼이나 안내 문구에도 있는 글자는 표의 칸이 정확히 같은지 확인한다."""
        return check(client.role, name, text in cells(client.text(path), row), "등록한 내용이 화면에 없음")

    def rejected(client, name, method, path, status, fields=None):
        """잘못된 요청에 서버 오류(500)가 아니라 맞는 상태 코드로 응답하는지 확인한다."""
        body = None if fields is None else urllib.parse.urlencode({**fields, "_csrf": client.token()})
        res, _ = client.raw(method, CTX + urllib.parse.quote(path), body, {"Content-Type": "application/x-www-form-urlencoded"} if body else None)
        check(client.role, f"{name} {status}", res.status == status, str(res.status))

    print("회원가입과 승인")
    guest = Client("비로그인")
    for level, role in ((1, "student"), (2, "teacher"), (3, "manager")):
        for n in ("a", "b"):
            aid = f"{acc}{role[0]}{n}"
            guest.post(f"/{role}/signup", {
                "accountId": aid, "accountPw": password, "accountState": "대기", "accountLevel": level,
                f"{role}Email": aid + "@example.com", f"{role}Name": tag, f"{role}Phone": "010-0000-9999",
                f"{role}Gender": "남", f"{role}Birth": "2000-01-01", f"{role}AddressMain": "한빛시", f"{role}AddressSub": "1호"})
    shown(manager, "학생 승인 대기 목록", "/auth/manager/student/studentQueueList/1", acc + "sa")
    manager.post(f"/auth/manager/student/accessStudent/1/{acc}sa")
    manager.post(f"/auth/manager/student/negativeStudent/{acc}sb")
    manager.post(f"/auth/manager/teacher/accessTeacher/1/{acc}ta")
    manager.post(f"/auth/manager/teacher/negativeTeacher/{acc}tb")
    admin.post(f"/auth/admin/accessManager/1/{acc}ma")
    admin.post(f"/auth/admin/negativeManager/1/{acc}mb")
    admin.post(f"/auth/admin/updatePosition/{acc}ma", {"managerPosition": "대리"})
    joined = {}
    for level, role in ((1, "s"), (2, "t"), (3, "m")):
        joined[role] = Client("가입 계정")
        joined[role].login(f"{acc}{role}a", password, level)
    _, done = joined["s"].post("/auth/pwUpdate/updatePw", {"nowPw": password, "nextPw": password})
    check("가입 계정", "비밀번호 변경", done == b"true", done.decode("utf-8", "replace")[:50])
    joined["s"].post("/auth/logout")
    joined["s"].login(f"{acc}sa", password, 1)

    print("운영자 기초 정보")
    manager.post("/auth/manager/classroom/insertClassroom", {"classroomNumber": 999, "classroomSize": 50, "classroomTotal": 20})
    room = manager.newest("/auth/manager/classroom/classroomList/1", r"updateClassroom/(\d+)")
    manager.post("/auth/manager/classroom/updateClassroom", {"classroomNo": room, "classroomNumber": 998, "classroomSize": 50, "classroomTotal": 20})
    listed(manager, "강의실 등록과 수정", "/auth/manager/classroom/classroomList/1", "998", f"updateClassroom/{room}'")
    manager.post("/auth/manager/subject/insertSubject", {"subjectName": tag, "subjectTotalday": 10, "subjectInfo": "점검"})
    subject = manager.newest("/auth/manager/subject/subjectList/1", r"subjectOne/(\d+)")
    manager.post("/auth/manager/subject/updateSubject", {"subjectNo": subject, "subjectName": tag, "subjectTotalday": 12, "subjectInfo": "수정"})
    shown(manager, "과목 등록과 수정", f"/auth/manager/subject/subjectOne/{subject}", tag)
    isbn = "979" + time.strftime("%m%d%H%M%S")
    book = {"textbookIsbn": isbn, "textbookTitle": tag, "textbookWriter": "점검", "textbookPublisher": "늘솔출판",
            "textbookPublishdate": "2024-01-01", "textbookInfo": "점검", "textbookPrice": 1000}
    manager.post("/auth/manager/textbook/insertTextbook", book)
    manager.post("/auth/manager/textbook/updateTextbook", {**book, "textbookPrice": 2000})
    shown(manager, "교재 등록과 수정", f"/auth/manager/textbook/textbookOne/{isbn}", tag)
    manager.post("/auth/manager/faq/insertFaq", {"accountId": "manager01", "faqWriter": "남기훈", "faqTitle": tag, "faqContent": "점검", "faqCategory": "기타"})
    faq = manager.newest("/auth/manager/faq/faqList/1", r"faqOne/(\d+)")
    manager.post("/auth/manager/faq/updateFaq", {"faqNo": faq, "faqTitle": tag + "수정", "faqContent": "점검", "faqCategory": "계정"})
    shown(manager, "FAQ 등록과 수정", f"/auth/manager/faq/faqOne/{faq}", tag + "수정")
    manager.post("/auth/manager/lmsNotice/insertLmsNoticeOne", {"accountId": "manager01", "lmsNoticeWriter": "남기훈", "lmsNoticeTitle": tag, "lmsNoticeContent": "점검"})
    notice = manager.newest("/auth/manager/lmsNotice/lmsNoticeList/1", r"lmsNoticeOne/(\d+)")
    manager.post("/auth/manager/lmsNotice/updateLmsNoticeOne", {"lmsNoticeNo": notice, "lmsNoticeTitle": tag + "수정", "lmsNoticeContent": "점검"})
    shown(manager, "공지사항 등록과 수정", f"/auth/manager/lmsNotice/lmsNoticeOne/{notice}", tag + "수정")
    lecture = {"lectureName": tag, "accountId": "teacher01", "teacherName": "강은정", "subjectNo": subject, "lectureTotal": 10,
               "textbookIsbn": isbn, "classroomNo": room, "lectureStartdate": later(5), "lectureEnddate": later(30)}
    manager.post("/auth/manager/lecture/insertLecture", lecture)
    lec = manager.newest("/auth/manager/lecture/lectureList/1", r"lectureOne/(\d+)")
    manager.post(f"/auth/manager/lecture/updateLecture/{lec}", {**lecture, "lectureNo": lec, "lectureTotal": 12})
    shown(manager, "강좌 등록과 수정", f"/auth/manager/lecture/lectureOne/{lec}", tag)

    print("수강 신청")
    student.post("/auth/student/lecture/checkClassRegistration", {"lectureNo": lec})
    student.post("/auth/student/lecture/registrationClass", {"lectureNo": lec})
    reg = re.search(r'name="classRegistrationNo"[^>]*value="(\d+)"', student.text(f"/auth/student/lecture/classOne/{lec}"))
    if check("학생", "수강 신청", bool(reg)):
        student.post("/auth/student/lecture/cancelClass", {"classRegistrationNo": reg[1], "lectureNo": lec, "cancelContent": "점검"})
        listed(student, "수강 취소", f"/auth/student/lecture/classOne/{lec}", "취소")
    joined["s"].post("/auth/student/lecture/registrationClass", {"lectureNo": lec})
    manager.post(f"/auth/manager/lecture/{lec}/updateStudentClassState/{acc}sa/수강중")
    listed(joined["s"], "수강 승인", f"/auth/student/lecture/classOne/{lec}", "수강중")
    # 정원이 차면 신청은 대기로 받고 승인은 거부한다
    manager.post(f"/auth/manager/lecture/updateLecture/{lec}", {**lecture, "lectureNo": lec, "lectureTotal": 1})
    waiting = Client("학생")
    waiting.login("student02", password, 1)
    waiting.post("/auth/student/lecture/registrationClass", {"lectureNo": lec})
    rejected(manager, "정원이 찬 강좌 승인", "POST", f"/auth/manager/lecture/{lec}/updateStudentClassState/student02/수강중", 409, {})
    listed(waiting, "정원이 찬 강좌 신청 대기", f"/auth/student/lecture/classOne/{lec}", "대기")
    manager.post(f"/auth/manager/lecture/updateLecture/{lec}", {**lecture, "lectureNo": lec, "lectureTotal": 12})
    review = re.search(r'name="classRegistrationNo"[^>]*value="(\d+)"', student.text("/auth/student/lecture/classOne/4"))
    if check("학생", "수강 후기 화면", bool(review)):
        student.post("/auth/student/lecture/updateClassReview", {"classRegistrationNo": review[1], "lectureNo": 4, "classRegistrationPoint": 5, "classRegistrationReview": tag})
        shown(student, "수강 후기 등록", "/auth/student/lecture/classOne/4", tag)

    print("강사 강좌 관리")
    t = f"/auth/teacher/lecture/{lec}"
    teacher.post(f"{t}/notice/insertNotice", {"lectureNo": lec, "lectureNoticeTitle": tag, "lectureNoticeContent": "점검"})
    no = teacher.newest(f"{t}/notice/noticeList/1", r"noticeOne/(\d+)")
    teacher.post(f"{t}/notice/updateNotice/{no}", {"lectureNo": lec, "lectureNoticeNo": no, "lectureNoticeTitle": tag + "수정", "lectureNoticeContent": "점검"})
    shown(teacher, "강좌 공지 등록과 수정", f"{t}/notice/noticeOne/{no}", tag + "수정")
    teacher.post(f"{t}/notice/deleteNotice/{no}")
    word = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    teacher.post(f"{t}/archive/insertArchive", {"lectureNo": lec, "accountId": "teacher01", "lectureArchiveWriter": "강은정", "lectureArchiveTitle": tag, "lectureArchiveContent": "점검"},
                 [("lectureArchiveFileList", "자료.docx", sample, word)])
    ar = teacher.newest(f"{t}/archive/archiveList/1", r"archiveOne/(\d+)")
    file1 = download(teacher, "강좌 자료", f"{t}/archive/archiveOne/{ar}", "archiveFile", sample)
    teacher.post(f"{t}/archive/archiveSubmitFileCount/{file1}")
    manager.post(f"/auth/manager/lecture/{lec}/archive/archiveFileCount/{file1}")
    joined["s"].post(f"/auth/student/lecture/archive/archiveFileCount/{file1}")
    download(joined["s"], "강좌 자료(학생)", f"/auth/student/lecture/{lec}/archive/archiveOne/{ar}", "archiveFile", sample)
    teacher.post(f"{t}/archive/updateArchive", {"lectureNo": lec, "lectureArchiveNo": ar, "accountId": "teacher01", "lectureArchiveWriter": "강은정", "lectureArchiveTitle": tag + "수정", "lectureArchiveContent": "점검"},
                 [("lectureArchiveFileList", "추가.txt", b"extra", "text/plain")])
    shown(teacher, "강좌 자료 수정", f"{t}/archive/archiveOne/{ar}", tag + "수정")
    teacher.post(f"{t}/syllabus/insertSyllabus", {"lectureNo": lec}, [("syllabusFileList", "계획서.pdf", sample, "application/pdf")])
    file2 = download(teacher, "강의계획서", f"{t}/syllabus/syllabusOne", "syllabusFile", sample)
    teacher.post(f"{t}/syllabus/syllabusSubmitFileCount/{file2}")
    joined["s"].post(f"/auth/student/lecture/syllabus/studentSyllabusFileCount/{file2}")
    joined["s"].get(f"/auth/student/lecture/syllabus/syllabus/{lec}")
    day = f"{today.year}/{today.month}/{today.day}/{acc}sa"
    teacher.post(f"{t}/attendance/insertAttendance/{day}", {"attendanceState": "출석"})
    teacher.post(f"{t}/attendance/updateAttendance/{day}", {"attendanceState": "지각", "attendanceRemark": "비고" + tag})
    attend = f"{t}/attendance/insertAttendance"
    rejected(teacher, "중복 출석", "POST", f"{attend}/{day}", 409, {"attendanceState": "출석"})
    rejected(teacher, "없는 날짜 출석", "POST", f"{attend}/2024/2/30/{acc}sa", 400, {"attendanceState": "출석"})
    rejected(teacher, "없는 출석 상태 입력", "POST", f"{attend}/2024/2/1/{acc}sa", 400, {"attendanceState": "없음"})
    rejected(teacher, "없는 출석 상태 변경", "POST", f"{t}/attendance/updateAttendance/{day}", 400, {"attendanceState": "없음"})
    rejected(manager, "없는 첨부파일", "POST", f"/auth/manager/lecture/{lec}/archive/archiveFileCount/{'0' * 32}.txt", 404, {})
    rejected(manager, "없는 강좌 정원", "GET", "/auth/manager/lecture/999999/isLectureTotalFull/1", 404)
    shown(teacher, "출석 등록과 수정", f"{t}/attendance/attendanceCalendarByDay/today/{today.year}/{today.month}/{today.day}", "비고" + tag)

    print("질문")
    q = "/auth/student/lecture/1/qna"
    student.post(f"{q}/insertQna", {"lectureNo": 1, "questionTitle": tag, "questionContent": "점검", "questionPassword": ""},
                 [("questionFile", "질문.txt", sample, "text/plain")])
    qn = student.newest(f"{q}/qnaList/1", r"qnaOne/(\d+)")
    file3 = download(student, "질문 첨부", f"{q}/qnaOne/{qn}/1", "questionFile", sample)
    student.post(f"/auth/student/lecture/qna/studentQnaFileCount/{file3}")
    teacher.post(f"/auth/teacher/lecture/1/question/questionSubmitFileCount/{file3}")
    manager.post(f"/auth/manager/lecture/1/question/questionSubmitFileCount/{file3}")
    student.post(f"/auth/student/lecture/qna/checkQnaPassword/{qn}", {"questionPassword": ""})
    student.post(f"{q}/updateQna/{qn}", {"questionNo": qn, "questionTitle": tag + "수정", "questionContent": "점검", "questionPassword": ""}, [("questionFile", "추가.txt", b"extra", "text/plain")])
    shown(student, "질문 수정", f"{q}/qnaOne/{qn}/1", tag + "수정")
    student.post(f"{q}/qnaOne/{qn}/insertStduentQuestionComment", {"questionNo": qn, "questionCommentContent": tag + "댓글"})
    tq = f"/auth/teacher/lecture/1/question/questionOne/{qn}"
    teacher.post(f"{tq}/insertTeacherQuestionComment", {"questionNo": qn, "questionCommentContent": tag + "답변"})
    shown(student, "질문 답변", f"{q}/qnaOne/{qn}/1", tag + "답변")
    body = student.text(f"{q}/qnaOne/{qn}/1")
    for cno in sorted(set(re.findall(r"updateQuestionComment/(\d+)", body)))[:1]:
        student.get(f"{q}/qnaOne/{qn}/updateQuestionComment/{cno}")
        student.post(f"{q}/qnaOne/{qn}/updateStduentQuestionComment", {"questionCommentNo": cno, "questionNo": qn, "questionCommentContent": tag})
        student.post(f"{q}/qnaOne/{qn}/deleteQuestionComment/{cno}")
    for cno in sorted(set(re.findall(r"updateQuestionComment/(\d+)", teacher.text(f"{tq}/1"))))[:1]:
        teacher.post(f"{tq}/updateQuestionComment/{cno}", {"questionCommentNo": cno, "questionNo": qn, "questionCommentContent": tag})
        teacher.post(f"{tq}/deleteQuestionComment/{cno}")

    print("과제")
    r = "/auth/teacher/lecture/1/report"
    teacher.post(f"{r}/insertReport", {"lectureNo": 1, "reportTitle": tag, "reportContent": "점검", "reportStartdate": later(-1) + "T00:00", "reportEnddate": later(5) + "T00:00"})
    rn = teacher.newest(f"{r}/reportList/1", r"reportOne/(\d+)")
    teacher.post(f"{r}/updateReport/{rn}", {"reportNo": rn, "lectureNo": 1, "reportTitle": tag + "수정", "reportContent": "점검", "reportStartdate": later(-1) + "T00:00", "reportEnddate": later(6) + "T00:00"})
    s = "/auth/student/lecture/1/report"
    student.post(f"/auth/student/lecture/report/checkReportSubmitDate/{rn}")
    student.post(f"{s}/insertReport", {"lectureNo": 1, "reportNo": rn, "reportSubmitTitle": tag, "reportSubmitContent": "점검"}, [("reportSubmitFileList", "과제.zip", sample, "application/zip")])
    rejected(student, "같은 과제 다시 제출", "POST", f"{s}/insertReport", 409, {"lectureNo": 1, "reportNo": rn, "reportSubmitTitle": tag, "reportSubmitContent": "점검"})
    file4 = download(student, "과제 첨부", f"{s}/reportOne/{rn}", "reportSubmitFile", sample)
    student.post(f"/auth/student/lecture/report/reportSubmitFileCount/{file4}")
    sub = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', student.text(f"{s}/updateReport/{rn}"))
    if check("학생", "과제 제출", bool(sub)):
        student.post(f"{s}/updateReport", {"lectureNo": 1, "reportNo": rn, "reportSubmitNo": sub[1], "reportSubmitTitle": tag + "수정", "reportSubmitContent": "점검"}, [("reportSubmitFileList", "추가.txt", b"extra", "text/plain")])
        one = f"{r}/reportOne/{rn}"
        teacher.get(f"{one}/reportSubmitOne/{sub[1]}")
        teacher.post(f"{one}/insertReportSubmit/{sub[1]}", {"reportSubmitPoint": 80, "reportSubmitFeedback": "점검"})
        teacher.get(f"{one}/updateReportSubmit/{sub[1]}")
        teacher.post(f"{one}/updateReportSubmit/{sub[1]}", {"reportSubmitPoint": 93, "reportSubmitFeedback": tag})
        shown(student, "과제 채점 결과", f"{s}/reportOne/{rn}", tag)

    print("평가")
    e = f"{t}/test"
    period = {"lectureNo": lec, "testStartdate": later(-1) + "T00:00", "testContent": tag}
    teacher.post(f"{e}/insertTest", {**period, "testEnddate": later(3) + "T00:00"})
    teacher.post(f"{e}/updateTest", {**period, "testEnddate": later(4) + "T00:00"})
    for answer in ("2", "3", "4"):
        teacher.post(f"{e}/insertMultiplechoice", {"multiplechoiceQuestion": f"{tag} {answer}번", "multiplechoiceAnswer": answer, "multiplechoiceScore": 10,
                                                   "multiplechoiceExampleId": [1, 2, 3, 4, 5], "multiplechoiceExampleContent": ["가", "나", "다", "라", "마"]})
    nums = sorted({int(n) for n in re.findall(r"multiplechoiceOne/(\d+)", teacher.text(f"{e}/multiplechoiceList/1"))})
    if check("강사", "문제 등록", len(nums) == 3, str(nums)):
        teacher.get(f"{e}/multiplechoiceOne/{nums[0]}")
        teacher.get(f"{e}/updateMultiplechoice/{nums[0]}")
        teacher.post(f"{e}/updateMultiplechoice/{nums[0]}", {"multiplechoiceNo": nums[0], "multiplechoiceQuestion": tag, "multiplechoiceAnswer": 2, "multiplechoiceScore": 20,
                                                             "multiplechoiceExampleId": [1, 2, 3, 4, 5], "multiplechoiceExampleContent": ["가", "나", "다", "라", "마"]})
        teacher.post(f"{e}/deleteMultiplechoice/{nums[2]}")
        x = "/auth/student/lecture/test"
        taker = joined["s"]
        taker.get(f"/auth/student/lecture/{lec}/test/testOne/1")
        taker.post(f"{x}/selectCheckTestDate/{lec}")
        # 1번 정답(20점), 2번 오답(0점) -> 2번을 정답으로 수정(10점)
        for no, pick in ((nums[0], 2), (nums[1], 1)):
            taker.post(f"{x}/selectCheckAnswersheet", {"multiplechoiceNo": no})
            taker.post(f"{x}/insertAnswersheet", {"multiplechoiceNo": no, "lectureNo": lec, "answerSelect": pick})
        rejected(taker, "중복 답안", "POST", f"{x}/insertAnswersheet", 409, {"multiplechoiceNo": nums[0], "answerSelect": 2})
        rejected(taker, "없는 보기 제출", "POST", f"{x}/insertAnswersheet", 400, {"multiplechoiceNo": nums[0], "answerSelect": 9})
        rejected(taker, "없는 보기 수정", "POST", f"{x}/updateAnswersheet", 400, {"multiplechoiceNo": nums[0]})
        # 평가 중에는 학생에게 점수를 보여주지 않으므로 채점 결과는 강사 화면에서 확인하고, 학생 화면은 평가를 끝낸 뒤 확인한다
        graded = lambda: cells(teacher.text(f"{e}/answersheetList"), f"{acc}sa")
        check("강사", "채점 결과 20점", "20" in graded(), "점수 표시 없음")
        taker.post(f"{x}/updateAnswersheet", {"multiplechoiceNo": nums[1], "lectureNo": lec, "answerSelect": 3})
        check("강사", "답안 수정 후 30점", "30" in graded(), "점수 표시 없음")
        _, averages = manager.get("/auth/manager/chart/avgGradeByLecture")
        average = [a["avg"] for a in json.loads(averages) if a["lecture_no"] == lec]
        check("운영자", "강좌 평균 성적 30점", average == [30], str(average))
        check("학생", "평가 중 점수 비공개", score_hidden(taker.text(f"/auth/student/lecture/{lec}/test/testList"), 30), "점수가 표시됨")
        _, done = taker.post(f"{x}/selectCheckTestFinish/{lec}")
        check("학생", "응시 완료", done == b"true", done.decode("utf-8", "replace")[:50])
        teacher.get(f"{e}/answersheetList")
        teacher.get(f"{e}/answersheetOne/{acc}sa")
        teacher.post(f"{e}/updateTest", {**period, "testEnddate": later(0) + "T00:00"})
        check("학생", "평가 종료 후 30점", score(taker.text(f"/auth/student/lecture/{lec}/test/testList")) == "30", "점수 표시 없음")

    print("마이페이지")
    for key, role, client in (("s", "student", joined["s"]), ("t", "teacher", joined["t"]), ("m", "manager", joined["m"])):
        base = f"/auth/{role}/mypage"
        fields = {f"{role}Id": f"{acc}{key}a", f"{role}Email": f"{acc}{key}a@example.com", f"{role}Name": tag, f"{role}Phone": "010-0000-8888",
                  f"{role}Gender": "여", f"{role}Birth": "2000-01-02", f"{role}AddressMain": "한빛시", f"{role}AddressSub": "2호"}
        if role == "teacher":
            fields["teacherInfo"] = "점검"
        client.post(f"{base}/updateMypage", fields, [(f"{role}Image", "사진.png", png, "image/png")])
        client.post("/auth/logout")
        client.login(f"{acc}{key}a", password, {"s": 1, "t": 2, "m": 3}[key])
        download(client, "프로필 사진", f"{base}/mypageOne", "mypageImage", png)
        client.post(f"{base}/insertMypageLicense", {"accountId": f"{acc}{key}a", "licenseNumber": "DEMO", "licenseName": tag, "licenseAgency": "가상", "licenseGetdate": "2020-01-01"})
        if role != "student":
            client.post(f"{base}/insertMypageCareer", {"accountId": f"{acc}{key}a", "careerContent": tag, "careerStartdate": "2020-01-01", "careerEnddate": "2021-01-01"})
        body = client.text(f"{base}/updateMypageCareerAndLicense")
        check(client.role, f"{role} 자격증 등록", tag in body)
        for kind in ("License", "Career"):
            for n in set(re.findall(rf"deleteMypage{kind}/(\d+)", body)):
                client.post(f"{base}/deleteMypage{kind}/{n}")

    print("쪽지와 채팅")
    student.post("/auth/student/note/insertNote", {"noteReceiverId": "teacher01", "noteReceiverName": "강은정", "noteTitle": tag, "noteContent": "점검"})
    teacher.post("/auth/teacher/note/insertNote", {"noteReceiverId": "manager01", "noteReceiverName": "남기훈", "noteTitle": tag, "noteContent": "점검"})
    manager.post("/auth/manager/note/insertNote", {"noteReceiverId": "student01", "noteReceiverName": "김태겸", "noteTitle": tag, "noteContent": "점검"})
    for client, role in ((student, "student"), (teacher, "teacher"), (manager, "manager")):
        base = f"/auth/{role}/note"
        got = client.newest(f"{base}/noteReceiveList/1", r"noteReceiveOne/(\d+)")
        sent = client.newest(f"{base}/noteDispatchList/1", r"noteDispatchOne/(\d+)")
        if check(client.role, "쪽지 주고받기", bool(got and sent)):
            shown(client, "받은 쪽지", f"{base}/noteReceiveOne/{got}", tag)
            client.get(f"{base}/noteDispatchOne/{sent}")
            client.post(f"{base}/deleteNote/{sent}/dispatcher")
    student.post("/auth/room/new/student01/김태겸/teacher02/윤성훈")
    student.get("/auth/chat/insertChatList/강")
    try:
        a, b = WebSocket(student), WebSocket(teacher)
        check("채팅", "WebSocket 연결", a.status == 101 and b.status == 101, f"{a.status}, {b.status}")
        talk = lambda kind, who, name, **kw: {"chatRoomId": "demo-chatroom-01", "type": kind, "writerId": who, "writerName": name, **kw}
        a.send(talk("ENTER", "student01", "김태겸"))
        time.sleep(0.5)
        b.send(talk("ENTER", "teacher01", "강은정"))
        time.sleep(0.5)
        a.send(talk("CHAT", "student01", "김태겸", message=tag))
        check("채팅", "상대에게 메세지 전달", tag in b.receive() and tag in a.receive())
        a.send(talk("LEAVE", "student01", "김태겸"))
        b.send(talk("LEAVE", "teacher01", "강은정"))
        time.sleep(0.5)
        a.close()
        b.close()
    except (OSError, ValueError, IndexError) as err:
        check("채팅", "WebSocket 연결", False, repr(err))
    student.post("/auth/chat/insertChatList", {"chatroomUuid": "demo-chatroom-01", "chatSendId": "teacher01", "chatSendName": "강은정", "chatReceiveId": "student01", "chatReceiveName": "김태겸", "chatText": tag})
    rejected(student, "빈 채팅", "POST", "/auth/chat/insertChatList", 400, {"chatroomUuid": "demo-chatroom-01"})
    shown(teacher, "채팅 내용 저장", "/auth/rooms/demo-chatroom-01", tag)

    print("삭제와 탈퇴")
    # 과제 첨부는 재생성 확인(--verify)에 쓰도록 남긴다
    def gone(client, name, path):
        res, _ = client.raw("GET", CTX + path)
        check(client.role, f"{name} 삭제", res.status == 404, str(res.status))
        state["files"].pop(path, None)
    teacher.post(f"{t}/archive/deleteArchiveFileOne/{file1}")
    gone(teacher, "강좌 자료 파일", f"/resource/archiveFile/{file1}")
    teacher.post(f"{t}/archive/deleteArchive/{ar}")
    teacher.post(f"{t}/syllabus/deleteSyllabus")
    gone(teacher, "강의계획서 파일", f"/resource/syllabusFile/{file2}")
    student.post(f"/auth/student/lecture/qna/deleteQnaFileOne/{file3}")
    gone(student, "질문 첨부 파일", f"/resource/questionFile/{file3}")
    student.post(f"{q}/deleteQuestion/{qn}")
    student.post(f"{s}/insertReport", {"lectureNo": 1, "reportNo": 2, "reportSubmitTitle": tag, "reportSubmitContent": "점검"}, [("reportSubmitFileList", "삭제.txt", b"extra", "text/plain")])
    extra = re.findall(r"/resource/reportSubmitFile/([0-9a-f]{32}\.\w+)", student.text(f"{s}/reportOne/2"))
    mine = re.search(r'name="reportSubmitNo"[^>]*value="(\d+)"', student.text(f"{s}/updateReport/2"))
    if check("학생", "삭제할 과제 제출", bool(extra and mine)):
        student.post(f"/auth/student/lecture/report/deleteReportSubmitFileOne/{extra[0]}")
        gone(student, "과제 첨부 파일", f"/resource/reportSubmitFile/{extra[0]}")
        student.post(f"{s}/2/deleteReport/{mine[1]}")
    student.post(f"{q}/insertQna", {"lectureNo": 1, "questionTitle": tag, "questionContent": "점검", "questionPassword": ""}, [("questionFile", "삭제.txt", b"extra", "text/plain")])
    qn = student.newest(f"{q}/qnaList/1", r"qnaOne/(\d+)")
    student.post(f"{q}/qnaOne/{qn}/insertStduentQuestionComment", {"questionNo": qn, "questionCommentContent": tag})
    mq = "/auth/manager/lecture/1/question"
    cno = manager.newest(f"{mq}/questionOne/{qn}/1", r"deleteQuestionComment/(\d+)")
    manager.post(f"{mq}/questionOne/{qn}/deleteQuestionComment/{cno}")
    # 댓글이 달린 질문은 학생이 삭제할 수 없고, 운영자가 삭제하면 댓글과 첨부파일도 함께 삭제된다
    teacher.post(f"/auth/teacher/lecture/1/question/questionOne/{qn}/insertTeacherQuestionComment", {"questionNo": qn, "questionCommentContent": tag})
    rejected(student, "댓글이 달린 질문 삭제", "POST", f"{q}/deleteQuestion/{qn}", 409, {})
    file5 = re.search(r"/resource/questionFile/([0-9a-f]{32}\.\w+)", student.text(f"{q}/qnaOne/{qn}/1"))[1]
    manager.post(f"{mq}/deleteQuestion/{qn}")
    gone(student, "댓글이 달린 질문", f"{q}/qnaOne/{qn}/1")
    gone(student, "댓글이 달린 질문의 첨부 파일", f"/resource/questionFile/{file5}")
    teacher.post(f"{t}/archive/insertArchive", {"lectureNo": lec, "accountId": "teacher01", "lectureArchiveWriter": "강은정", "lectureArchiveTitle": tag, "lectureArchiveContent": "점검"},
                 [("lectureArchiveFileList", "삭제.txt", b"extra", "text/plain")])
    ar = teacher.newest(f"{t}/archive/archiveList/1", r"archiveOne/(\d+)")
    manager.post(f"/auth/manager/lecture/{lec}/archive/archiveOne/deleteArchive/{ar}")
    manager.post("/auth/manager/classroom/insertClassroom", {"classroomNumber": 997, "classroomSize": 50, "classroomTotal": 20})
    manager.post("/auth/manager/classroom/deleteClassroom/%d" % manager.newest("/auth/manager/classroom/classroomList/1", r"updateClassroom/(\d+)"))
    manager.post("/auth/manager/subject/insertSubject", {"subjectName": tag, "subjectTotalday": 10, "subjectInfo": "점검"})
    manager.post("/auth/manager/subject/deleteSubject/%d" % manager.newest("/auth/manager/subject/subjectList/1", r"subjectOne/(\d+)"))
    manager.post("/auth/manager/textbook/insertTextbook", {**book, "textbookIsbn": isbn + "9"})
    manager.post(f"/auth/manager/textbook/deleteTextbook/{isbn}9")
    for name, path in (("강의실", "classroom/deleteClassroom/1"), ("과목", "subject/deleteSubject/1"), ("교재", "textbook/deleteTextbook/9790000000011")):
        rejected(manager, f"사용 중인 {name} 삭제", "POST", f"/auth/manager/{path}", 409, {})
    manager.post(f"/auth/manager/faq/deleteFaq/{faq}")
    manager.post(f"/auth/manager/lmsNotice/deleteLmsNoticeOne/{notice}")
    for client, path in ((manager, "manager/lmsNotice/lmsNoticeOne"), (manager, "manager/lmsNotice/updateLmsNoticeOne"),
                         (teacher, "teacher/lmsNotice/lmsNoticeOne"), (student, "student/lmsNotice/lmsNoticeOne")):
        gone(client, "공지사항", f"/auth/{path}/{notice}")
    manager.post(f"/auth/manager/lecture/updateLectureStat/{lec}")
    manager.get("/auth/manager/lecture/lectureList/1")
    student.get("/auth/student/index/1")
    manager.post("/auth/manager/student/dormantStudent/1/student12")
    # 휴면이 아닌 계정은 휴면 해제 대상이 아니므로 처리되지 않아야 한다
    dormant = "/auth/manager/teacher/dormantTeacher/1/teacher03"
    visited.add(("POST", dormant))
    res, _ = manager.raw("POST", CTX + dormant, urllib.parse.urlencode({"_csrf": manager.token()}), {"Content-Type": "application/x-www-form-urlencoded"})
    check("운영자", "활성화 계정 휴면 해제 거부", res.status == 404, str(res.status))
    # 탈퇴한 계정이 접속자 목록에 남지 않도록 먼저 로그아웃한다
    joined["t"].post("/auth/Restlogout")
    joined["s"].post("/auth/logout")
    joined["m"].post("/auth/logout")
    manager.post(f"/auth/manager/teacher/deleteTeacher/1/{acc}ta")
    manager.post(f"/auth/manager/student/deleteStudent/1/{acc}sa")
    admin.post(f"/auth/admin/deleteManager/1/{acc}ma")
    state["files"] = {k: v for k, v in state["files"].items() if "/mypageImage/" not in k}
    print(f"  점검용 강좌 {lec}번과 가입 계정 {acc}*는 남는다")


def mappings():
    """컨트롤러의 (메소드, 주소) 목록"""
    found = []
    for folder, _, names in os.walk(os.path.join(ROOT, "lms/src/main/java")):
        for name in sorted(names):
            if not name.endswith("Controller.java"):
                continue
            with open(os.path.join(folder, name), encoding="utf-8") as f:
                code = re.sub(r"/\*.*?\*/|^\s*//.*?$", "", f.read(), flags=re.S | re.M)
            for kind, args in re.findall(r"@(Get|Post|Request)Mapping\((.*?)\)\s*public", code, re.S):
                found += [(kind.upper(), "/" + url.lstrip("/")) for url in re.findall(r'"([^"]*)"', args)]
    return found


def coverage():
    """컨트롤러의 매핑 중 이번 실행에서 요청하지 않은 것을 찾는다."""
    missing, urls = [], mappings()
    for kind, url in urls:
        rx = re.compile("[^/]+".join(re.escape(p) for p in re.split(r"\{\w+\}", url)) + "$")
        methods = ("GET", "POST") if kind == "REQUEST" else (kind,)
        if not any(m in methods and rx.match(p) for m, p in visited):
            missing.append(f"{kind} {url}")
    return len(urls), missing


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true")
    parser.add_argument("--state")
    parser.add_argument("--verify")
    args = parser.parse_args()

    need = ["DEMO_PASSWORD", "ADMIN_ID", "ADMIN_PASSWORD"]
    if any(not os.environ.get(k) for k in need):
        sys.exit("환경변수가 필요합니다 : " + ", ".join(need))
    password, admin_id = os.environ["DEMO_PASSWORD"], os.environ["ADMIN_ID"]

    clients = {k: Client(k) for k in ("학생", "강사", "운영자", "관리자")}
    ok = [clients["학생"].login("student01", password, 1), clients["강사"].login("teacher01", password, 2),
          clients["운영자"].login("manager01", password, 3), clients["관리자"].login(admin_id, os.environ["ADMIN_PASSWORD"], 4)]
    if args.verify:
        with open(args.verify, encoding="utf-8") as f:
            for path, digest in json.load(f)["files"].items():
                _, data = clients["학생"].get(path)
                check("유지", path, hashlib.sha256(data).hexdigest() == digest, "내용이 다르거나 없음")
    elif all(ok):
        read_only(clients, admin_id)
        if args.write:
            state = {"files": {}}
            write_flow(clients, admin_id, password, state)
            if args.state:
                with open(args.state, "w", encoding="utf-8") as f:
                    json.dump(state, f, indent=2)
        total, missing = coverage()
        print(f"\n컨트롤러 매핑 {total}개 중 {total - len(missing)}개 요청")
        for m in missing:
            print("  미확인", m)

    failed = [r for r in results if r[4]]
    http_results = [r for r in results if r[1] != "확인"]
    print(f"\nHTTP 요청 {len(http_results)}건 (서로 다른 URL {len({(r[1], r[2]) for r in http_results})}개), "
          f"기능 확인 {len(results) - len(http_results)}건, 실패 {len(failed)}건")
    for text in known_hits:
        print("  알려진 문제", text)
    for role, method, path, status, problem in failed:
        print(f"  [{role}] {method} {path} -> {status} {problem}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()

# LMS-X

LMS-X는 교육기관의 강좌 운영을 위한 웹 기반 학습 관리 시스템(LMS)입니다.
학생, 강사, 운영자, 관리자가 각자의 화면에서 수강 신청, 출석, 과제, 평가, 공지, 통계 업무를 처리합니다.
6명이 진행한 팀 프로젝트입니다.

## 목차

- [주요 기능](#주요-기능)
- [서비스 구성](#서비스-구성)
- [기술 스택](#기술-스택)
- [폴더 구조](#폴더-구조)
- [구동 방법](#구동-방법)
- [환경변수](#환경변수)
- [외부 키 발급](#외부-키-발급)
- [데모 데이터와 사용 방법](#데모-데이터와-사용-방법)
- [점검 스크립트](#점검-스크립트)
- [팀원과 담당 역할](#팀원과-담당-역할)
- [개발 기간](#개발-기간)

## 주요 기능

### 공통

- 학생, 강사, 운영자 회원가입과 승인 후 로그인
- 이메일을 이용한 아이디/비밀번호 찾기
- 역할별 접근 제한
- 마이페이지: 개인정보, 프로필 사진, 비밀번호, 자격증 관리 (학생, 강사, 운영자)
- 쪽지, 접속자 현황, 1:1 실시간 채팅 (학생, 강사, 운영자)
- 6개월 이상 로그인하지 않은 학생과 강사 계정을 매월 1일에 휴면 전환

### 학생

- 강좌 목록 조회, 수강 신청과 취소, 수강 후기와 별점 작성
- 강의계획서, 강좌 공지사항, 자료실 조회
- 과제 제출, 수정, 삭제와 파일 첨부
- 객관식 최종평가 응시와 점수 확인
- 월별 출석 현황과 출석률 확인
- 질문게시판 글과 댓글 작성, 비밀글
- LMS 공지사항, 시스템 FAQ 조회

### 강사

- 담당 강좌와 수강 학생 조회
- 강의계획서, 강좌 공지사항, 자료실 관리
- 과제 출제, 제출물 확인, 점수와 피드백 입력
- 평가 일정, 객관식 문제와 보기 관리, 학생 답안지 조회
- 일별 출석 입력과 월별 출석부 조회
- 질문게시판 답변 댓글 작성
- 마이페이지에서 경력 관리
- LMS 공지사항, 시스템 FAQ 조회

### 운영자

- 학생과 강사의 가입 승인/거절, 휴면 해제, 탈퇴 처리
- 강좌 개설, 수정, 상태 변경과 수강 신청 승인/거절
- 강의실, 과목, 교재 관리
- 강좌별 질문게시판과 자료실 관리
- LMS 공지사항, 시스템 FAQ 관리
- 로그인 기록 조회, 최근 10일간 접속 트래픽 확인
- 성적, 과제, 출석률, 별점에 대한 통계 차트 10종

### 관리자

- 운영자 목록과 상세 정보 조회
- 운영자 가입 승인/거절
- 운영자 직급 수정, 탈퇴 처리

## 서비스 구성

```mermaid
flowchart LR
    browser["웹 브라우저"]
    subgraph compose["Docker Compose"]
        app["app<br/>Spring Boot + JSP"]
        db[("mariadb<br/>MariaDB")]
        uploads[("uploads 볼륨<br/>업로드 파일")]
        dbvol[("db 볼륨<br/>DB 데이터")]
    end
    smtp["SMTP 서버<br/>기본값 Gmail"]
    captcha["Google reCAPTCHA"]

    browser -- "HTTP" --> app
    browser <-- "WebSocket /lms/chat" --> app
    browser --> captcha
    app -- "JDBC" --> db
    app --> uploads
    db --> dbvol
    app -- "STARTTLS" --> smtp
```

| 구성 요소 | 역할 |
| --- | --- |
| 앱 | 화면(JSP)과 비동기 API를 제공하고, 매월 휴면 전환 작업을 실행합니다. |
| MariaDB | 서비스 데이터를 저장합니다. 빈 볼륨으로 처음 시작할 때 스키마, FAQ 카테고리, 관리자 계정을 만듭니다. |
| 업로드 볼륨 | 과제, 자료실, 질문, 강의계획서 첨부파일과 프로필 사진을 보관합니다. |
| WebSocket 채팅 | 같은 채팅방에 접속한 사용자에게 메시지를 전달합니다. 대화 내용은 MariaDB에 저장합니다. |
| 메일 | 비밀번호 찾기에서 임시 비밀번호를 발송합니다. |

일부 화면은 jQuery, 글꼴, 아이콘을 외부 CDN에서 불러오므로 브라우저에 인터넷 연결이 필요합니다.

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| 언어 | Java 8, JavaScript, SQL |
| 백엔드 | Spring Boot 2.3.7, Spring MVC, Spring WebSocket, MyBatis Spring Boot Starter 2.1.4 |
| 화면 | JSP, JSTL, Argon Dashboard 1.1.2, Bootstrap 4.3.1, jQuery 3.5.1 / 3.3.1 |
| 데이터베이스 | MariaDB 13.1.2, MariaDB Connector/J |
| 빌드와 실행 | Maven, 내장 Tomcat, Docker, Docker Compose |

| 라이브러리 | 용도 |
| --- | --- |
| Lombok | VO의 반복 코드 생성 |
| Jackson | JSON 변환 |
| JavaMail 1.4.7 | 메일 발송 |
| Chart.js 2.8.0 | 통계 차트 |
| SmartEditor2 | 게시글과 과제 본문 편집 |
| Font Awesome, Nucleo Icons | 아이콘 |
| Google reCAPTCHA v2 | 회원가입과 로그인 화면의 자동 입력 방지 |

## 폴더 구조

```text
LMS-X
├── .env.example              환경변수 예시
├── docker-compose.yml        앱과 MariaDB 실행 구성
├── docker/db
│   ├── init                  스키마, 초기 데이터, 관리자 계정 생성
│   └── demo                  데모 데이터와 적재 스크립트
├── scripts/smoke.py          화면과 주요 기능 점검 스크립트
└── lms
    ├── Dockerfile
    ├── pom.xml
    └── src/main
        ├── java/gd/fintech/lms
        │   ├── student       학생 기능
        │   ├── teacher       강사 기능
        │   ├── manager       운영자 기능
        │   ├── admin         관리자 기능
        │   ├── common        경로, 접속 정보, .env 처리
        │   └── vo            데이터 객체
        ├── resources         애플리케이션 설정과 MyBatis 매퍼 XML
        └── webapp
            ├── WEB-INF/view  JSP 화면
            ├── assets        템플릿과 화면 라이브러리
            ├── resource      기본 이미지
            └── smarteditor2  웹 에디터
```

역할별 패키지는 `controller`, `service`, `mapper`로 나뉩니다. 비동기 요청은 `restcontroller`, `restservice`, `restmapper`에서 처리합니다.
로그인, 회원가입, 채팅 같은 공통 기능은 `gd.fintech.lms` 바로 아래의 같은 이름 패키지에 있습니다.

## 구동 방법

### 1. 환경변수 준비

저장소 최상위 폴더에서 예시 파일을 복사하고 필수 값을 채웁니다.

```bash
cp .env.example .env
```

필수 항목은 [환경변수](#환경변수)를 참고하세요. `.env`는 Git에 포함되지 않습니다.

### 2-A. Docker로 실행

Docker와 Docker Compose가 필요합니다.

```bash
docker compose up -d --build
docker compose ps
```

두 서비스가 `healthy` 상태가 되면 <http://localhost:8080/lms>로 접속합니다. 포트나 경로를 바꿨다면 주소도 맞춰 바꿉니다.

```bash
docker compose logs -f app   # 로그 확인
docker compose down          # 종료 (데이터 유지)
```

스키마와 관리자 계정은 DB 볼륨이 비어 있을 때만 만들어집니다. 이후 `.env`의 DB 비밀번호나 `ADMIN_*` 값을 바꿔도 기존 DB에는 반영되지 않습니다.
`docker compose down -v`는 DB와 업로드 파일을 모두 삭제하므로 주의하세요.

### 2-B. 로컬에서 실행

JDK 8과 MariaDB가 필요합니다. Maven은 저장소의 Maven Wrapper를 사용합니다.

직접 설치한 MariaDB를 쓴다면 DB와 사용자를 만들고 `docker/db/init`의 `01-schema.sql`, `02-seed.sql`을 순서대로 실행합니다. 관리자 계정은 `03-admin.sh`의 INSERT 문을 참고해 추가합니다.

DB만 Docker로 실행할 수도 있습니다. 이때 스키마와 관리자 계정은 자동으로 만들어집니다. 전체 Docker 구성과 같은 볼륨을 쓰므로 먼저 `docker compose down`으로 종료하세요.

```bash
docker compose run -d --name lms-db-local -p 127.0.0.1:3306:3306 mariadb
```

DB가 준비되면 앱을 실행합니다.

```bash
cd lms
sh mvnw spring-boot:run
```

실행 파일로 확인하려면 다음과 같이 빌드합니다.

```bash
cd lms
sh mvnw package
java -jar target/lms.jar
```

앱은 작업 폴더의 `.env`를 먼저 찾고, 없으면 상위 폴더의 `.env`를 읽습니다. 같은 이름의 시스템 환경변수가 있으면 그 값을 우선합니다.
업로드 파일은 기본적으로 작업 폴더의 `uploads`에 저장됩니다.

## 환경변수

값은 따옴표 없이 적습니다. 비밀번호에는 `$`, `#`, `\`, 공백을 쓰지 않습니다. 선택 항목을 비워 두면 기본값을 사용합니다.

### DB와 관리자 계정

| 항목 | 필수 | 기본값 | 설명 |
| --- | --- | --- | --- |
| `DB_PASSWORD` | 필수 | - | 앱이 사용하는 DB 계정의 비밀번호 |
| `DB_ROOT_PASSWORD` | Docker 필수 | - | MariaDB root 비밀번호 |
| `ADMIN_ID` | Docker 필수 | - | 처음 시작할 때 만들 관리자 아이디 |
| `ADMIN_PASSWORD` | Docker 필수 | - | 처음 시작할 때 만들 관리자 비밀번호 |
| `ADMIN_NAME` | 선택 | `관리자` | 관리자 이름 |
| `ADMIN_EMAIL` | 선택 | `admin@example.com` | 관리자 이메일 |
| `ADMIN_PHONE` | 선택 | `010-0000-0000` | 관리자 전화번호 |
| `DB_HOST` | 선택 | `localhost` | DB 주소. 로컬 실행에서만 사용 |
| `DB_PORT` | 선택 | `3306` | DB 포트. 로컬 실행에서만 사용 |
| `DB_NAME` | 선택 | `lms` | DB 이름 |
| `DB_USERNAME` | 선택 | `lms` | DB 사용자 |

### 앱

| 항목 | 필수 | 기본값 | 설명 |
| --- | --- | --- | --- |
| `APP_BIND` | 선택 | `127.0.0.1` | 호스트에서 포트를 열 주소. Docker에서만 사용 |
| `APP_PORT` | 선택 | `8080` | 접속 포트 |
| `APP_CONTEXT_PATH` | 선택 | `/lms` | 접속 경로 |
| `TZ` | 선택 | `Asia/Seoul` | 컨테이너 시간대. Docker에서만 사용 |
| `APP_FORWARD_HEADERS` | 선택 | `none` | TLS 프록시 뒤에서 실행할 때 `native`로 설정 |
| `APP_DEBUG` | 선택 | `false` | Spring Boot 디버그 로그 사용 여부 |
| `APP_LOG_LEVEL` | 선택 | `info` | 앱 로그 수준. `trace`로 두면 MyBatis 쿼리도 확인 가능 |

### 업로드, 메일, 데모

| 항목 | 필수 | 기본값 | 설명 |
| --- | --- | --- | --- |
| `UPLOAD_DIR` | 선택 | `./uploads` | 업로드 폴더. Docker에서는 볼륨을 사용하므로 적용되지 않음 |
| `UPLOAD_MAX_FILE_SIZE` | 선택 | `10MB` | 파일 하나의 최대 크기 |
| `UPLOAD_MAX_REQUEST_SIZE` | 선택 | `50MB` | 요청 하나의 최대 크기 |
| `LMS_MAIL_HOST` | 선택 | `smtp.gmail.com` | SMTP 서버 |
| `LMS_MAIL_PORT` | 선택 | `587` | SMTP 포트(STARTTLS) |
| `LMS_MAIL_USERNAME` | 메일 사용 시 필수 | - | SMTP 계정 |
| `LMS_MAIL_PASSWORD` | 메일 사용 시 필수 | - | SMTP 비밀번호. Gmail은 앱 비밀번호 사용 |
| `LMS_MAIL_FROM` | 선택 | `LMS_MAIL_USERNAME` 값 | 발신 주소 |
| `LMS_MAIL_FROM_NAME` | 선택 | `LMSX관리자` | 발신자 이름 |
| `DEMO_PASSWORD` | 데모 사용 시 필수 | - | 데모 계정의 공통 비밀번호 |

메일 설정이 없어도 앱은 실행됩니다. 다만 비밀번호 찾기는 메일 발송에 실패해도 비밀번호를 변경하므로, 메일을 설정한 뒤 사용하세요.

## 외부 키 발급

### Gmail 앱 비밀번호

1. 발송에 쓸 Google 계정에서 [2단계 인증](https://support.google.com/accounts/answer/185839?hl=ko)을 켭니다.
2. [앱 비밀번호 페이지](https://myaccount.google.com/apppasswords)에서 앱 비밀번호를 만듭니다.
3. `.env`의 `LMS_MAIL_USERNAME`에 Gmail 주소를, `LMS_MAIL_PASSWORD`에 발급된 16자리 비밀번호를 공백 없이 입력합니다.

조직 계정이거나, 고급 보호를 사용하거나, 2단계 인증에 보안 키만 등록했다면 앱 비밀번호 메뉴가 보이지 않을 수 있습니다. Google 계정 비밀번호를 바꾸면 기존 앱 비밀번호가 취소되므로 다시 발급해야 합니다.

참고: [앱 비밀번호로 로그인](https://support.google.com/accounts/answer/185833?hl=ko), [Gmail SMTP 설정](https://support.google.com/mail/answer/7104828?hl=ko)

### reCAPTCHA

회원가입 화면과, 로그인 실패가 반복된 로그인 화면에서 reCAPTCHA v2 체크박스를 사용합니다.
현재 사이트 키는 `.env`가 아니라 JSP에 직접 들어 있습니다. 체크 여부는 브라우저에서만 확인하며, 비밀 키를 사용하는 서버 검증은 구현되어 있지 않습니다.

별도 도메인에서 운영하려면 사이트 키를 새로 발급해 교체합니다.

1. [reCAPTCHA 등록 페이지](https://www.google.com/recaptcha/admin/create)에서 v2 체크박스 유형을 선택합니다.
2. 사용할 도메인을 등록합니다. 로컬에서도 쓰려면 개발용 키를 따로 만들고 `localhost`를 추가합니다.
3. 발급된 사이트 키로 `lms/src/main/webapp/WEB-INF/view`에 있는 다음 파일의 `data-sitekey` 값을 바꿉니다.
   - `login.jsp`
   - `studentSignup.jsp`
   - `teacherSignup.jsp`
   - `managerSignup.jsp`

함께 발급되는 비밀 키는 현재 코드에서 쓰지 않습니다. JSP나 저장소에 넣지 마세요.

참고: [reCAPTCHA 시작하기](https://developers.google.com/recaptcha/intro), [localhost 사용 안내](https://developers.google.com/recaptcha/docs/faq), [Google Cloud에서 키 만들기](https://docs.cloud.google.com/recaptcha/docs/create-key-website)

## 데모 데이터와 사용 방법

데모 데이터는 자동으로 들어가지 않습니다. 인물, 교재, 연락처는 모두 가상이며 날짜는 적재한 날을 기준으로 만들어집니다.
운영 데이터가 없는 새 DB에 한 번만 넣으세요.

`.env`에 `DEMO_PASSWORD`를 입력하고 서비스를 실행한 뒤 다음 명령을 사용합니다.

```bash
(set -a; . ./.env; set +a; docker compose exec -e DEMO_PASSWORD mariadb /opt/lms-demo/load.sh)
```

이 명령은 `.env`를 셸로 읽으므로 이름 등 모든 값에 공백이 없어야 합니다.
DB만 `lms-db-local` 컨테이너로 실행했다면 `docker compose exec` 부분을 `docker exec`로, `mariadb`를 `lms-db-local`로 바꿉니다.

| 역할 | 계정 | 상태 |
| --- | --- | --- |
| 학생 | `student01` ~ `student11` | 활성화 |
| 학생 | `student12` | 휴면 |
| 강사 | `teacher01` ~ `teacher03` | 활성화 |
| 운영자 | `manager01` ~ `manager03` | 활성화 |
| 승인 대기 | `student91`, `student92`, `teacher91`, `manager91` | 대기 |
| 관리자 | `.env`의 `ADMIN_ID` | 활성화 |

데모 계정의 비밀번호는 모두 `DEMO_PASSWORD` 값입니다. 관리자는 `ADMIN_PASSWORD`를 사용합니다.
로그인 화면에서 역할을 고른 뒤 다음 순서로 살펴볼 수 있습니다.

- **학생** `student01`: `Java 기초반`에서 공지, 자료, 출석을 확인하고 과제 제출과 최종평가 응시를 해 봅니다. 수강 신청 메뉴에서 `Java 심화반`을 신청할 수 있습니다.
- **강사** `teacher01`: `Java 기초반`에서 출석을 입력하고, 제출된 과제를 채점하고, 문제와 답안지를 확인합니다.
- **운영자** `manager01`: 가입 대기 학생과 강사를 승인하고, `웹 화면 만들기`의 수강 신청을 처리합니다. 통계 메뉴에서 차트를 확인합니다.
- **관리자**: 승인 대기 목록에서 `manager91`을 승인하고 운영자 목록에서 직급을 수정합니다.

회원가입의 주소 검색은 DB의 `address` 테이블을 조회합니다. 초기 데이터와 데모 데이터에는 주소가 없으므로, 새 계정을 가입시키려면 주소 데이터를 먼저 넣어야 합니다.

## 점검 스크립트

`scripts/smoke.py`는 실행 중인 서버에 네 역할로 로그인해 화면과 주요 기능을 점검합니다. Python 3 표준 라이브러리만 사용하며, 데모 데이터가 필요합니다.

```bash
# 조회 화면과 접근 제한 점검
(set -a; . ./.env; set +a; python3 scripts/smoke.py)

# 등록, 수정, 삭제, 업로드, 채점, 채팅까지 점검
(set -a; . ./.env; set +a; python3 scripts/smoke.py --write)
```

`--write`는 데이터를 변경하므로 점검용 DB에서만 사용하세요. 실패한 항목이 있으면 종료 코드 1을 반환합니다.

| 설정 | 설명 |
| --- | --- |
| `SMOKE_BASE_URL` | 대상 주소. 기본값은 `http://localhost:8080/lms` |
| `--state FILE` | `--write`와 함께 사용해 업로드한 파일 정보를 저장 |
| `--verify FILE` | 저장한 정보로 업로드 파일이 유지되는지 확인. 컨테이너를 다시 만든 뒤 사용 |

## 팀원과 담당 역할

| 이름 | 담당 역할 |
| --- | --- |
| 한재용 | 프로젝트 초기 구성, DB 스키마, 강사 기능(강좌, 과제, 출석부, 자료실, 시험, 쪽지, FAQ), Argon 템플릿 도입, 휴면계정, 회원가입 reCAPTCHA |
| 조성현 | 학생 기능(수강, 과제 제출, 평가 응시, 자료실, 출석, FAQ), 쪽지, 접속 현황과 로그인 기록, 실시간 채팅, 객관식 문제 관리, 수강 승인 |
| 김덕인 | 로그인과 권한 필터, 회원가입, 아이디/비밀번호 찾기, 마이페이지, 관리자의 운영자 승인, LMS 공지사항, 로그인 실패 시 reCAPTCHA |
| 김주성 | 학생 질문게시판, 강좌 공지사항, 강의계획서, 강사의 수강 학생 관리, 통계 메인, 학생/운영자 화면 CSS |
| 최형철 | 운영자의 강좌 개설과 관리, 강사의 강좌 공지사항, 강의계획서, 질문게시판과 댓글, 운영자 쪽지, 통계 백엔드 |
| 장지운 | 운영자의 학생/강사 관리와 승인, 강의실, 과목, 교재, FAQ, 질문게시판, 자료실, 로그인 기록 조회 |

통계, 화면 CSS, 유효성 검사는 팀원이 함께 작업했습니다.

## 개발 기간

프로젝트 전체 기간: 2020.11.30 ~ 2021.01.12

| 단계 | 기간 |
| --- | --- |
| 데이터베이스 설계 | 2020.11.30 ~ 2020.12.13 |
| 백엔드 | 2020.12.14 ~ 2021.01.12 |
| 프론트엔드 | 2020.12.28 ~ 2021.01.12 |

실시간 채팅은 프로젝트 기간이 끝난 뒤 2021년 1월에 추가했습니다.

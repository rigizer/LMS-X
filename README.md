# LMS-X

LMS-X는 교육기관의 강좌 운영을 위한 웹 기반 학습 관리 시스템(LMS)입니다.
학생, 강사, 운영자, 관리자가 각자의 화면에서 수강 신청, 출석, 과제, 평가, 공지, 통계 업무를 처리합니다.
6명이 진행한 팀 프로젝트입니다.

![운영자 대시보드. 최근 10일간 접속 트래픽과 접속자 현황](docs/images/manager-dashboard.png)

## 목차

- [주요 기능](#주요-기능)
- [서비스 구성](#서비스-구성)
- [기술 스택](#기술-스택)
- [폴더 구조](#폴더-구조)
- [구동 방법](#구동-방법)
- [환경변수](#환경변수)
- [운영 환경 설정](#운영-환경-설정)
- [외부 키 발급](#외부-키-발급)
- [데모 데이터와 사용 방법](#데모-데이터와-사용-방법)
- [API 문서](#api-문서)
- [점검 스크립트](#점검-스크립트)
- [자동 점검과 릴리스](#자동-점검과-릴리스)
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

| 로그인 | 회원가입 |
| --- | --- |
| ![역할을 고르고 아이디와 비밀번호를 입력하는 로그인 화면](docs/images/login.png) | ![학생 회원가입 입력 화면](docs/images/signup.png) |

![실시간 채팅에서 학생과 강사가 대화하는 화면](docs/images/chat.png)

### 학생

- 강좌 목록 조회, 수강 신청과 취소, 수강 후기와 별점 작성
- 강의계획서, 강좌 공지사항, 자료실 조회
- 과제 제출, 수정, 삭제와 파일 첨부
- 객관식 최종평가 응시, 평가 기간이 끝난 뒤 점수 확인
- 월별 출석 현황과 출석률 확인
- 질문게시판 글과 댓글 작성, 비밀글
- LMS 공지사항, 시스템 FAQ 조회

| 내 강좌 | 수강 신청 |
| --- | --- |
| ![학생이 수강 중인 강좌 목록](docs/images/student-lectures.png) | ![신청할 수 있는 강좌 목록](docs/images/student-registration.png) |

| 과제 결과 | 최종평가 응시 |
| --- | --- |
| ![제출한 과제의 점수와 강사 피드백](docs/images/student-report.png) | ![객관식 최종평가 문제를 푸는 화면](docs/images/student-test.png) |

### 강사

- 담당 강좌와 수강 학생 조회
- 강의계획서, 강좌 공지사항, 자료실 관리
- 과제 출제, 제출물 확인, 점수와 피드백 입력
- 평가 일정, 객관식 문제와 보기 관리, 학생 답안지 조회
- 월별 출석부에서 날짜를 골라 출석 입력
- 질문게시판 답변 댓글 작성
- 마이페이지에서 경력 관리
- LMS 공지사항, 시스템 FAQ 조회

| 강좌 홈 | 월별 출석부 |
| --- | --- |
| ![강좌 정보와 최근 공지사항이 있는 강사의 강좌 홈](docs/images/teacher-lecture.png) | ![날짜를 골라 출석을 입력하는 월별 출석부 달력](docs/images/teacher-attendance.png) |

![학생별 과제 제출 현황과 점수](docs/images/teacher-report.png)

### 운영자

- 학생과 강사의 가입 승인/거절, 휴면 해제, 탈퇴 처리
- 강좌 개설, 수정, 상태 변경과 수강 신청 승인/거절
- 강의실, 과목, 교재 관리
- 강좌별 질문게시판과 자료실 관리
- LMS 공지사항, 시스템 FAQ 관리
- 로그인 기록 조회, 최근 10일간 접속 트래픽 확인
- 성적, 과제, 출석률, 별점에 대한 통계 차트 10종

| 수강 승인 | 통계 차트 |
| --- | --- |
| ![강좌별 수강 신청 승인과 거절 화면](docs/images/manager-approval.png) | ![강좌를 골라 학생별 과제 점수 평균을 비교하는 막대 차트](docs/images/manager-chart.png) |

### 관리자

- 운영자 목록과 상세 정보 조회
- 운영자 가입 승인/거절
- 운영자 직급 수정, 탈퇴 처리
- API 문서 조회 (사용하도록 설정한 경우)

![가입을 신청한 운영자를 승인하거나 거절하는 화면](docs/images/admin-approval.png)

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

화면 라이브러리는 저장소에 포함되어 있습니다. 웹 글꼴과 reCAPTCHA는 Google 서버에서 불러오므로 브라우저에 인터넷 연결이 필요합니다.

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| 언어 | Java 25, JavaScript, SQL |
| 백엔드 | Spring Boot 4.2.1, Spring MVC, Spring WebSocket, MyBatis Spring Boot Starter 4.1.0 |
| 화면 | JSP, JSTL, Argon Dashboard 1.1.2, Bootstrap 4.6.2, jQuery 3.8.0 |
| 데이터베이스 | MariaDB 13.1.2, MariaDB Connector/J |
| 빌드와 실행 | Maven 3.10.3, 내장 Tomcat, Docker, Docker Compose |
| 자동화 | GitHub Actions |

| 라이브러리 | 용도 |
| --- | --- |
| Lombok | VO의 반복 코드 생성 |
| Jackson 3 | JSON 변환 |
| springdoc-openapi 3.3.1 | API 문서(Swagger UI) |
| Spring Security Crypto | 비밀번호 BCrypt 암호화 |
| OWASP Java HTML Sanitizer | 에디터 본문에서 허용한 HTML만 저장 |
| Jakarta Mail | 메일 발송 |
| Chart.js 2.9.4 | 통계 차트 |
| SmartEditor2 2.10.0 | 게시글과 과제 본문 편집 |
| Font Awesome 5.15.4, Nucleo Icons | 아이콘 |
| Google reCAPTCHA v2 | 회원가입과 로그인 화면의 자동 입력 방지 |

## 폴더 구조

```text
LMS-X
├── .env.example              환경변수 예시
├── .github                   자동 점검과 릴리스
├── docker-compose.yml        앱과 MariaDB 실행 구성
├── docker-compose.external-db.yml  실행 중인 MariaDB에 앱만 연결하는 구성
├── deploy                   릴리스 자동 배포 스크립트와 실행 구성
├── docker/db
│   ├── init                  스키마, 초기 데이터, 관리자 계정 생성
│   ├── migration             기존 DB 변경 SQL
│   └── demo                  데모 데이터와 적재 스크립트
├── docs/images               README 화면 이미지
├── scripts
│   ├── smoke.py              화면과 주요 기능 점검
│   └── security_check.py     권한과 요청 제한 점검
└── lms
    ├── Dockerfile
    ├── pom.xml
    ├── src/test              단위 테스트
    └── src/main
        ├── java/gd/fintech/lms
        │   ├── student       학생 기능
        │   ├── teacher       강사 기능
        │   ├── manager       운영자 기능
        │   ├── admin         관리자 기능
        │   ├── swagger       API 문서 설정
        │   ├── common        파일, 비밀번호, 요청 제한, .env 처리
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

저장소를 받은 뒤 최상위 폴더에서 예시 파일을 복사하고 필수 값을 채웁니다.

```bash
git clone https://github.com/rigizer/LMS-X.git
cd LMS-X
cp .env.example .env
```

필수 항목은 [환경변수](#환경변수)를 참고하세요. `.env`는 Git에 포함되지 않습니다.

### 2-A. Docker로 실행

Docker와 Docker Compose가 필요합니다. `docker-compose` 명령으로 설치했다면 아래의 `docker compose`를 `docker-compose`로 바꿔 실행합니다.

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

JDK 25와 MariaDB가 필요합니다. Maven은 저장소의 Maven Wrapper를 사용합니다.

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

### 2-C. 릴리스 파일로 실행

소스를 빌드하지 않고 [릴리스](https://github.com/rigizer/LMS-X/releases)의 파일로 실행할 수 있습니다. JDK 25와 MariaDB가 필요합니다.

1. `lms.jar`, `lms-setup.zip`, `SHA256SUMS`를 같은 폴더에 받습니다.
2. 파일을 확인하고 압축을 푼 뒤 `.env`에 값을 채웁니다.

   ```bash
   sha256sum -c SHA256SUMS
   unzip lms-setup.zip
   cp .env.example .env
   ```

3. 빈 DB에 `db/01-schema.sql`, `db/02-seed.sql`을 순서대로 실행하고, `db/03-admin.sh`의 INSERT 문을 참고해 관리자 계정을 추가합니다.
4. 앱을 실행하고 <http://localhost:8080/lms>로 접속합니다.

   ```bash
   java -jar lms.jar
   ```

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
| `DB_HOST` | 선택 | `localhost` | DB 주소. 로컬 실행과 외부 DB 구성에서 사용(외부 DB 구성에서는 필수) |
| `DB_PORT` | 선택 | `3306` | DB 포트. 로컬 실행과 외부 DB 구성에서 사용 |
| `DB_NAME` | 선택 | `lms` | DB 이름 |
| `DB_USERNAME` | 선택 | `lms` | DB 사용자 |
| `DB_NETWORK` | 외부 DB 구성 필수 | - | DB 컨테이너가 연결된 Docker 네트워크 이름 |

### 앱

| 항목 | 필수 | 기본값 | 설명 |
| --- | --- | --- | --- |
| `APP_BIND` | 선택 | `127.0.0.1` | 호스트에서 포트를 열 주소. Docker에서만 사용 |
| `APP_PORT` | 선택 | `8080` | 접속 포트 |
| `APP_CONTEXT_PATH` | 선택 | `/lms` | 접속 경로 |
| `TZ` | 선택 | `Asia/Seoul` | 컨테이너 시간대. Docker에서만 사용 |
| `APP_FORWARD_HEADERS` | 선택 | `none` | TLS 프록시 뒤에서 실행할 때 `native`로 설정 |
| `APP_COOKIE_SECURE` | HTTPS 운영 시 필수 | `false` | `true`면 로그인 쿠키를 HTTPS에서만 전송. HTTP 접속에서는 로그인이 유지되지 않음 |
| `APP_SWAGGER_ENABLED` | 선택 | `false` | API 문서 사용 여부 |
| `APP_SWAGGER_ADMIN_ONLY` | 선택 | `true` | API 문서를 관리자에게만 공개. 로컬 개발에서만 `false` 사용 |
| `APP_DEBUG` | 선택 | `false` | Spring Boot 디버그 로그 사용 여부 |
| `APP_LOG_LEVEL` | 선택 | `info` | 앱 로그 수준. SQL 로그는 포함하지 않음 |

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
| `DEMO_PASSWORD` | 데모 사용 시 필수 | - | 데모 계정의 공통 비밀번호. 영문과 숫자를 포함한 8~18자 |

메일 설정이 없어도 앱은 실행됩니다. 이때 비밀번호 찾기 메일은 발송되지 않으며, 발송에 실패하면 기존 비밀번호를 그대로 유지합니다.

## 운영 환경 설정

### HTTPS 프록시

앱은 HTTP로 실행하고, 앞에 둔 프록시에서 HTTPS를 처리합니다. `.env`에 다음 값을 지정합니다.

```properties
APP_FORWARD_HEADERS=native
APP_COOKIE_SECURE=true
```

프록시는 원래 주소와 접속 정보를 전달하고, 채팅에 쓰는 WebSocket 연결을 허용해야 합니다. Nginx의 `server` 블록 예시입니다.

```nginx
client_max_body_size 50m;

location /lms/ {
    proxy_pass http://127.0.0.1:8080;
    proxy_http_version 1.1;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-For $remote_addr;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header Upgrade $http_upgrade;
    proxy_set_header Connection "upgrade";
}
```

앱 포트는 외부에 직접 열지 않습니다. `APP_BIND` 기본값은 같은 컴퓨터의 접속만 허용합니다.

### 기존 DB 올리기

새로 만든 DB에는 필요하지 않습니다. 기존 DB는 아래에서 해당하는 파일만 이름순으로 적용합니다.

| 파일 | 적용할 DB |
| --- | --- |
| `2026-12-account-password.sql` | `account.account_pw`가 `varchar(100)`보다 짧은 DB |
| `2026-12-question-password.sql` | `question.question_password`가 `varchar(100)`보다 짧은 DB |
| `2026-12-report-submit-unique.sql` | `report_submit`에 `UK_report_submit_report_account` 키가 없는 DB |

1. 앱을 멈추고 DB와 업로드 파일을 백업합니다.
2. `docker/db/migration`에서 해당하는 파일을 이름순으로 실행합니다. `2026-12-report-submit-unique.sql`은 아래의 중복 확인을 먼저 합니다.
3. 앱을 실행합니다.

Docker로 실행 중인 DB는 다음 명령을 사용합니다.

```bash
docker compose stop app
docker compose exec -T mariadb sh -c 'MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb-dump -uroot "$MARIADB_DATABASE"' > lms-backup.sql
docker compose exec -T mariadb sh -c 'MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb -uroot "$MARIADB_DATABASE"' < docker/db/migration/2026-12-account-password.sql
docker compose exec -T mariadb sh -c 'MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb -uroot "$MARIADB_DATABASE"' < docker/db/migration/2026-12-question-password.sql
docker compose exec -T mariadb sh -c 'MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb -uroot "$MARIADB_DATABASE"' < docker/db/migration/2026-12-report-submit-unique.sql
docker compose up -d --build
```

백업 파일에는 개인정보가 들어 있으므로 저장소 밖의 안전한 곳으로 옮깁니다.
계정 비밀번호는 각 회원이 로그인할 때, 비밀글 비밀번호는 앱을 시작할 때 BCrypt 암호화 값으로 바뀝니다. 바뀐 값은 원래 값으로 되돌릴 수 없으므로, 변경 전으로 돌아가려면 백업한 DB를 복원해야 합니다.

#### 중복 제출 확인

`2026-12-report-submit-unique.sql`은 한 학생이 같은 과제를 두 번 제출하지 못하게 하는 키를 추가합니다. 먼저 이미 중복된 제출이 있는지 조회합니다.

```sql
SELECT s.report_no, s.account_id, s.report_submit_no, s.report_submit_createdate, s.report_submit_point,
       (SELECT COUNT(*) FROM report_submit_file f WHERE f.report_submit_no = s.report_submit_no) AS files
FROM report_submit s
JOIN (SELECT report_no, account_id FROM report_submit GROUP BY report_no, account_id HAVING COUNT(*) > 1) d
  ON d.report_no = s.report_no AND d.account_id = s.account_id
ORDER BY s.report_no, s.account_id, s.report_submit_no;
```

- 결과가 없으면 그대로 실행합니다.
- 결과가 있으면 그 학생의 과제 상세 화면이 열리지 않고, SQL은 오류 1062로 끝나고, 데이터와 테이블은 바뀌지 않습니다. 점수와 첨부파일을 보고 남길 제출을 정한 뒤, 나머지는 `report_submit_file`, `report_submit` 순서로 해당 `report_submit_no`의 행을 지우고 다시 실행합니다. DB에서 지운 첨부파일은 업로드 폴더의 `reportSubmitFile`에 남으므로, 필요하면 지우기 전에 `report_submit_file_uuid`를 적어 두고 따로 지웁니다.
- 키가 이미 있으면 아무것도 바꾸지 않으므로 다시 실행해도 됩니다.

키가 없어도 앱은 실행됩니다.

### 실행 중인 DB에 연결하기

이미 Docker로 실행 중인 MariaDB가 있으면 `docker-compose.external-db.yml`로 앱만 실행합니다. DB 컨테이너를 만들지 않고, 스키마와 초기 데이터, 관리자 계정도 넣지 않습니다.

1. DB 컨테이너의 이름과 네트워크를 확인합니다.

   ```bash
   docker ps
   docker inspect -f '{{range $name, $_ := .NetworkSettings.Networks}}{{println $name}}{{end}}' <DB 컨테이너>
   ```

2. `.env`에 접속 정보를 적습니다. `ADMIN_*`와 `DB_ROOT_PASSWORD`는 필요하지 않습니다.

   ```properties
   DB_HOST=<DB 컨테이너>
   DB_PORT=3306
   DB_NAME=lms
   DB_USERNAME=lms
   DB_PASSWORD=
   DB_NETWORK=<네트워크>
   ```

3. 기존 LMS 데이터가 있으면 [기존 DB 올리기](#기존-db-올리기)의 백업과 컬럼 변경을 먼저 진행합니다. 빈 DB라면 [릴리스 파일로 실행](#2-c-릴리스-파일로-실행)의 3번처럼 스키마를 넣습니다.
   - 그 절의 `docker compose` 명령은 `docker-compose.yml`의 DB에만 맞습니다. 여기서는 `docker compose exec -T mariadb`를 `docker exec -i <DB 컨테이너>`로 바꾸고, `docker compose stop`과 `docker compose up`은 실행하지 않습니다.
   - DB 컨테이너에 `MARIADB_ROOT_PASSWORD`나 `MARIADB_DATABASE` 환경변수가 없으면 해당 값을 직접 지정합니다. 컬럼을 변경하기 전에 백업 파일에 내용이 있는지 확인합니다.
4. 앱을 실행합니다.

   ```bash
   docker compose -f docker-compose.external-db.yml up -d --build
   ```

DB 계정에는 해당 DB의 `SELECT`, `INSERT`, `UPDATE`, `DELETE`, `EXECUTE` 권한이 필요합니다. 업로드 파일은 `uploads` 볼륨에 저장됩니다. 기존 파일이 있으면 4번 전에 폴더의 절대 경로를 넣어 옮깁니다.

```bash
docker compose -f docker-compose.external-db.yml build
docker compose -f docker-compose.external-db.yml run --rm -u root --entrypoint sh -v <기존 업로드 폴더>:/from:ro app -c 'cp -r /from/. /data/uploads/ && chown -R lms:lms /data/uploads'
```

### 알아둘 동작

- **첨부파일 형식**: 문서(`pdf`, `hwp`, `hwpx`, `doc`, `docx`, `xls`, `xlsx`, `ppt`, `pptx`, `odt`, `ods`, `odp`, `rtf`, `txt`, `csv`, `md`), 이미지(`jpg`, `jpeg`, `png`, `gif`, `bmp`, `webp`), 압축(`zip`, `7z`, `rar`, `alz`, `egg`, `tar`, `gz`, `tgz`), 영상과 음성(`mp4`, `avi`, `mov`, `mkv`, `wmv`, `mp3`, `wav`, `m4a`), 소스(`java`, `py`, `sql`, `c`, `cpp`, `h`, `cs`, `kt`, `ipynb`)
- **프로필 사진**: JPG, PNG, GIF만 등록할 수 있습니다.
- **첨부파일 내려받기**: 로그인한 뒤 해당 강좌에 권한이 있어야 합니다.
- **아이디와 비밀번호**: 아이디는 영문과 숫자 4~12자, 비밀번호는 영문과 숫자를 포함한 8~18자입니다.
- **요청 제한**: 로그인에 여러 번 실패하면 최대 10분간 로그인이 제한됩니다. 회원가입, 중복 확인, 비밀번호 찾기에도 횟수 제한이 있습니다. 앱을 다시 시작하면 초기화됩니다.
- **오래 열어 둔 화면**: 로그인이 만료되거나 다른 계정으로 바뀌면 저장 요청이 거부됩니다. 다시 로그인한 뒤 진행합니다.
- **동시 요청**: 같은 글이나 계정에 요청이 겹칠 때의 처리 방식은 [동시 요청 오류 해결 기록](docs/troubleshooting/concurrent-update.md)에 정리했습니다.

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

이 명령은 `.env`를 셸로 읽으므로 이름 등 모든 값에 공백이나 셸 특수 문자가 없어야 합니다.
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

회원가입의 주소 검색은 DB의 `address` 테이블을 조회합니다. 초기 데이터와 데모 데이터에는 주소가 없으므로, 새 계정을 가입시키려면 주소 데이터를 먼저 넣어야 합니다. 도로명은 두 글자 이상 입력해야 하고, 한 번에 200건까지 보여 줍니다. 결과가 더 많으면 `세종대로 110`처럼 건물번호를 함께 입력합니다.

## API 문서

화면에서 사용하는 REST API를 Swagger UI로 확인할 수 있습니다. 기본값은 사용하지 않음입니다.

1. `.env`에 `APP_SWAGGER_ENABLED=true`를 입력하고 앱을 다시 실행합니다. Docker에서는 `docker compose up -d`를 사용합니다.
2. 로그인 화면에서 관리자로 로그인합니다.
3. <http://localhost:8080/lms/swagger-ui.html>로 접속하고 오른쪽 위에서 역할별 문서를 고릅니다.

![Swagger UI의 학생 API 목록](docs/images/swagger.png)

`Try it out`으로 보낸 요청은 실제 데이터를 바꿉니다. 운영 DB에서는 실행하지 마세요.
학생, 강사, 운영자 API를 실행하려면 해당 역할로 로그인해야 합니다. 이때 문서도 계속 보려면 로컬 개발 환경에서만 `APP_SWAGGER_ADMIN_ONLY=false`로 설정합니다. 이 설정에서는 로그인하지 않아도 문서를 볼 수 있습니다.

## 점검 스크립트

두 스크립트 모두 Python 3 표준 라이브러리만 사용하며, 데모 데이터를 넣은 서버가 실행 중이어야 합니다.

| 스크립트 | 점검 내용 |
| --- | --- |
| `scripts/smoke.py` | 네 역할로 로그인해 화면과 주요 기능이 동작하는지 확인 |
| `scripts/security_check.py` | 다른 사용자의 자료 접근, 잘못된 요청, 요청 횟수 제한이 거부되는지 확인 |

```bash
# 조회 화면과 접근 제한 점검
(set -a; . ./.env; set +a; TZ=Asia/Seoul python3 scripts/smoke.py)

# 등록, 수정, 삭제, 업로드, 채점, 채팅까지 점검
(set -a; . ./.env; set +a; TZ=Asia/Seoul python3 scripts/smoke.py --write)

# 권한과 요청 제한 점검
(set -a; . ./.env; set +a; TZ=Asia/Seoul python3 scripts/security_check.py)
```

`smoke.py --write`와 `security_check.py`는 데이터를 변경하므로 점검용 DB에서만 사용하세요.
`security_check.py`를 실행하면 같은 IP의 중복 확인과 비밀번호 찾기가 최대 1시간 동안 제한됩니다. 앱을 다시 시작하면 풀립니다.
실패한 항목이 있으면 종료 코드 1을 반환합니다.

| 설정 | 설명 |
| --- | --- |
| `SMOKE_BASE_URL` | 두 스크립트의 대상 주소. 기본값은 `http://localhost:8080/lms` |
| `smoke.py --state FILE` | `--write`와 함께 사용해 업로드한 파일 정보를 저장 |
| `smoke.py --verify FILE` | 저장한 정보로 업로드 파일이 유지되는지 확인. 컨테이너를 다시 만든 뒤 사용 |

## 자동 점검과 릴리스

- **Pull Request**: 빌드, 단위 테스트, Docker 실행, 점검 스크립트 두 개를 차례로 실행합니다.
- **`main` 푸시**: 같은 점검을 통과하면 GitHub 릴리스를 자동으로 만듭니다. `docs` 폴더와 최상위 Markdown 파일만 바뀐 경우는 제외합니다.
- **릴리스 태그**: `커밋 날짜-커밋 시각-커밋 해시` 형식입니다.

| 릴리스 파일 | 내용 |
| --- | --- |
| `lms.jar` | 실행 파일 |
| `lms-setup.zip` | `.env.example`, 새 DB용 초기화 파일, 기존 DB용 변경 SQL |
| `SHA256SUMS` | 파일 확인용 체크섬 |

### 서버에 자동 배포

`deploy/auto-deploy.sh`는 서버에서 최신 릴리스를 주기적으로 확인하고 앱 컨테이너만 교체합니다. 서버가 GitHub에 접속하는 방식이라 외부에서 접속할 포트나 GitHub에 등록할 서버 비밀번호가 필요 없습니다.

- 체크섬과 태그의 커밋이 `main`에 있는지 확인합니다. 지금보다 이전 커밋으로는 내려가지 않습니다.
- 적용하지 않은 `db/migration` SQL이 있으면 멈추고 로그에 남깁니다. DB는 바꾸지 않습니다.
- 새 버전이 정상적으로 시작되지 않으면 이전 버전으로 복구하고, 실패한 버전은 다시 시도하지 않습니다.
- 교체하는 동안 접속이 끊기고, 로그인한 사용자는 다시 로그인해야 합니다.

Docker Compose와 Python 3가 있는 Linux 서버, 실행 중인 MariaDB, `docker` 명령을 쓸 수 있는 계정이 필요합니다. 이 계정은 서버의 관리자와 같은 권한을 가지므로 다른 사람과 함께 쓰지 않습니다.

1. `deploy` 폴더의 파일을 서버의 전용 폴더에 복사하고 `.env`를 만듭니다. [실행 중인 DB에 연결하기](#실행-중인-db에-연결하기)의 항목에 `LMS_RELEASE=<릴리스 태그>`를 더하고 권한을 `600`으로 바꿉니다. 바꿀 설정이 있으면 `auto-deploy.conf.example`을 `auto-deploy.conf`로 복사해 고칩니다.
2. DB에 그 릴리스의 스키마와 변경 SQL이 모두 적용돼 있는지 확인하고 앱을 실행합니다. 계정의 UID와 GID가 1000이 아니면 `.env`에 `APP_UID`와 `APP_GID`를 적습니다.

   ```bash
   mkdir -p uploads
   ./auto-deploy.sh init
   docker compose up -d
   ./auto-deploy.sh check
   ```

3. `crontab -e`로 10분마다 확인하도록 등록합니다.

   ```cron
   */10 * * * * /<전용 폴더>/auto-deploy.sh run >/dev/null 2>&1
   ```

| 명령 | 동작 |
| --- | --- |
| `./auto-deploy.sh status` | 버전과 최근 로그 표시 |
| `./auto-deploy.sh off`, `on` | 자동 배포 끄기와 켜기. `auto-deploy.off` 파일이 있으면 꺼진 상태 |
| `./auto-deploy.sh deploy <태그>` | 지정한 버전으로 교체. 실패했던 버전도 다시 시도 |
| `./auto-deploy.sh previous` | 직전 버전으로 교체. DB는 되돌리지 않음 |
| `./auto-deploy.sh migrated <파일 이름>` | 직접 실행한 변경 SQL을 기록 |

로그는 `auto-deploy/deploy.log`에 남고 1MB가 넘으면 이전 파일 하나만 보관합니다.

## 팀원과 담당 역할

<table>
  <thead>
    <tr>
      <th nowrap>이름</th>
      <th>담당 역할</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td nowrap>한재용(<a href="https://github.com/rigizer">@rigizer</a>)</td>
      <td>프로젝트 초기 구성, DB 스키마, 강사 기능(강좌, 과제, 출석부, 자료실, 시험, 쪽지, FAQ), Argon 템플릿 도입, 휴면계정, 회원가입 reCAPTCHA</td>
    </tr>
    <tr>
      <td nowrap>조성현(<a href="https://github.com/ccb8306">@ccb8306</a>)</td>
      <td>학생 기능(수강, 과제 제출, 평가 응시, 자료실, 출석, FAQ), 쪽지, 접속 현황과 로그인 기록, 실시간 채팅, 객관식 문제 관리, 수강 승인</td>
    </tr>
    <tr>
      <td nowrap>김덕인(<a href="https://github.com/kdi0905">@kdi0905</a>)</td>
      <td>로그인과 권한 필터, 회원가입, 아이디/비밀번호 찾기, 마이페이지, 관리자의 운영자 승인, LMS 공지사항, 로그인 실패 시 reCAPTCHA</td>
    </tr>
    <tr>
      <td nowrap>김주성(<a href="https://github.com/jooseongkim">@jooseongkim</a>)</td>
      <td>학생 질문게시판, 강좌 공지사항, 강의계획서, 강사의 수강 학생 관리, 통계 메인, 학생/운영자 화면 CSS</td>
    </tr>
    <tr>
      <td nowrap>최형철(<a href="https://github.com/pad0108">@pad0108</a>)</td>
      <td>운영자의 강좌 개설과 관리, 강사의 강좌 공지사항, 강의계획서, 질문게시판과 댓글, 운영자 쪽지, 통계 백엔드</td>
    </tr>
    <tr>
      <td nowrap>장지운(<a href="https://github.com/jgw0704">@jgw0704</a>)</td>
      <td>운영자의 학생/강사 관리와 승인, 강의실, 과목, 교재, FAQ, 질문게시판, 자료실, 로그인 기록 조회</td>
    </tr>
  </tbody>
</table>

통계, 화면 CSS, 유효성 검사는 팀원이 함께 작업했습니다.

## 개발 기간

프로젝트 기간: 2020.11.30 ~ 2021.01.12

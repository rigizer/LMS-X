#!/bin/bash
# 최초 기동시 .env의 ADMIN_* 값으로 관리자 계정을 생성
# (비밀번호는 PASSWORD() 형식으로 넣고, 첫 로그인 때 앱이 BCrypt로 바꿈)
set -eu

: "${ADMIN_ID:?ADMIN_ID 값이 필요합니다}"
: "${ADMIN_PASSWORD:?ADMIN_PASSWORD 값이 필요합니다}"

esc() {
	printf '%s' "$1" | sed -e 's/\\/\\\\/g' -e "s/'/''/g"
}

MYSQL_PWD="$MARIADB_ROOT_PASSWORD" mariadb --protocol=socket -uroot --default-character-set=utf8mb4 "$MARIADB_DATABASE" <<SQL
INSERT INTO account (account_id, account_pw, account_state, account_level, account_createdate, account_updatedate)
VALUES ('$(esc "$ADMIN_ID")', PASSWORD('$(esc "$ADMIN_PASSWORD")'), '활성화', 4, NOW(), NOW());
INSERT INTO admin (admin_id, admin_email, admin_phone, admin_name)
VALUES ('$(esc "$ADMIN_ID")', '$(esc "${ADMIN_EMAIL:-admin@example.com}")', '$(esc "${ADMIN_PHONE:-010-0000-0000}")', '$(esc "${ADMIN_NAME:-관리자}")');
SQL

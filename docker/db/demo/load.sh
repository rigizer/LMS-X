#!/bin/bash
# 데모 데이터 적재 (기본 실행에는 포함되지 않음)
# 사용법 : docker-compose exec -e DEMO_PASSWORD mariadb /opt/lms-demo/load.sh
set -eu

: "${DEMO_PASSWORD:?DEMO_PASSWORD 값이 필요합니다}"

pw=$(printf '%s' "$DEMO_PASSWORD" | sed -e 's/\\/\\\\/g' -e "s/'/''/g")
{
	printf "SET @demo_pw = '%s';\n" "$pw"
	cat "$(dirname "$0")/demo.sql"
} | MYSQL_PWD="$MARIADB_PASSWORD" mariadb -u"$MARIADB_USER" --default-character-set=utf8mb4 "$MARIADB_DATABASE"
echo "데모 데이터를 넣었습니다."

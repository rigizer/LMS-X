#!/bin/bash
# 빌드 결과에서 배포 파일을 모으고, 들어가면 안 되는 내용이 있는지 검사
# 사용법 : package.sh <빌드 폴더> <출력 폴더>  (저장소 최상위 폴더에서 실행)
set -euo pipefail

target=$1
dist=$2

fail() {
	echo "::error::$1"
	exit 1
}

# 실행 파일은 이름을 고정하지 않고 찾되, 정확히 하나여야 함
[ -d "$target" ] || fail "빌드 폴더가 없습니다 : $target"
found=$(find "$target" -maxdepth 1 -type f \( -name '*.jar' -o -name '*.war' \) | sort)
[ -n "$found" ] || fail "실행 파일(jar, war)이 없습니다 : $target"
if [ "$(wc -l <<<"$found")" -ne 1 ]; then
	echo "$found"
	fail "실행 파일이 둘 이상이라 배포할 파일을 정할 수 없습니다."
fi
unzip -tqq "$found" || fail "실행 파일이 손상되었습니다 : $found"

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

# 설정과 DB 초기화 파일은 목록에 적은 것만 넣음 (기존 DB용 변경 파일은 전부)
[ -z "$(grep -vE '^[[:space:]]*(#|$)|^[A-Za-z0-9_]+=$' .env.example || true)" ] ||
	fail ".env.example에 값이 들어 있습니다."
mkdir -p "$work/setup/db/migration"
cp .env.example "$work/setup/"
cp docker/db/init/01-schema.sql docker/db/init/02-seed.sql docker/db/init/03-admin.sh "$work/setup/db/"
cp docker/db/migration/*.sql "$work/setup/db/migration/"

rm -rf "$dist"
mkdir -p "$dist"
out=$(cd "$dist" && pwd)
cp "$found" "$out/"
(cd "$work/setup" && zip -qrX "$out/lms-setup.zip" .env.example db)

# 비밀 값은 로그에 남지 않도록 파일 이름만 출력
for file in "$out"/*; do
	name=${file##*/}
	unzip -Z1 "$file" >"$work/names"
	if grep -iE '(^|/)\.env($|\.)|(^|/)(demo\.sql|id_rsa|id_ed25519)$|(^|/)db/demo/|\.(pem|key|p12|pfx|jks|keystore)$' "$work/names" |
		grep -vE '(^|/)\.env\.example$'; then
		fail "$name 안에 넣으면 안 되는 파일이 있습니다."
	fi

	rm -rf "$work/content"
	mkdir "$work/content"
	unzip -qq "$file" -d "$work/content"
	if grep -rlaE -e '-----BEGIN ([A-Z]+ )*PRIVATE KEY-----|gh[pousr]_[A-Za-z0-9]{36}|github_pat_[A-Za-z0-9_]{50}|AKIA[0-9A-Z]{16}' "$work/content"; then
		fail "$name 안에 비밀 키로 보이는 내용이 있습니다."
	fi
	if grep -rlaF -e '@demo_pw' -e 'manager91@example.com' "$work/content"; then
		fail "$name 안에 데모 데이터가 있습니다."
	fi
	# 설정 파일의 비밀 값은 비어 있거나 기본값 없는 환경변수 참조여야 함
	while IFS= read -r config; do
		secrets=$(grep -iE '^[^#=:]*(password|secret|token|api-?key)[^=:]*[=:]' "$config" || true)
		if [ -n "$(grep -vE '^[^=:]*[=:][[:space:]]*(\$\{[A-Za-z0-9_.]+:?\})?[[:space:]]*$' <<<"$secrets" || true)" ]; then
			fail "$name 안의 ${config##*/}에 비밀 값이 직접 들어 있습니다."
		fi
	done < <(find "$work/content" -type f \( -name 'application*.properties' -o -name 'application*.yml' -o -name 'application*.yaml' \))
done

(cd "$out" && sha256sum -- "${found##*/}" lms-setup.zip >SHA256SUMS && cat SHA256SUMS)

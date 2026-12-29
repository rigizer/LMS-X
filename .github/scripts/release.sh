#!/bin/bash
# 점검을 마친 파일로 현재 커밋의 GitHub 릴리스를 생성
# 태그가 커밋에서 정해지므로 같은 커밋으로 다시 실행해도 릴리스는 하나만 생김
# 사용법 : GH_TOKEN, GH_REPO를 지정하고 release.sh <배포 파일 폴더>
set -euo pipefail

dist=$1
: "${GH_REPO:?GH_REPO 값이 필요합니다}"

fail() {
	echo "::error::$1"
	exit 1
}
skip() {
	echo "::notice::$1"
	exit 0
}

(cd "$dist" && sha256sum -c SHA256SUMS) || fail "배포 파일의 체크섬이 맞지 않습니다."
app=$(find "$dist" -maxdepth 1 -type f \( -name '*.jar' -o -name '*.war' \))
[ -f "$app" ] || fail "실행 파일이 정확히 하나여야 합니다."

# 태그 : 커밋 시각(한국 시간)-커밋 해시 7자리
head=$(git rev-parse HEAD)
tag=$(TZ=Asia/Seoul git log -1 --date=format-local:%Y%m%d-%H%M%S --format=%cd)-${head:0:7}
echo "태그 : $tag"

releases=$(gh api --paginate "repos/$GH_REPO/releases?per_page=100" --jq '.[] | [.id, .draft, .tag_name] | @tsv')
published=$(awk -F '\t' '$2 == "false" && $3 ~ /^[0-9]+-[0-9]+-[0-9a-f]+$/ { print $3 }' <<<"$releases" | sort -r)

prev=
for old in $published; do
	[ "$old" != "$tag" ] || skip "이미 릴리스된 커밋입니다 : $tag"
	git rev-parse -q --verify "refs/tags/$old^{commit}" >/dev/null || continue
	if git merge-base --is-ancestor HEAD "refs/tags/$old"; then
		skip "이 커밋을 포함한 릴리스가 이미 있습니다 : $old"
	fi
	if [ -z "$prev" ] && git merge-base --is-ancestor "refs/tags/$old" HEAD; then
		prev=$old
	fi
done

# GITHUB_TOKEN은 워크플로 파일이 기본 브랜치와 다른 커밋에 릴리스를 만들 수 없음
[ "$(gh api "repos/$GH_REPO" --jq .default_branch)" = main ] ||
	fail "GitHub 기본 브랜치를 main으로 바꾼 뒤 실패한 작업을 다시 실행하세요."
if ! git diff --quiet HEAD refs/remotes/origin/main -- .github/workflows; then
	skip "main에 워크플로를 바꾼 새 커밋이 있어 다음 실행에서 릴리스합니다."
fi

if existing=$(git rev-parse -q --verify "refs/tags/$tag^{commit}") && [ "$existing" != "$head" ]; then
	fail "태그 $tag 가 다른 커밋을 가리킵니다."
fi

# 중간에 끊긴 실행이 남긴 초안 정리
awk -F '\t' -v tag="$tag" '$2 == "true" && $3 == tag { print $1 }' <<<"$releases" |
	while read -r id; do
		gh api -X DELETE "repos/$GH_REPO/releases/$id"
	done

# 커밋 제목은 코드 블록에 넣어 서식, 링크, 멘션으로 해석되지 않게 함
limit=100
range=HEAD
[ -z "$prev" ] || range="refs/tags/$prev..HEAD"
total=$(git rev-list --count --no-merges "$range")
jdk=$(unzip -p "$app" META-INF/MANIFEST.MF | tr -d '\r' | sed -n 's/^Build-Jdk-Spec: //p')
name=${app##*/}
url=https://github.com/$GH_REPO
notes=$(mktemp)
trap 'rm -f "$notes"' EXIT
{
	echo "## 변경 사항"
	echo
	if [ -n "$prev" ]; then
		echo "[$prev 이후 변경 내용]($url/compare/$prev...$tag)"
	else
		echo "첫 릴리스입니다."
	fi
	echo
	echo '~~~text'
	git log --no-merges -n "$limit" --format='- %s (%h)' "$range"
	[ "$total" -le "$limit" ] || echo "- 외 $((total - limit))건"
	echo '~~~'
	cat <<NOTES

## 실행 방법

JDK ${jdk:-25} 이상과 MariaDB가 필요합니다.

1. \`$name\`, \`lms-setup.zip\` 파일을 같은 폴더에 받아 압축을 풀고, \`.env.example\`을 \`.env\`로 복사해 값을 채웁니다.
2. 빈 DB에 \`db/01-schema.sql\`, \`db/02-seed.sql\`을 순서대로 실행하고, \`db/03-admin.sh\`의 INSERT 문을 참고해 관리자 계정을 추가합니다.
3. \`java -jar $name\` 명령으로 실행하고 <http://localhost:8080/lms>로 접속합니다.

이전 버전에서 올릴 때는 DB를 백업하고 \`db/migration\`의 SQL 중 아직 적용하지 않은 파일을 이름순으로 실행한 뒤 새 버전을 실행합니다. HTTPS로 운영하면 \`.env\`에 \`APP_COOKIE_SECURE=true\`를 지정합니다.

받은 파일은 \`sha256sum -c SHA256SUMS\`로 확인할 수 있습니다. 자세한 설명은 [README]($url/blob/$tag/README.md)를 참고하세요.
NOTES
} >"$notes"

# gh는 초안에 파일을 모두 올린 뒤 공개하고, 실패하면 초안을 지움
gh release create "$tag" "$app" "$dist/lms-setup.zip" "$dist/SHA256SUMS" \
	--target "$head" --title "LMS-X $tag" --notes-file "$notes" --latest

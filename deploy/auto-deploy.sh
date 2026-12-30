#!/bin/bash
# GitHub의 최신 릴리스를 확인해 앱 컨테이너를 교체 (서버에서 실행)
# 사용법 : ./auto-deploy.sh init                 지금 버전에 적용된 DB 변경 SQL을 기록 (처음 한 번)
#          ./auto-deploy.sh check                새 버전이 있는지 확인만 함
#          ./auto-deploy.sh run                  자동 배포 (cron에서 실행)
#          ./auto-deploy.sh deploy <태그>        지정한 버전으로 교체
#          ./auto-deploy.sh previous             직전 버전으로 되돌림
#          ./auto-deploy.sh migrated <파일 이름> 직접 실행한 DB 변경 SQL을 기록
#          ./auto-deploy.sh on | off | status    자동 배포 켜기, 끄기, 상태 표시
set -euo pipefail
umask 077
export LC_ALL=C.UTF-8
cd "$(dirname "$(readlink -f "$0")")"

REPO=rigizer/LMS-X
BRANCH=main
COMPOSE_FILE=compose.yml
SERVICE=app
KEEP=3
HEALTH_TIMEOUT=360
MIN_FREE_MB=1000
CHECK_URL=
[ ! -f auto-deploy.conf ] || . ./auto-deploy.conf
API=https://api.github.com/repos/$REPO
FILES=https://github.com/$REPO/releases/download

STATE=auto-deploy
LOG=$STATE/deploy.log
OFF=auto-deploy.off
AUTO=0
mkdir -p "$STATE" releases
touch "$STATE/failed" "$STATE/downloaded"

log() {
	if [ -f "$LOG" ] && [ "$(stat -c %s "$LOG")" -gt 1000000 ]; then mv "$LOG" "$LOG.1"; fi
	printf '%s %s\n' "$(date '+%F %T')" "$*" | tee -a "$LOG"
}
# 자동 실행에서 같은 안내가 반복되면 한 번만 기록
note() {
	[ "$*" != "$(cat "$STATE/last-note" 2>/dev/null || true)" ] || return 0
	log "$*"
	[ $AUTO = 0 ] || printf '%s' "$*" >"$STATE/last-note"
}
stop() {
	note "중단: $*"
	exit 1
}

valid_tag() { [[ "$1" =~ ^[0-9]{8}-[0-9]{6}-[0-9a-f]{7}$ ]]; }
compose() { docker compose -f "$COMPOSE_FILE" "$@"; }
container() { compose ps -aq "$SERVICE" 2>/dev/null | head -n 1; }
inspect() { docker inspect -f "$1" "$(container)" 2>/dev/null || true; }
health() { inspect '{{if .State.Running}}{{.State.Health.Status}}{{else}}stopped{{end}}'; }
configured() { sed -n 's/^LMS_RELEASE=//p' .env | tail -n 1 | tr -d '\r'; }
# 실행 중인 컨테이너가 실제로 쓰는 릴리스
running() { inspect '{{range .Mounts}}{{println .Source}}{{end}}' | sed -n 's#.*/releases/\([^/]*\)/lms\.jar$#\1#p'; }
is_failed() { grep -qxF "$1" "$STATE/failed"; }
mark_failed() { is_failed "$1" || echo "$1" >>"$STATE/failed"; }
get() { curl -fsSL --proto '=https' --proto-redir '=https' --retry 2 --connect-timeout 15 --max-time "${3:-60}" -o "$2" "$1"; }
json() { python3 -I -c 'import json,sys
v=json.load(open(sys.argv[1]))
for k in sys.argv[2:]: v=v[k]
print(v)' "$@"; }

lock() {
	exec 9>.lock
	flock -n 9 && return 0
	[ $AUTO = 0 ] || exit 0
	echo "다른 배포 작업이 실행 중입니다." >&2
	exit 1
}

# 릴리스 파일의 DB 변경 SQL을 "체크섬  파일 이름"으로 출력
migrations() { python3 -I -c 'import hashlib,sys,zipfile
z=zipfile.ZipFile(sys.argv[1]); names=z.namelist()
if "db/01-schema.sql" not in names: sys.exit("lms-setup.zip의 구성이 예상과 다릅니다.")
for n in sorted(names):
    if n.startswith("db/migration/") and not n.endswith("/"): print(hashlib.sha256(z.read(n)).hexdigest()+"  "+n.rsplit("/",1)[1])' "$1"; }
pending() {
	migrations "releases/$1/lms-setup.zip" >"$STATE/migrations.new" || return 1
	grep -vxFf "$STATE/migrations" "$STATE/migrations.new" || true
}

# 태그가 가리키는 커밋이 브랜치에 있는지 확인
verify_commit() {
	local tag=$1 sha state
	get "$API/commits/$tag" "$STATE/api.json" || stop "GitHub에서 $tag 커밋을 확인하지 못했습니다."
	sha=$(json "$STATE/api.json" sha)
	[[ "$sha" =~ ^[0-9a-f]{40}$ ]] && [ "${sha:0:7}" = "${tag##*-}" ] || stop "$tag 태그가 이름과 다른 커밋을 가리킵니다."
	get "$API/compare/$sha...$BRANCH" "$STATE/api.json" || stop "GitHub에서 $BRANCH 이력을 확인하지 못했습니다."
	state=$(json "$STATE/api.json" status)
	[ "$state" = ahead ] || [ "$state" = identical ] || stop "$tag 커밋이 $BRANCH 브랜치에 없습니다."
}
# 첫 번째 태그보다 두 번째 태그가 뒤의 커밋인지 확인
is_newer() {
	get "$API/compare/$1...$2" "$STATE/api.json" || stop "GitHub에서 $1 과 $2 를 비교하지 못했습니다."
	[ "$(json "$STATE/api.json" status)" = ahead ]
}

check_files() { (cd "$1" && [ "$(awk '{print $2}' SHA256SUMS | sort | tr -d '*' | tr '\n' ' ')" = "lms-setup.zip lms.jar " ] && sha256sum --quiet --strict -c SHA256SUMS) >/dev/null 2>&1; }
download() {
	local tag=$1 dir=releases/$1 part=releases/.part file
	if [ -f "$dir/lms.jar" ] && [ -f "$dir/lms-setup.zip" ]; then
		check_files "$dir" || stop "$dir 의 파일이 체크섬과 다릅니다."
		return 0
	fi
	[ "$(df -Pm . | awk 'NR == 2 { print $4 }')" -ge "$MIN_FREE_MB" ] || stop "디스크 여유가 ${MIN_FREE_MB}MB보다 적습니다."
	rm -rf "$part"
	mkdir "$part"
	for file in SHA256SUMS lms-setup.zip lms.jar; do
		get "$FILES/$tag/$file" "$part/$file" 900 || stop "$tag 의 $file 파일을 받지 못했습니다."
	done
	if ! check_files "$part"; then
		rm -rf "$part"
		mark_failed "$tag"
		stop "$tag 파일이 체크섬과 다릅니다. 이 버전은 자동으로 다시 시도하지 않습니다."
	fi
	# 직접 받아 둔 폴더는 실행 중인 lms.jar를 덮어쓰지 않도록 없는 파일만 채움
	if [ -d "$dir" ]; then
		for file in "$part"/*; do
			[ -f "$dir/${file##*/}" ] || cp "$file" "$dir/"
		done
		rm -rf "$part"
		check_files "$dir" || stop "$dir 의 파일이 체크섬과 다릅니다."
	else
		mv "$part" "$dir"
		echo "$tag" >>"$STATE/downloaded"
	fi
	chmod 755 "$dir"
	chmod 644 "$dir"/*
}

start() { LMS_RELEASE=$1 compose up -d --no-deps "$SERVICE" >"$STATE/compose.log" 2>&1; }
wait_healthy() {
	local end=$((SECONDS + HEALTH_TIMEOUT)) restarts
	while [ $SECONDS -lt $end ]; do
		restarts=$(inspect '{{.RestartCount}}')
		[ "${restarts:-0}" -le 1 ] || return 1
		if [ "$(health)" = healthy ] && [ "$(running)" = "$1" ]; then
			[ -z "$CHECK_URL" ] || curl -fsS -o /dev/null --retry 5 --retry-all-errors --max-time 15 "$CHECK_URL" 2>/dev/null
			return
		fi
		sleep 3
	done
	return 1
}
restore() {
	local bad=$1 good=$2
	mark_failed "$bad"
	log "$good 버전으로 복구합니다."
	if start "$good" && wait_healthy "$good"; then
		rm -f "$STATE/switching"
		log "복구 완료: $good. 실패한 $bad 버전은 자동으로 다시 시도하지 않습니다."
	else
		log "복구 실패: $good 버전도 정상이 아닙니다. 직접 확인하세요."
	fi
}
switch() {
	local tag=$1 from
	from=$(configured)
	log "교체 시작: $from -> $tag"
	echo "$tag" >"$STATE/switching"
	if ! start "$tag" || ! wait_healthy "$tag"; then
		docker logs --tail 200 "$(container)" >"$STATE/failed-app.log" 2>&1 || true
		log "$tag 버전이 정상적으로 시작되지 않았습니다. 앱 로그: $STATE/failed-app.log"
		restore "$tag" "$from"
		exit 1
	fi
	# 정상으로 확인한 뒤에만 설정을 바꿔, 도중에 끊기면 이전 버전으로 복구할 수 있게 함
	cp -p .env "$STATE/env.tmp"
	sed "s/^LMS_RELEASE=.*/LMS_RELEASE=$tag/" .env >"$STATE/env.tmp"
	mv "$STATE/env.tmp" .env
	echo "$from" >"$STATE/previous"
	rm -f "$STATE/switching" "$STATE/last-note"
	log "교체 완료: $tag"
	cleanup
}
# 자동으로 받은 폴더 가운데 오래된 것만 삭제
cleanup() {
	local tag now prev
	now=$(configured)
	prev=$(cat "$STATE/previous" 2>/dev/null || true)
	sort -r "$STATE/downloaded" | tail -n +$((KEEP + 1)) | while read -r tag; do
		valid_tag "$tag" && [ "$tag" != "$now" ] && [ "$tag" != "$prev" ] || continue
		rm -rf "releases/$tag"
		sed -i "/^$tag\$/d" "$STATE/downloaded"
		log "오래된 릴리스 삭제: $tag"
	done
}

# 교체해도 되는 상태인지 확인
ready() {
	local now
	[ -f .env ] || stop ".env가 없습니다."
	now=$(configured)
	valid_tag "$now" || stop ".env의 LMS_RELEASE 값을 확인하세요."
	[ -f "$STATE/migrations" ] || stop "먼저 ./auto-deploy.sh init 을 실행하세요."
	if [ -f "$STATE/switching" ]; then
		[ "$1" = change ] || stop "교체 도중 끊긴 기록이 있습니다. 다음 실행에서 $now 버전으로 복구합니다."
		log "이전 교체가 도중에 끊겼습니다."
		restore "$(cat "$STATE/switching")" "$now"
		exit 1
	fi
	[ "$(running)" = "$now" ] || stop "실행 중인 버전이 .env의 $now 와 다릅니다."
	[ "$(health)" = healthy ] || stop "지금 앱이 정상 상태가 아니라 교체하지 않습니다."
}
prepare() {
	local left
	verify_commit "$1"
	download "$1"
	left=$(pending "$1") || stop "$1 의 DB 변경 SQL을 확인하지 못했습니다."
	[ -z "$left" ] || stop "$1 은 DB 변경이 필요합니다. 백업한 뒤 releases/$1/lms-setup.zip의 SQL을 실행하고 migrated로 기록하세요: $(awk '{print $2}' <<<"$left" | tr '\n' ' ')"
}
# 최신 릴리스가 교체 대상이면 NEW에 저장
find_new() {
	local now tag
	NEW=
	now=$(configured)
	get "$API/releases/latest" "$STATE/api.json" || stop "GitHub에서 최신 릴리스를 확인하지 못했습니다."
	tag=$(json "$STATE/api.json" tag_name)
	valid_tag "$tag" || stop "최신 릴리스의 태그 형식이 다릅니다."
	date '+%F %T' >"$STATE/last-check"
	if [ "$tag" = "$now" ]; then
		[ $AUTO = 1 ] || echo "이미 최신 버전입니다: $now"
	elif is_failed "$tag"; then
		[ $AUTO = 1 ] || echo "최신 버전 $tag 는 실패했거나 되돌린 버전이라 건너뜁니다."
	elif ! is_newer "$now" "$tag"; then
		note "최신 릴리스 $tag 가 지금 버전 $now 보다 뒤의 커밋이 아니라 건너뜁니다."
	else
		NEW=$tag
	fi
}

case "${1:-}" in
	run)
		AUTO=1
		[ ! -f "$OFF" ] || exit 0
		lock
		ready change
		find_new
		[ -n "$NEW" ] || exit 0
		prepare "$NEW"
		switch "$NEW"
		;;
	check)
		lock
		ready read
		find_new
		[ -n "$NEW" ] || exit 0
		prepare "$NEW"
		echo "$(configured) -> $NEW 로 교체할 수 있습니다. 앱은 바꾸지 않았습니다."
		;;
	deploy)
		valid_tag "${2:-}" || { echo "태그를 지정하세요: ./auto-deploy.sh deploy <태그>" >&2; exit 1; }
		lock
		ready change
		[ "$2" != "$(configured)" ] || { echo "이미 $2 버전입니다."; exit 0; }
		prepare "$2"
		switch "$2"
		sed -i "/^$2\$/d" "$STATE/failed"
		;;
	previous)
		lock
		ready change
		now=$(configured)
		tag=$(cat "$STATE/previous" 2>/dev/null || true)
		valid_tag "$tag" && [ "$tag" != "$now" ] && [ -f "releases/$tag/lms.jar" ] || stop "되돌릴 이전 버전이 없습니다."
		switch "$tag"
		mark_failed "$now"
		log "$now 버전은 자동으로 다시 배포하지 않습니다."
		;;
	init)
		lock
		[ ! -f "$STATE/migrations" ] || { echo "이미 기록했습니다."; exit 0; }
		now=$(configured)
		valid_tag "$now" || stop ".env의 LMS_RELEASE 값을 확인하세요."
		verify_commit "$now"
		download "$now"
		migrations "releases/$now/lms-setup.zip" >"$STATE/migrations.new"
		mv "$STATE/migrations.new" "$STATE/migrations"
		log "$now 의 DB 변경 SQL을 적용된 것으로 기록했습니다: $(awk '{print $2}' "$STATE/migrations" | tr '\n' ' ')"
		;;
	migrated)
		lock
		line=$(awk -v f="${2:-}" '$2 == f' "$STATE/migrations.new" 2>/dev/null || true)
		[ -n "$line" ] || stop "확인한 릴리스에 없는 파일입니다: ${2:-}"
		grep -qxF "$line" "$STATE/migrations" || echo "$line" >>"$STATE/migrations"
		log "DB 변경 SQL 기록: $2"
		;;
	on)
		rm -f "$OFF"
		log "자동 배포를 켰습니다."
		;;
	off)
		touch "$OFF"
		log "자동 배포를 껐습니다."
		;;
	status)
		echo "자동 배포: $([ -f "$OFF" ] && echo 꺼짐 || echo 켜짐)"
		echo "설정된 버전: $(configured)"
		echo "실행 중인 버전: $(running) ($(health))"
		echo "직전 버전: $(cat "$STATE/previous" 2>/dev/null || echo 없음)"
		echo "건너뛰는 버전: $(tr '\n' ' ' <"$STATE/failed")"
		echo "마지막 확인: $(cat "$STATE/last-check" 2>/dev/null || echo 없음)"
		[ ! -f "$LOG" ] || tail -n 10 "$LOG"
		;;
	*)
		sed -n '2,10p' "$0" | sed 's/^# //'
		exit 1
		;;
esac

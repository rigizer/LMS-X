-- 비밀번호 BCrypt 저장을 위한 account_pw 길이 변경 (varchar(50) -> varchar(100))
-- 기존 DB용. 새로 만드는 DB는 init/01-schema.sql에 이미 반영되어 있어 실행하지 않아도 됨
--
-- 실행 순서 : DB 백업 -> 이 파일 실행 -> 새 버전 앱 배포
-- (길이를 먼저 늘리지 않으면 가입, 비밀번호 변경, 기존 회원의 로그인이 실패함)
-- 기존 비밀번호 값은 그대로 두며, 각 회원이 로그인에 성공할 때 새 방식으로 바뀜
-- 이미 바뀐 회원은 이전 버전 앱으로 로그인할 수 없으므로 되돌릴 때 주의

ALTER TABLE `account` MODIFY `account_pw` varchar(100) NOT NULL;

-- 비밀글 비밀번호 BCrypt 저장을 위한 question_password 길이 변경 (varchar(50) -> varchar(100))
-- 기존 DB용. 새로 만드는 DB는 init/01-schema.sql에 이미 반영되어 있어 실행하지 않아도 됨
--
-- 실행 순서 : DB 백업 -> 이 파일 실행 -> 새 버전 앱 배포
-- (길이를 먼저 늘리지 않으면 비밀글 등록과 수정이 실패함)
-- 기존 비밀번호는 새 버전 앱이 시작될 때 자동으로 바뀌며, 비밀번호가 없는 글을 뜻하던 0은 빈 값으로 바뀜
-- 바뀐 뒤에는 이전 버전 앱에서 비밀글을 열 수 없으므로 되돌릴 때는 백업한 값을 사용

ALTER TABLE `question` MODIFY `question_password` varchar(100) DEFAULT NULL COMMENT '비밀글';

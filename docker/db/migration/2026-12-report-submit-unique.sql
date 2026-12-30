-- 같은 과제를 두 번 제출하지 못하도록 report_submit에 중복 방지 키 추가
-- 기존 DB용. 새로 만드는 DB는 init/01-schema.sql에 이미 반영되어 있어 실행하지 않아도 됨
--
-- 실행 순서 : DB 백업 -> 아래 조회로 중복 확인 -> 이 파일 실행
-- 중복이 있으면 오류 1062로 끝나고 키와 데이터는 바뀌지 않음. 중복을 정리한 뒤 다시 실행
-- 키가 이미 있으면 바꾸지 않으므로 여러 번 실행해도 됨
--
-- SELECT report_no, account_id, COUNT(*) FROM report_submit GROUP BY report_no, account_id HAVING COUNT(*) > 1;

ALTER TABLE `report_submit` ADD UNIQUE KEY IF NOT EXISTS `UK_report_submit_report_account` (`report_no`,`account_id`);

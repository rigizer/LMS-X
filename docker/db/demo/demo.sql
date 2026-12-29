-- 화면 확인용 데모 데이터. 모든 인물, 교재, 연락처는 가상이다.
-- load.sh가 @demo_pw에 비밀번호를 넣은 뒤 실행한다. 날짜는 적재한 날을 기준으로 계산한다.
SET NAMES utf8mb4;
SET @today = CURDATE();
START TRANSACTION;

-- 계정 (1: 학생, 2: 강사, 3: 운영자)
INSERT INTO account
SELECT CONCAT('student', LPAD(seq, 2, '0')), PASSWORD(@demo_pw), '활성화', 1, NOW() - INTERVAL 60 DAY, NOW() - INTERVAL 60 DAY FROM seq_1_to_12;
INSERT INTO account
SELECT CONCAT('teacher', LPAD(seq, 2, '0')), PASSWORD(@demo_pw), '활성화', 2, NOW() - INTERVAL 90 DAY, NOW() - INTERVAL 90 DAY FROM seq_1_to_3;
INSERT INTO account
SELECT CONCAT('manager', LPAD(seq, 2, '0')), PASSWORD(@demo_pw), '활성화', 3, NOW() - INTERVAL 120 DAY, NOW() - INTERVAL 120 DAY FROM seq_1_to_3;
-- 승인 대기 계정
INSERT INTO account VALUES
  ('student91', PASSWORD(@demo_pw), '대기', 1, NOW(), NOW()),
  ('student92', PASSWORD(@demo_pw), '대기', 1, NOW(), NOW()),
  ('teacher91', PASSWORD(@demo_pw), '대기', 2, NOW(), NOW()),
  ('manager91', PASSWORD(@demo_pw), '대기', 3, NOW(), NOW());
-- 휴면 계정
UPDATE account SET account_state = '휴면' WHERE account_id = 'student12';

INSERT INTO manager (manager_id, manager_email, manager_phone, manager_name, manager_gender, manager_birth, manager_position, manager_address_main, manager_address_sub, manager_accessdate, manager_updatedate) VALUES
  ('manager01', 'manager01@example.com', '010-0000-3001', '남기훈', '남', '1985-03-02', '팀장', '한빛시 새솔구 은행나무로 1', '301호', NOW() - INTERVAL 120 DAY, NOW()),
  ('manager02', 'manager02@example.com', '010-0000-3002', '문지혜', '여', '1990-07-11', '대리', '한빛시 새솔구 은행나무로 2', '302호', NOW() - INTERVAL 110 DAY, NOW()),
  ('manager03', 'manager03@example.com', '010-0000-3003', '양승현', '남', '1994-11-23', '사원', '한빛시 새솔구 은행나무로 3', '303호', NOW() - INTERVAL 100 DAY, NOW());
INSERT INTO manager_queue (manager_id, manager_email, manager_phone, manager_name, manager_gender, manager_birth, manager_address_main, manager_address_sub) VALUES
  ('manager91', 'manager91@example.com', '010-0000-3091', '배지원', '여', '1996-01-15', '한빛시 새솔구 은행나무로 91', '1호');

INSERT INTO teacher (teacher_id, teacher_email, teacher_phone, teacher_name, teacher_gender, teacher_birth, teacher_address_main, teacher_address_sub, teacher_accessdate, teacher_updatedate, manager_id_access, teacher_info) VALUES
  ('teacher01', 'teacher01@example.com', '010-0000-2001', '강은정', '여', '1982-05-20', '한빛시 늘봄구 느티나무로 11', '101호', NOW() - INTERVAL 90 DAY, NOW(), 'manager01', '기초부터 차근차근 함께합니다.'),
  ('teacher02', 'teacher02@example.com', '010-0000-2002', '윤성훈', '남', '1979-09-09', '한빛시 늘봄구 느티나무로 12', '102호', NOW() - INTERVAL 80 DAY, NOW(), 'manager01', '실습 중심의 데이터베이스 수업입니다.'),
  ('teacher03', 'teacher03@example.com', '010-0000-2003', '임소영', '여', '1988-12-01', '한빛시 늘봄구 느티나무로 13', '103호', NOW() - INTERVAL 70 DAY, NOW(), 'manager02', '화면을 직접 만들며 배웁니다.');
INSERT INTO teacher_queue (teacher_id, teacher_email, teacher_phone, teacher_name, teacher_gender, teacher_birth, teacher_address_main, teacher_address_sub) VALUES
  ('teacher91', 'teacher91@example.com', '010-0000-2091', '조준형', '남', '1987-04-17', '한빛시 늘봄구 느티나무로 91', '2호');

INSERT INTO student (student_id, student_email, student_name, student_phone, student_gender, student_birth, student_address_main, student_address_sub, student_accessdate, student_updatedate, manager_id_access)
SELECT CONCAT('student', LPAD(seq, 2, '0')), CONCAT('student', LPAD(seq, 2, '0'), '@example.com'),
  ELT(seq, '김태겸', '이하경', '박재윤', '최은서', '정태윤', '오세린', '서민준', '신예린', '권도현', '황서영', '안태준', '송하은'),
  CONCAT('010-0000-10', LPAD(seq, 2, '0')), IF(seq MOD 2 = 0, '여', '남'), '1998-01-01' + INTERVAL seq * 97 DAY,
  CONCAT('한빛시 온새구 단풍나무로 ', seq), CONCAT(seq, '01호'), NOW() - INTERVAL 60 DAY, NOW(), 'manager01'
FROM seq_1_to_12;
INSERT INTO student_queue (student_id, student_email, student_name, student_phone, student_gender, student_birth, student_address_main, student_address_sub) VALUES
  ('student91', 'student91@example.com', '홍정민', '010-0000-1091', '남', '2000-02-02', '한빛시 온새구 단풍나무로 91', '3호'),
  ('student92', 'student92@example.com', '전혜림', '010-0000-1092', '여', '2001-08-08', '한빛시 온새구 단풍나무로 92', '4호');

INSERT INTO career (account_id, career_content, career_startdate, career_enddate) VALUES
  ('teacher01', '늘솔교육원 프로그래밍 강사', '2015-03-01', '2019-12-31'),
  ('teacher02', '늘솔소프트 데이터베이스 관리자', '2010-01-01', '2018-06-30'),
  ('manager01', '늘솔교육원 교육 운영', '2014-01-01', '2020-12-31');
INSERT INTO license (account_id, license_number, license_name, license_agency, license_getdate) VALUES
  ('teacher01', 'NS-2014-0127', '프로그래밍 실무 1급', '늘솔자격협회', '2014-06-01'),
  ('manager01', 'NS-2013-0084', '교육운영 실무 2급', '늘솔자격협회', '2013-06-01'),
  ('student01', 'NS-2020-0315', '컴퓨터활용 실무 2급', '늘솔자격협회', '2020-06-01');

-- 강좌 기초 정보
INSERT INTO classroom (classroom_no, classroom_number, classroom_size, classroom_total) VALUES
  (1, 301, 60, 20), (2, 302, 80, 30), (3, 401, 45, 15);
INSERT INTO subject (subject_no, subject_name, subject_createdate, subject_updatedate, subject_totalday, subject_info) VALUES
  (1, 'Java 프로그래밍', NOW() - INTERVAL 100 DAY, NOW(), 40, '객체지향 기초와 컬렉션을 다룹니다.'),
  (2, '데이터베이스', NOW() - INTERVAL 100 DAY, NOW(), 30, 'SQL과 테이블 설계를 다룹니다.'),
  (3, '웹 프론트엔드', NOW() - INTERVAL 100 DAY, NOW(), 35, 'HTML, CSS, JavaScript를 다룹니다.');
INSERT INTO textbook (textbook_isbn, textbook_title, textbook_writer, textbook_publisher, textbook_publishdate, textbook_info, textbook_price) VALUES
  ('9790000000011', '차근차근 Java 연습', '강은정', '늘솔출판', '2024-01-10', '예제로 배우는 Java 입문서입니다.', 25000),
  ('9790000000028', '손에 잡히는 SQL 연습', '윤성훈', '늘솔출판', '2024-03-15', '조회부터 설계까지 다룹니다.', 27000),
  ('9790000000035', '한 걸음 웹 화면', '임소영', '새온북스', '2024-06-20', '작은 화면을 완성하며 배웁니다.', 23000);

-- 강좌 : 1, 2 진행중 / 3, 5 신청 가능 / 4 종강
INSERT INTO lecture (lecture_no, account_id, subject_no, teacher_name, lecture_name, textbook_isbn, lecture_startdate, lecture_enddate, lecture_total, classroom_no, lecture_createdate, lecture_updatedate) VALUES
  (1, 'teacher01', 1, '강은정', 'Java 기초반', '9790000000011', @today - INTERVAL 30 DAY, @today + INTERVAL 60 DAY, 20, 1, NOW() - INTERVAL 50 DAY, NOW()),
  (2, 'teacher02', 2, '윤성훈', 'SQL 실습반', '9790000000028', @today - INTERVAL 20 DAY, @today + INTERVAL 50 DAY, 30, 2, NOW() - INTERVAL 45 DAY, NOW()),
  (3, 'teacher03', 3, '임소영', '웹 화면 만들기', '9790000000035', @today + INTERVAL 20 DAY, @today + INTERVAL 80 DAY, 15, 3, NOW() - INTERVAL 10 DAY, NOW()),
  (4, 'teacher01', 1, '강은정', 'Java 입문반', '9790000000011', @today - INTERVAL 120 DAY, @today - INTERVAL 60 DAY, 20, 1, NOW() - INTERVAL 140 DAY, NOW()),
  (5, 'teacher01', 1, '강은정', 'Java 심화반', '9790000000011', @today + INTERVAL 30 DAY, @today + INTERVAL 90 DAY, 20, 2, NOW() - INTERVAL 5 DAY, NOW());

INSERT INTO class_registration (lecture_no, account_id, class_registration_state, class_registration_createdate, class_registration_updatedate)
SELECT 1, CONCAT('student', LPAD(seq, 2, '0')), '수강중', NOW() - INTERVAL 40 DAY, NOW() - INTERVAL 35 DAY FROM seq_1_to_8;
INSERT INTO class_registration (lecture_no, account_id, class_registration_state, class_registration_createdate, class_registration_updatedate)
SELECT 2, CONCAT('student', LPAD(seq, 2, '0')), '수강중', NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 25 DAY FROM seq_1_to_11 WHERE seq IN (1, 3, 5, 7, 9, 10, 11);
INSERT INTO class_registration (lecture_no, account_id, class_registration_state, class_registration_createdate, class_registration_updatedate) VALUES
  (3, 'student01', '대기', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY),
  (3, 'student02', '대기', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY);
INSERT INTO class_registration (lecture_no, account_id, class_registration_state, class_registration_point, class_registration_review, class_registration_createdate, class_registration_updatedate) VALUES
  (4, 'student01', '수료', '5', '설명이 자세해서 따라가기 좋았습니다.', NOW() - INTERVAL 130 DAY, NOW() - INTERVAL 60 DAY),
  (4, 'student02', '수료', '4', '실습 시간이 조금 더 있으면 좋겠습니다.', NOW() - INTERVAL 130 DAY, NOW() - INTERVAL 60 DAY),
  (4, 'student03', '과락', '3', NULL, NOW() - INTERVAL 130 DAY, NOW() - INTERVAL 60 DAY);

-- 출석 : 최근 20일 중 평일
INSERT INTO attendance (lecture_no, account_id, attendance_day, attendance_createdate, attendance_updatedate, attendance_state, attendance_remark)
SELECT cr.lecture_no, cr.account_id, @today - INTERVAL d.seq DAY, NOW(), NOW(),
  CASE (d.seq * 7 + RIGHT(cr.account_id, 2)) MOD 13 WHEN 0 THEN '지각' WHEN 1 THEN '결석' WHEN 2 THEN '조퇴' WHEN 3 THEN '외출' ELSE '출석' END, ''
FROM class_registration cr JOIN seq_1_to_19 d
WHERE cr.class_registration_state = '수강중' AND WEEKDAY(@today - INTERVAL d.seq DAY) < 5;

-- 강좌 게시물
INSERT INTO lecture_notice (lecture_no, lecture_notice_title, lecture_notice_content, lecture_notice_createdate, lecture_notice_updatedate, lecture_notice_count)
SELECT l.lecture_no, CONCAT(seq, '주차 수업 안내'), CONCAT('<p>', seq, '주차 수업 범위와 준비물을 확인해 주세요.</p>'), NOW() - INTERVAL (15 - seq) DAY, NOW() - INTERVAL (15 - seq) DAY, seq
FROM lecture l JOIN seq_1_to_12 WHERE l.lecture_no IN (1, 2);
INSERT INTO lecture_archive (lecture_no, account_id, lecture_archive_writer, lecture_archive_title, lecture_archive_content, lecture_archive_createdate, lecture_archive_updatedate, lecture_archive_count) VALUES
  (1, 'teacher01', '강은정', '1주차 실습 자료', '<p>변수와 자료형 실습 자료입니다.</p>', NOW() - INTERVAL 14 DAY, NOW() - INTERVAL 14 DAY, 12),
  (1, 'teacher01', '강은정', '2주차 실습 자료', '<p>조건문과 반복문 실습 자료입니다.</p>', NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, 8),
  (2, 'teacher02', '윤성훈', '예제 테이블 안내', '<p>실습에 사용할 테이블 설명입니다.</p>', NOW() - INTERVAL 10 DAY, NOW() - INTERVAL 10 DAY, 5);

INSERT INTO question (question_no, lecture_no, account_id, question_writer, question_title, question_content, question_createdate, question_updatedate, question_count, question_password) VALUES
  (1, 1, 'student01', '김태겸', '배열 길이는 어떻게 구하나요?', '<p>length와 size의 차이가 궁금합니다.</p>', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY, 9, ''),
  (2, 1, 'student02', '이하경', '비밀글 문의입니다', '<p>과제 제출 관련 문의입니다.</p>', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, 2, 'demo'),
  (3, 2, 'student03', '박재윤', 'JOIN 순서 질문', '<p>테이블 순서가 결과에 영향을 주나요?</p>', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY, 4, '');
INSERT INTO question_comment (question_no, account_id, question_comment_writer, question_comment_content, question_comment_createdate, question_comment_updatedate) VALUES
  (1, 'teacher01', '강은정', '배열은 length, 컬렉션은 size()를 사용합니다.', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY),
  (1, 'student01', '김태겸', '감사합니다!', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY);

-- 과제
INSERT INTO report (report_no, lecture_no, report_title, report_content, report_createdate, report_updatedate, report_startdate, report_enddate) VALUES
  (1, 1, '구구단 출력하기', '<p>반복문으로 구구단을 출력해 보세요.</p>', NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 15 DAY, NOW() - INTERVAL 5 DAY),
  (2, 1, '간단한 계산기 만들기', '<p>메소드를 나누어 작성해 보세요.</p>', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY, NOW() + INTERVAL 10 DAY),
  (3, 2, '도서 테이블 설계', '<p>도서 대여 테이블을 설계해 보세요.</p>', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, NOW() + INTERVAL 8 DAY);
INSERT INTO report_submit (report_no, account_id, report_submit_writer, report_submit_createdate, report_submit_updatedate, report_submit_title, report_submit_content, report_submit_point, report_submit_feedback)
SELECT 1, student_id, student_name, NOW() - INTERVAL 7 DAY, NOW() - INTERVAL 7 DAY, '구구단 과제 제출합니다', '<p>이중 반복문으로 작성했습니다.</p>',
  70 + RIGHT(student_id, 1) * 4, '출력 형식까지 잘 맞췄습니다.'
FROM student WHERE student_id BETWEEN 'student01' AND 'student06';
INSERT INTO report_submit (report_no, account_id, report_submit_writer, report_submit_createdate, report_submit_updatedate, report_submit_title, report_submit_content) VALUES
  (2, 'student02', '이하경', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, '계산기 과제 제출합니다', '<p>사칙연산을 메소드로 나누었습니다.</p>'),
  (3, 'student03', '박재윤', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY, '테이블 설계 제출합니다', '<p>도서와 대여 테이블로 나누었습니다.</p>');

-- 평가
INSERT INTO test (lecture_no, test_startdate, test_enddate, test_content, test_createdate, test_updatedate) VALUES
  (1, NOW() - INTERVAL 2 DAY, NOW() + INTERVAL 14 DAY, 'Java 기초 중간 평가', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY);
INSERT INTO multiplechoice (multiplechoice_no, lecture_no, multiplechoice_id, multiplechoice_question, multiplechoice_answer, multiplechoice_createdate, multiplechoice_updatedate, multiplechoice_score)
SELECT seq, 1, seq,
  ELT(seq, '정수를 저장하는 자료형은?', '반복문이 아닌 것은?', '문자열을 비교하는 메소드는?', '배열의 길이를 나타내는 것은?'),
  ELT(seq, '1', '3', '2', '4'), NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY, 25
FROM seq_1_to_4;
INSERT INTO multiplechoice_example (multiplechoice_no, multiplechoice_example_id, multiplechoice_example_content, multiplechoice_example_createdate, multiplechoice_example_updatedate)
SELECT q.seq, CAST(e.seq AS CHAR),
  CASE q.seq
    WHEN 1 THEN ELT(e.seq, 'int', 'String', 'boolean', 'double', 'char')
    WHEN 2 THEN ELT(e.seq, 'for', 'while', 'if', 'do-while', 'for-each')
    WHEN 3 THEN ELT(e.seq, 'compare', 'equals', 'same', 'match', 'check')
    ELSE ELT(e.seq, 'size', 'count', 'total', 'length', 'width')
  END, NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY
FROM seq_1_to_4 q JOIN seq_1_to_5 e ORDER BY q.seq, e.seq;
-- student01은 화면에서 직접 응시할 수 있도록 답안을 넣지 않는다
INSERT INTO answersheet (multiplechoice_no, account_id, lecture_no, answer_select, answer_score)
SELECT m.multiplechoice_no, s.student_id, 1, IF((RIGHT(s.student_id, 1) + m.multiplechoice_no) MOD 4 = 0, '5', m.multiplechoice_answer), IF((RIGHT(s.student_id, 1) + m.multiplechoice_no) MOD 4 = 0, 0, 25)
FROM multiplechoice m JOIN student s WHERE s.student_id BETWEEN 'student02' AND 'student08';

-- 공지사항, FAQ
INSERT INTO lms_notice (account_id, lms_notice_writer, lms_notice_title, lms_notice_content, lms_notice_createdate, lms_notice_updatedate, lms_notice_count)
SELECT 'manager01', '남기훈', ELT(1 + seq MOD 4, '강의실 이용 안내', '수강 신청 기간 안내', '정기 점검 안내', '휴강 및 보강 안내'),
  '<p>자세한 내용은 운영팀에 문의해 주세요.</p>', NOW() - INTERVAL (13 - seq) DAY, NOW() - INTERVAL (13 - seq) DAY, seq * 3
FROM seq_1_to_12;
INSERT INTO faq (account_id, faq_writer, faq_title, faq_content, faq_createdate, faq_updatedate, faq_count, faq_category) VALUES
  ('manager01', '남기훈', '비밀번호를 잊어버렸어요', '<p>로그인 화면의 비밀번호 찾기를 이용해 주세요.</p>', NOW() - INTERVAL 20 DAY, NOW(), 31, '계정'),
  ('manager01', '남기훈', '수강 신청은 어떻게 하나요?', '<p>강좌 목록에서 신청할 수 있습니다.</p>', NOW() - INTERVAL 19 DAY, NOW(), 25, '강좌'),
  ('manager02', '문지혜', '지각 기준이 궁금합니다', '<p>수업 시작 이후 입실하면 지각으로 처리됩니다.</p>', NOW() - INTERVAL 18 DAY, NOW(), 17, '출결'),
  ('manager02', '문지혜', '과제 파일 크기 제한이 있나요?', '<p>파일 하나당 10MB까지 올릴 수 있습니다.</p>', NOW() - INTERVAL 17 DAY, NOW(), 14, '과제/평가');

-- 쪽지, 채팅
INSERT INTO note (note_title, note_content, note_dispatcher_id, note_dispatcher_name, note_receiver_id, note_receiver_name, note_send_date, note_is_read, note_delete) VALUES
  ('상담 요청드립니다', '이번 주에 상담 가능하신가요?', 'student01', '김태겸', 'teacher01', '강은정', NOW() - INTERVAL 3 DAY, 'N', 'none'),
  ('상담 시간 안내', '목요일 오후 5시에 뵙겠습니다.', 'teacher01', '강은정', 'student01', '김태겸', NOW() - INTERVAL 2 DAY, 'N', 'none'),
  ('강의실 변경 안내', '다음 주부터 302호를 사용합니다.', 'manager01', '남기훈', 'teacher01', '강은정', NOW() - INTERVAL 1 DAY, 'N', 'none'),
  ('강의실 확인했습니다', '변경 내용 확인했습니다.', 'teacher01', '강은정', 'manager01', '남기훈', NOW() - INTERVAL 1 DAY, 'N', 'none');
INSERT INTO chatroom_list VALUES
  ('demo-chatroom-01', 'student01', '김태겸', 'teacher01', '강은정'),
  ('demo-chatroom-02', 'teacher01', '강은정', 'manager01', '남기훈');
-- 화면 코드 기준으로 chat_receive_*가 보낸 사람이다
INSERT INTO chat_list (chatroom_uuid, chat_send_id, chat_send_name, chat_receive_id, chat_receive_name, chat_text, chat_senddate) VALUES
  ('demo-chatroom-01', 'teacher01', '강은정', 'student01', '김태겸', '안녕하세요. 과제 질문이 있습니다.', NOW() - INTERVAL 70 MINUTE),
  ('demo-chatroom-01', 'student01', '김태겸', 'teacher01', '강은정', '네, 어떤 부분인가요?', NOW() - INTERVAL 65 MINUTE),
  ('demo-chatroom-02', 'manager01', '남기훈', 'teacher01', '강은정', '강의실 열쇠는 어디서 받나요?', NOW() - INTERVAL 1 DAY);

-- 최근 접속 기록 (휴면 처리 배치가 데모 계정을 휴면으로 바꾸지 않도록 전원 포함)
INSERT INTO login_log (account_id, login_log_date, login_log_browser, login_log_ip, login_log_os)
SELECT a.account_id, NOW() - INTERVAL d.seq DAY, ELT(1 + d.seq MOD 3, 'Chrome', 'Edge', 'Safari'), '192.0.2.1', ELT(1 + d.seq MOD 2, 'Windows 10', 'Macintosh')
FROM account a JOIN seq_1_to_10 d
WHERE a.account_state = '활성화' AND a.account_level < 4 AND (d.seq = 1 OR (d.seq * 5 + CRC32(a.account_id)) MOD 3 = 0);

COMMIT;

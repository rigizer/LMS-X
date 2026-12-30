-- 운영 DB 구조 기준 (데이터 없음)

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- account
CREATE TABLE `account` (
  `account_id` varchar(50) NOT NULL,
  `account_pw` varchar(100) NOT NULL,
  `account_state` enum('대기','활성화','휴면','탈퇴') NOT NULL COMMENT '계정 활성화 여부',
  `account_level` int(11) NOT NULL COMMENT '계정 권한',
  `account_createdate` datetime NOT NULL,
  `account_updatedate` datetime NOT NULL,
  PRIMARY KEY (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- address
CREATE TABLE `address` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `zip_code` char(5) NOT NULL DEFAULT '' COMMENT '우편번호',
  `province` varchar(30) NOT NULL DEFAULT '' COMMENT '시도',
  `city` varchar(30) NOT NULL DEFAULT '' COMMENT '시군구',
  `town` varchar(30) NOT NULL DEFAULT '' COMMENT '읍면',
  `street` varchar(50) NOT NULL DEFAULT '' COMMENT '도로명',
  `building1` varchar(5) NOT NULL DEFAULT '' COMMENT '건물번호본번',
  `building2` varchar(5) NOT NULL DEFAULT '' COMMENT '건물번호부번',
  PRIMARY KEY (`id`),
  KEY `street_index` (`street`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;

-- admin
CREATE TABLE `admin` (
  `admin_id` varchar(50) NOT NULL,
  `admin_email` varchar(200) NOT NULL,
  `admin_phone` varchar(200) NOT NULL,
  `admin_name` varchar(200) NOT NULL,
  PRIMARY KEY (`admin_id`),
  UNIQUE KEY `admin_email` (`admin_email`),
  CONSTRAINT `FK_admin_account` FOREIGN KEY (`admin_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- answersheet
CREATE TABLE `answersheet` (
  `multiplechoice_no` int(11) NOT NULL,
  `account_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '학생아이디',
  `lecture_no` int(11) DEFAULT NULL,
  `answer_select` enum('1','2','3','4','5') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '선택한 번호',
  `answer_score` int(11) NOT NULL COMMENT '점수',
  PRIMARY KEY (`multiplechoice_no`,`account_id`),
  KEY `FK_answersheet_account` (`account_id`),
  KEY `FK_answersheet_lecture` (`lecture_no`),
  CONSTRAINT `FK_answersheet_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_answersheet_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`),
  CONSTRAINT `FK_answersheet_multiplechoice` FOREIGN KEY (`multiplechoice_no`) REFERENCES `multiplechoice` (`multiplechoice_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;

-- attendance
CREATE TABLE `attendance` (
  `lecture_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `attendance_day` date NOT NULL,
  `attendance_createdate` datetime NOT NULL,
  `attendance_updatedate` datetime NOT NULL,
  `attendance_state` enum('출석','결석','외출','조퇴','지각') NOT NULL,
  `attendance_remark` text DEFAULT NULL,
  PRIMARY KEY (`lecture_no`,`account_id`,`attendance_day`) USING BTREE,
  KEY `FK_attendance_account` (`account_id`),
  CONSTRAINT `FK_attendance_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_attendance_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;

-- career
CREATE TABLE `career` (
  `career_no` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` varchar(50) NOT NULL,
  `career_content` varchar(200) NOT NULL,
  `career_startdate` date NOT NULL,
  `career_enddate` date NOT NULL,
  PRIMARY KEY (`career_no`),
  KEY `FK_career_account` (`account_id`),
  CONSTRAINT `FK_career_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- chat_list
CREATE TABLE `chat_list` (
  `chat_no` int(11) NOT NULL AUTO_INCREMENT,
  `chatroom_uuid` varchar(200) NOT NULL,
  `chat_send_id` varchar(50) NOT NULL,
  `chat_send_name` varchar(50) NOT NULL,
  `chat_receive_id` varchar(50) NOT NULL,
  `chat_receive_name` varchar(50) NOT NULL,
  `chat_text` text NOT NULL,
  `chat_senddate` datetime NOT NULL,
  PRIMARY KEY (`chat_no`),
  KEY `FK_chat_list_chatroom_list` (`chatroom_uuid`),
  CONSTRAINT `FK_chat_list_chatroom_list` FOREIGN KEY (`chatroom_uuid`) REFERENCES `chatroom_list` (`chatroom_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- chatroom_list
CREATE TABLE `chatroom_list` (
  `chatroom_uuid` varchar(200) NOT NULL,
  `chatroom_person1_id` varchar(50) NOT NULL,
  `chatroom_person1_name` varchar(50) NOT NULL,
  `chatroom_person2_id` varchar(50) NOT NULL,
  `chatroom_person2_name` varchar(50) NOT NULL,
  PRIMARY KEY (`chatroom_uuid`),
  UNIQUE KEY `chatroom_uuid` (`chatroom_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- class_registration
CREATE TABLE `class_registration` (
  `class_registration_no` int(11) NOT NULL AUTO_INCREMENT COMMENT '학생들 수강신청목록',
  `lecture_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `class_registration_state` enum('대기','수강중','수료','과락','취소') NOT NULL,
  `class_registration_point` enum('0','1','2','3','4','5') NOT NULL DEFAULT '0',
  `class_registration_review` text DEFAULT NULL,
  `class_registration_createdate` datetime NOT NULL COMMENT '수강신청일',
  `class_registration_updatedate` datetime NOT NULL,
  PRIMARY KEY (`class_registration_no`),
  KEY `FK_class_registration_account` (`account_id`),
  KEY `FK_class_registration_lecture` (`lecture_no`),
  CONSTRAINT `FK_class_registration_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_class_registration_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- class_registration_cancel
CREATE TABLE `class_registration_cancel` (
  `class_registration_no` int(11) NOT NULL,
  `cancel_createdate` datetime NOT NULL,
  `cancel_content` varchar(200) NOT NULL,
  PRIMARY KEY (`class_registration_no`),
  CONSTRAINT `FK__class_registration` FOREIGN KEY (`class_registration_no`) REFERENCES `class_registration` (`class_registration_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- classroom
CREATE TABLE `classroom` (
  `classroom_no` int(11) NOT NULL AUTO_INCREMENT,
  `classroom_number` int(11) NOT NULL,
  `classroom_size` int(11) NOT NULL,
  `classroom_total` int(11) NOT NULL,
  PRIMARY KEY (`classroom_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- education
CREATE TABLE `education` (
  `education_no` int(11) NOT NULL AUTO_INCREMENT COMMENT '학력(강사,운영자)',
  `account_Id` varchar(50) NOT NULL,
  `education_school` varchar(50) NOT NULL COMMENT '학교',
  `education_major` varchar(50) NOT NULL COMMENT '전공',
  `education_startdate` date NOT NULL COMMENT '입학일',
  `education_enddate` date NOT NULL COMMENT '졸업일',
  PRIMARY KEY (`education_no`),
  KEY `FK_education_account` (`account_Id`),
  CONSTRAINT `FK_education_account` FOREIGN KEY (`account_Id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- faq
CREATE TABLE `faq` (
  `faq_no` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` varchar(50) NOT NULL,
  `faq_writer` varchar(50) NOT NULL DEFAULT '0',
  `faq_title` varchar(200) NOT NULL,
  `faq_content` text NOT NULL,
  `faq_createdate` datetime NOT NULL,
  `faq_updatedate` datetime NOT NULL,
  `faq_count` int(11) NOT NULL DEFAULT 0,
  `faq_category` varchar(50) NOT NULL,
  PRIMARY KEY (`faq_no`),
  KEY `FK_faq_account` (`account_id`),
  KEY `FK_faq_faq_category` (`faq_category`),
  CONSTRAINT `FK_faq_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_faq_faq_category` FOREIGN KEY (`faq_category`) REFERENCES `faq_category` (`faq_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- faq_category
CREATE TABLE `faq_category` (
  `faq_category` varchar(50) NOT NULL,
  PRIMARY KEY (`faq_category`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- lecture
CREATE TABLE `lecture` (
  `lecture_no` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` varchar(50) NOT NULL,
  `subject_no` int(11) NOT NULL,
  `teacher_name` varchar(50) NOT NULL,
  `lecture_name` varchar(50) NOT NULL,
  `textbook_isbn` varchar(500) NOT NULL,
  `lecture_startdate` date NOT NULL,
  `lecture_enddate` date NOT NULL,
  `lecture_total` int(11) NOT NULL COMMENT '강좌 정원',
  `classroom_no` int(11) NOT NULL,
  `lecture_createdate` datetime NOT NULL,
  `lecture_updatedate` datetime NOT NULL,
  PRIMARY KEY (`lecture_no`),
  KEY `FK_lecture_account` (`account_id`),
  KEY `FK_lecture_subject` (`subject_no`),
  KEY `FK_lecture_classroom` (`classroom_no`),
  KEY `FK_lecture_textbook` (`textbook_isbn`),
  CONSTRAINT `FK_lecture_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_lecture_classroom` FOREIGN KEY (`classroom_no`) REFERENCES `classroom` (`classroom_no`),
  CONSTRAINT `FK_lecture_subject` FOREIGN KEY (`subject_no`) REFERENCES `subject` (`subject_no`),
  CONSTRAINT `FK_lecture_textbook` FOREIGN KEY (`textbook_isbn`) REFERENCES `textbook` (`textbook_isbn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- lecture_archive
CREATE TABLE `lecture_archive` (
  `lecture_archive_no` int(11) NOT NULL AUTO_INCREMENT,
  `lecture_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `lecture_archive_writer` varchar(50) NOT NULL,
  `lecture_archive_title` varchar(200) NOT NULL,
  `lecture_archive_content` text NOT NULL,
  `lecture_archive_createdate` datetime NOT NULL,
  `lecture_archive_updatedate` datetime NOT NULL,
  `lecture_archive_count` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`lecture_archive_no`),
  KEY `FK_lecture_archive_lecture` (`lecture_no`),
  KEY `FK_lecture_archive_account` (`account_id`),
  CONSTRAINT `FK_lecture_archive_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_lecture_archive_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- lecture_archive_file
CREATE TABLE `lecture_archive_file` (
  `lecture_archive_file_uuid` varchar(500) NOT NULL,
  `lecture_archive_file_original` varchar(500) NOT NULL,
  `lecture_archive_no` int(11) NOT NULL,
  `lecture_archive_file_size` int(11) NOT NULL,
  `lecture_archive_file_type` varchar(200) NOT NULL,
  `lecture_archive_file_count` int(11) NOT NULL DEFAULT 0,
  `lecture_archive_file_createdate` datetime NOT NULL,
  PRIMARY KEY (`lecture_archive_file_uuid`),
  KEY `FK__lecture_archive` (`lecture_archive_no`),
  CONSTRAINT `FK__lecture_archive` FOREIGN KEY (`lecture_archive_no`) REFERENCES `lecture_archive` (`lecture_archive_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- lecture_notice
CREATE TABLE `lecture_notice` (
  `lecture_notice_no` int(11) NOT NULL AUTO_INCREMENT,
  `lecture_no` int(11) NOT NULL,
  `lecture_notice_title` varchar(200) NOT NULL,
  `lecture_notice_content` text NOT NULL,
  `lecture_notice_createdate` datetime NOT NULL,
  `lecture_notice_updatedate` datetime NOT NULL,
  `lecture_notice_count` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`lecture_notice_no`) USING BTREE,
  KEY `FK_lecture_notice_lecture` (`lecture_no`),
  CONSTRAINT `FK_lecture_notice_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- license
CREATE TABLE `license` (
  `license_no` int(11) NOT NULL AUTO_INCREMENT COMMENT 'auto increment',
  `account_id` varchar(50) NOT NULL,
  `license_number` varchar(200) NOT NULL COMMENT '자격증 번호',
  `license_name` varchar(200) NOT NULL COMMENT '자격증 이름',
  `license_agency` varchar(200) NOT NULL COMMENT '자격증 발급처',
  `license_getdate` date NOT NULL COMMENT '자격증 발급일',
  PRIMARY KEY (`license_no`),
  KEY `FK_license_account` (`account_id`),
  CONSTRAINT `FK_license_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- lms_notice
CREATE TABLE `lms_notice` (
  `lms_notice_no` int(11) NOT NULL AUTO_INCREMENT COMMENT '게시글 번호',
  `account_id` varchar(50) NOT NULL COMMENT '작성자 아이디',
  `lms_notice_writer` varchar(50) NOT NULL COMMENT '작성자 이름',
  `lms_notice_title` varchar(200) NOT NULL,
  `lms_notice_content` text NOT NULL,
  `lms_notice_createdate` datetime NOT NULL,
  `lms_notice_updatedate` datetime NOT NULL,
  `lms_notice_count` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`lms_notice_no`),
  KEY `FK_lms_notice_account` (`account_id`),
  CONSTRAINT `FK_lms_notice_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- login_log
CREATE TABLE `login_log` (
  `login_log_no` int(11) NOT NULL AUTO_INCREMENT,
  `account_id` varchar(50) NOT NULL,
  `login_log_date` datetime NOT NULL,
  `login_log_browser` varchar(50) NOT NULL,
  `login_log_ip` varchar(50) NOT NULL,
  `login_log_os` varchar(50) NOT NULL,
  PRIMARY KEY (`login_log_no`),
  KEY `FK_login_log_account` (`account_id`),
  CONSTRAINT `FK_login_log_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- manager
CREATE TABLE `manager` (
  `manager_id` varchar(50) NOT NULL,
  `manager_email` varchar(200) NOT NULL,
  `manager_phone` varchar(50) NOT NULL,
  `manager_name` varchar(50) NOT NULL,
  `manager_gender` enum('남','여') NOT NULL,
  `manager_birth` date NOT NULL,
  `manager_position` enum('대리','사원','팀장') DEFAULT NULL,
  `manager_address_main` text NOT NULL,
  `manager_address_sub` text NOT NULL,
  `manager_accessdate` datetime NOT NULL,
  `manager_updatedate` datetime NOT NULL,
  PRIMARY KEY (`manager_id`),
  UNIQUE KEY `manager_email` (`manager_email`),
  CONSTRAINT `FK_manager_account` FOREIGN KEY (`manager_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- manager_queue
CREATE TABLE `manager_queue` (
  `manager_id` varchar(50) NOT NULL,
  `manager_email` varchar(200) NOT NULL,
  `manager_phone` varchar(50) NOT NULL,
  `manager_name` varchar(50) NOT NULL,
  `manager_gender` enum('남','여') NOT NULL,
  `manager_birth` date NOT NULL,
  `manager_address_main` text NOT NULL,
  `manager_address_sub` text NOT NULL,
  PRIMARY KEY (`manager_id`),
  UNIQUE KEY `manager_email` (`manager_email`),
  CONSTRAINT `FK_manager_queue_account` FOREIGN KEY (`manager_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- multiplechoice
CREATE TABLE `multiplechoice` (
  `multiplechoice_no` int(11) NOT NULL AUTO_INCREMENT,
  `lecture_no` int(11) NOT NULL,
  `multiplechoice_id` int(11) NOT NULL,
  `multiplechoice_question` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `multiplechoice_answer` enum('1','2','3','4','5') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `multiplechoice_createdate` datetime NOT NULL,
  `multiplechoice_updatedate` datetime NOT NULL,
  `multiplechoice_score` int(11) NOT NULL,
  PRIMARY KEY (`multiplechoice_no`) USING BTREE,
  KEY `FK_multiplechoice_test` (`lecture_no`) USING BTREE,
  CONSTRAINT `FK_multiplechoice_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;

-- multiplechoice_example
CREATE TABLE `multiplechoice_example` (
  `multiplechoice_example_no` int(11) NOT NULL AUTO_INCREMENT,
  `multiplechoice_no` int(11) NOT NULL,
  `multiplechoice_example_id` enum('1','2','3','4','5') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `multiplechoice_example_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `multiplechoice_example_createdate` datetime NOT NULL,
  `multiplechoice_example_updatedate` datetime NOT NULL,
  PRIMARY KEY (`multiplechoice_example_no`) USING BTREE,
  KEY `FK_multiplechoice_example_multiplechoice` (`multiplechoice_no`),
  CONSTRAINT `FK_multiplechoice_example_multiplechoice` FOREIGN KEY (`multiplechoice_no`) REFERENCES `multiplechoice` (`multiplechoice_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;

-- mypage_image
CREATE TABLE `mypage_image` (
  `mypage_image_uuid` varchar(500) NOT NULL,
  `mypage_image_original` varchar(500) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `mypage_image_size` int(11) NOT NULL,
  `mypage_image_type` varchar(200) NOT NULL,
  `mypage_image_createdate` datetime NOT NULL,
  PRIMARY KEY (`mypage_image_uuid`),
  KEY `FK_mypage_image_account` (`account_id`) USING BTREE,
  CONSTRAINT `FK_mypage_image_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- note
CREATE TABLE `note` (
  `note_no` int(11) NOT NULL AUTO_INCREMENT,
  `note_title` varchar(50) NOT NULL,
  `note_content` text NOT NULL,
  `note_dispatcher_id` varchar(50) NOT NULL COMMENT '발신자 id',
  `note_dispatcher_name` varchar(200) NOT NULL COMMENT '발신자 이름',
  `note_receiver_id` varchar(50) NOT NULL COMMENT '수신자 id',
  `note_receiver_name` varchar(200) NOT NULL COMMENT '수신자 이름',
  `note_send_date` datetime NOT NULL,
  `note_is_read` enum('Y','N') NOT NULL COMMENT 'Y = 읽음, N = 안읽음',
  `note_delete` enum('none','dispatcher','receiver') NOT NULL COMMENT 'none = 미삭제, \r\ndispatcher = 발신자쪽만 삭제,\r\nreceiver = 수신자쪽만 삭제',
  PRIMARY KEY (`note_no`),
  KEY `FK_note_account` (`note_dispatcher_id`),
  KEY `FK_note_account_2` (`note_receiver_id`),
  CONSTRAINT `FK_note_account` FOREIGN KEY (`note_dispatcher_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_note_account_2` FOREIGN KEY (`note_receiver_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- question
CREATE TABLE `question` (
  `question_no` int(11) NOT NULL AUTO_INCREMENT,
  `lecture_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `question_writer` varchar(50) NOT NULL COMMENT '작성자 이름',
  `question_title` varchar(200) NOT NULL,
  `question_content` text NOT NULL,
  `question_createdate` datetime NOT NULL,
  `question_updatedate` datetime NOT NULL,
  `question_count` int(11) NOT NULL DEFAULT 0,
  `question_password` varchar(100) DEFAULT NULL COMMENT '비밀글',
  PRIMARY KEY (`question_no`),
  KEY `FK_question_lecture` (`lecture_no`),
  KEY `FK_question_account` (`account_id`),
  CONSTRAINT `FK_question_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_question_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- question_comment
CREATE TABLE `question_comment` (
  `question_comment_no` int(11) NOT NULL AUTO_INCREMENT,
  `question_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `question_comment_writer` varchar(50) NOT NULL,
  `question_comment_content` text NOT NULL,
  `question_comment_createdate` datetime NOT NULL,
  `question_comment_updatedate` datetime NOT NULL,
  PRIMARY KEY (`question_comment_no`),
  KEY `FK__question` (`question_no`),
  KEY `FK__account` (`account_id`),
  CONSTRAINT `FK__account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK__question` FOREIGN KEY (`question_no`) REFERENCES `question` (`question_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- question_file
CREATE TABLE `question_file` (
  `question_file_uuid` varchar(500) NOT NULL,
  `question_file_original` varchar(500) NOT NULL,
  `question_no` int(11) NOT NULL,
  `question_file_size` int(11) NOT NULL,
  `question_file_type` varchar(200) NOT NULL,
  `question_file_count` int(11) NOT NULL DEFAULT 0,
  `question_file_createdate` datetime NOT NULL,
  PRIMARY KEY (`question_file_uuid`) USING BTREE,
  KEY `FK_question_file_question` (`question_no`),
  CONSTRAINT `FK_question_file_question` FOREIGN KEY (`question_no`) REFERENCES `question` (`question_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;

-- report
CREATE TABLE `report` (
  `report_no` int(11) NOT NULL AUTO_INCREMENT,
  `lecture_no` int(11) NOT NULL,
  `report_title` varchar(200) NOT NULL,
  `report_content` text NOT NULL,
  `report_createdate` datetime NOT NULL,
  `report_updatedate` datetime NOT NULL,
  `report_startdate` datetime NOT NULL,
  `report_enddate` datetime NOT NULL,
  PRIMARY KEY (`report_no`),
  KEY `FK_report_lecture` (`lecture_no`),
  CONSTRAINT `FK_report_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- report_submit
CREATE TABLE `report_submit` (
  `report_submit_no` int(11) NOT NULL AUTO_INCREMENT,
  `report_no` int(11) NOT NULL,
  `account_id` varchar(50) NOT NULL,
  `report_submit_writer` varchar(50) NOT NULL COMMENT '과제제출 작성자',
  `report_submit_createdate` datetime NOT NULL,
  `report_submit_updatedate` datetime NOT NULL,
  `report_submit_title` varchar(200) NOT NULL,
  `report_submit_content` text NOT NULL,
  `report_submit_point` int(11) NOT NULL DEFAULT -1 COMMENT '-1 일 경우 채점을 안한 상태',
  `report_submit_feedback` text DEFAULT NULL,
  PRIMARY KEY (`report_submit_no`),
  UNIQUE KEY `UK_report_submit_report_account` (`report_no`,`account_id`),
  KEY `FK_report_submit_account` (`account_id`),
  KEY `FK_report_submit_report` (`report_no`),
  CONSTRAINT `FK_report_submit_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_report_submit_report` FOREIGN KEY (`report_no`) REFERENCES `report` (`report_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- report_submit_file
CREATE TABLE `report_submit_file` (
  `report_submit_file_uuid` varchar(500) NOT NULL,
  `report_submit_file_original` varchar(500) NOT NULL,
  `report_submit_no` int(11) NOT NULL,
  `report_submit_file_size` int(11) NOT NULL,
  `report_submit_file_type` varchar(200) NOT NULL,
  `report_submit_file_count` int(11) NOT NULL DEFAULT 0,
  `report_submit_file_createdate` datetime NOT NULL,
  PRIMARY KEY (`report_submit_file_uuid`),
  KEY `FK_report_submit_file_report_submit` (`report_submit_no`),
  CONSTRAINT `FK_report_submit_file_report_submit` FOREIGN KEY (`report_submit_no`) REFERENCES `report_submit` (`report_submit_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- student
CREATE TABLE `student` (
  `student_id` varchar(50) NOT NULL,
  `student_email` varchar(200) NOT NULL,
  `student_name` varchar(50) NOT NULL,
  `student_phone` varchar(50) NOT NULL,
  `student_gender` enum('남','여') NOT NULL,
  `student_birth` date NOT NULL,
  `student_address_main` text NOT NULL,
  `student_address_sub` text NOT NULL,
  `student_accessdate` datetime NOT NULL,
  `student_updatedate` datetime NOT NULL,
  `manager_id_access` varchar(50) NOT NULL,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `student_email` (`student_email`),
  KEY `FK_student_account` (`manager_id_access`),
  CONSTRAINT `FK_student_account` FOREIGN KEY (`manager_id_access`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_student_account_2` FOREIGN KEY (`student_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- student_queue
CREATE TABLE `student_queue` (
  `student_id` varchar(50) NOT NULL,
  `student_email` varchar(200) NOT NULL,
  `student_name` varchar(50) NOT NULL,
  `student_phone` varchar(50) NOT NULL,
  `student_gender` enum('남','여') NOT NULL,
  `student_birth` date NOT NULL,
  `student_address_main` text NOT NULL,
  `student_address_sub` text NOT NULL,
  PRIMARY KEY (`student_id`) USING BTREE,
  UNIQUE KEY `student_email` (`student_email`) USING BTREE,
  CONSTRAINT `FK_student_queue_account` FOREIGN KEY (`student_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC;

-- subject
CREATE TABLE `subject` (
  `subject_no` int(11) NOT NULL AUTO_INCREMENT,
  `subject_name` varchar(50) NOT NULL COMMENT '과목 이름',
  `subject_createdate` datetime NOT NULL,
  `subject_updatedate` datetime NOT NULL,
  `subject_totalday` int(11) NOT NULL,
  `subject_info` varchar(200) NOT NULL,
  PRIMARY KEY (`subject_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- syllabus
CREATE TABLE `syllabus` (
  `syllabus_file_uuid` varchar(500) NOT NULL,
  `syllabus_file_original` varchar(500) NOT NULL,
  `lecture_no` int(11) NOT NULL,
  `syllabus_file_size` int(11) NOT NULL,
  `syllabus_file_type` varchar(200) NOT NULL,
  `syllabus_file_count` int(11) NOT NULL DEFAULT 0,
  `syllabus_file_createdate` datetime NOT NULL,
  PRIMARY KEY (`syllabus_file_uuid`),
  KEY `FK_syllabus_lecture` (`lecture_no`),
  CONSTRAINT `FK_syllabus_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- teacher
CREATE TABLE `teacher` (
  `teacher_id` varchar(50) NOT NULL,
  `teacher_email` varchar(200) NOT NULL,
  `teacher_name` varchar(50) NOT NULL,
  `teacher_phone` varchar(50) NOT NULL,
  `teacher_gender` enum('남','여') NOT NULL,
  `teacher_birth` date NOT NULL,
  `teacher_address_main` text NOT NULL,
  `teacher_address_sub` text NOT NULL,
  `teacher_accessdate` datetime NOT NULL,
  `teacher_updatedate` datetime NOT NULL,
  `manager_id_access` varchar(50) NOT NULL,
  `teacher_info` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`teacher_id`),
  UNIQUE KEY `teacher_email` (`teacher_email`),
  KEY `FK_teacher_account` (`manager_id_access`),
  CONSTRAINT `FK_teacher_account` FOREIGN KEY (`manager_id_access`) REFERENCES `account` (`account_id`),
  CONSTRAINT `FK_teacher_account_2` FOREIGN KEY (`teacher_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- teacher_queue
CREATE TABLE `teacher_queue` (
  `teacher_id` varchar(50) NOT NULL,
  `teacher_email` varchar(200) NOT NULL,
  `teacher_name` varchar(50) NOT NULL,
  `teacher_phone` varchar(50) NOT NULL,
  `teacher_gender` enum('남','여') NOT NULL,
  `teacher_birth` date NOT NULL,
  `teacher_address_main` text NOT NULL,
  `teacher_address_sub` text NOT NULL,
  PRIMARY KEY (`teacher_id`) USING BTREE,
  UNIQUE KEY `teacher_email` (`teacher_email`),
  CONSTRAINT `FK_teacher_queue_account` FOREIGN KEY (`teacher_id`) REFERENCES `account` (`account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- test
CREATE TABLE `test` (
  `lecture_no` int(11) NOT NULL,
  `test_startdate` datetime NOT NULL COMMENT '시험 시작일',
  `test_enddate` datetime NOT NULL COMMENT '시험 종료일',
  `test_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '시험내용',
  `test_createdate` datetime NOT NULL,
  `test_updatedate` datetime NOT NULL,
  PRIMARY KEY (`lecture_no`) USING BTREE,
  KEY `FK_test_lecture` (`lecture_no`),
  CONSTRAINT `FK_test_lecture` FOREIGN KEY (`lecture_no`) REFERENCES `lecture` (`lecture_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci;

-- textbook
CREATE TABLE `textbook` (
  `textbook_isbn` varchar(500) NOT NULL,
  `textbook_title` varchar(200) NOT NULL COMMENT '교재 이름',
  `textbook_writer` varchar(200) NOT NULL COMMENT '교재 저자',
  `textbook_publisher` varchar(200) NOT NULL COMMENT '교재 출판사',
  `textbook_publishdate` date NOT NULL COMMENT '교재 출판일',
  `textbook_info` text NOT NULL COMMENT '교재 정보',
  `textbook_price` int(11) NOT NULL DEFAULT 0 COMMENT '교재 가격',
  PRIMARY KEY (`textbook_isbn`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 객관식 답안 채점 : 정답이면 문제 배점, 오답이면 0점
DELIMITER ;;
CREATE PROCEDURE `update_answer_score`(
	IN `param_multiplechoice_no` INT,
	IN `param_account_id` VARCHAR(50)
)
BEGIN
	DECLARE score INT;
	DECLARE student_answer INT;
	DECLARE answer INT;

	SET score = (
		SELECT
			multiplechoice_score
		FROM
			multiplechoice
		WHERE
			multiplechoice_no = param_multiplechoice_no
	);

	SET student_answer = (
		SELECT
			answer_select
		FROM
			answersheet
		WHERE
			multiplechoice_no = param_multiplechoice_no AND
			account_id = param_account_id
	);

	SET answer = (
		SELECT
			multiplechoice_answer
		FROM
			multiplechoice
		WHERE
			multiplechoice_no = param_multiplechoice_no
	);

	if (student_answer = answer) THEN

		UPDATE
			answersheet
		SET
			answer_score = score
		WHERE
			multiplechoice_no = param_multiplechoice_no AND
			account_id = param_account_id;
	ELSE

		UPDATE
			answersheet
		SET
			answer_score = 0
		WHERE
			multiplechoice_no = param_multiplechoice_no AND
			account_id = param_account_id;
	END IF;
END;;
DELIMITER ;

SET FOREIGN_KEY_CHECKS = 1;

-- KaamConnect installation schema for MariaDB/MySQL-compatible databases.

SET FOREIGN_KEY_CHECKS=0;

CREATE TABLE `admin_account_actions` (
  `action_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action_at` datetime(6) NOT NULL,
  `new_status` varchar(30) NOT NULL,
  `previous_status` varchar(30) NOT NULL,
  `reason` varchar(500) NOT NULL,
  `admin_id` bigint(20) NOT NULL,
  `customer_id` bigint(20) DEFAULT NULL,
  `worker_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`action_id`),
  KEY `FKqbodgfd78y8ye7hhi1jh5c9cm` (`admin_id`),
  KEY `FKs9qm5hmrb5xbgkmihphlb2hys` (`customer_id`),
  KEY `FKpkxvxyda90hgwbalf4e46wvo5` (`worker_id`),
  CONSTRAINT `FKpkxvxyda90hgwbalf4e46wvo5` FOREIGN KEY (`worker_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKqbodgfd78y8ye7hhi1jh5c9cm` FOREIGN KEY (`admin_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKs9qm5hmrb5xbgkmihphlb2hys` FOREIGN KEY (`customer_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `bookings` (
  `booking_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_label_snapshot` varchar(100) DEFAULT NULL,
  `address_line_snapshot` varchar(255) NOT NULL,
  `appointment_end` datetime(6) NOT NULL,
  `appointment_start` datetime(6) NOT NULL,
  `base_inspection_fee` decimal(10,2) DEFAULT NULL,
  `booking_status` enum('ACCEPTED','CANCELLED','COMPLETED','EXPIRED','REJECTED','REQUESTED') NOT NULL,
  `cancellation_reason` varchar(1000) DEFAULT NULL,
  `category_name_snapshot` varchar(150) NOT NULL,
  `city_snapshot` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `inspection_fee` decimal(10,2) NOT NULL,
  `inspection_fee_accepted` bit(1) NOT NULL,
  `inspection_fee_accepted_at` datetime(6) DEFAULT NULL,
  `landmark_snapshot` varchar(255) DEFAULT NULL,
  `latitude_snapshot` double DEFAULT NULL,
  `locality_snapshot` varchar(150) NOT NULL,
  `longitude_snapshot` double DEFAULT NULL,
  `maximum_inspection_fee` decimal(10,2) DEFAULT NULL,
  `minimum_inspection_fee` decimal(10,2) DEFAULT NULL,
  `pincode_snapshot` varchar(6) NOT NULL,
  `problem_description` varchar(2000) NOT NULL,
  `raw_inspection_fee` decimal(10,2) DEFAULT NULL,
  `round_trip_distance_km` decimal(10,3) DEFAULT NULL,
  `specialisation_name_snapshot` varchar(150) NOT NULL,
  `state_snapshot` varchar(100) NOT NULL,
  `travel_charge` decimal(10,2) DEFAULT NULL,
  `travel_charge_per_km` decimal(10,2) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_response_reason` varchar(1000) DEFAULT NULL,
  `customer_address_id` bigint(20) DEFAULT NULL,
  `customer_profile_id` bigint(20) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  `specialisation_id` bigint(20) DEFAULT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  `proposed_appointment_end` datetime(6) DEFAULT NULL,
  `proposed_appointment_start` datetime(6) DEFAULT NULL,
  `reschedule_reason` varchar(1000) DEFAULT NULL,
  `reschedule_requested_by` varchar(20) DEFAULT NULL,
  `reschedule_status` enum('APPROVED','PENDING','REJECTED') DEFAULT NULL,
  `customer_contact_sharing_consent` tinyint(1) NOT NULL DEFAULT 0,
  `worker_contact_sharing_consent` tinyint(1) NOT NULL DEFAULT 0,
  `opportunity_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`booking_id`),
  UNIQUE KEY `uq_bookings_opportunity_id` (`opportunity_id`),
  KEY `idx_booking_customer` (`customer_profile_id`),
  KEY `idx_booking_worker` (`worker_profile_id`),
  KEY `idx_booking_status` (`booking_status`),
  KEY `idx_booking_appointment` (`appointment_start`),
  KEY `FKrohv050pqudloul489c82rhe3` (`customer_address_id`),
  KEY `FKqw7gekqaqm9w8iln92nk39t3u` (`category_id`),
  KEY `FKmon3q8h31cp66ualygssu1sys` (`specialisation_id`),
  CONSTRAINT `FKgkeun1f2flftm0idq3v8vj43p` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`),
  CONSTRAINT `FKmon3q8h31cp66ualygssu1sys` FOREIGN KEY (`specialisation_id`) REFERENCES `service_specialisations` (`specialisation_id`),
  CONSTRAINT `FKqw7gekqaqm9w8iln92nk39t3u` FOREIGN KEY (`category_id`) REFERENCES `service_categories` (`category_id`),
  CONSTRAINT `FKrljsmj3p5w2vnhioq66m10l4k` FOREIGN KEY (`customer_profile_id`) REFERENCES `customer_profiles` (`profile_id`),
  CONSTRAINT `FKrohv050pqudloul489c82rhe3` FOREIGN KEY (`customer_address_id`) REFERENCES `customer_addresses` (`address_id`),
  CONSTRAINT `fk_bookings_opportunity` FOREIGN KEY (`opportunity_id`) REFERENCES `opportunities` (`opportunity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `category_inspection_fee_configurations` (
  `category_configuration_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `base_inspection_fee` decimal(10,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `maximum_inspection_fee` decimal(10,2) NOT NULL,
  `minimum_inspection_fee` decimal(10,2) NOT NULL,
  `travel_charge_per_km` decimal(10,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  PRIMARY KEY (`category_configuration_id`),
  UNIQUE KEY `uk_category_inspection_fee` (`category_id`),
  CONSTRAINT `FKnva1oyjk450bwonbc95m4hvwl` FOREIGN KEY (`category_id`) REFERENCES `service_categories` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `complaints` (
  `complaint_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(2000) NOT NULL,
  `resolution_notes` varchar(2000) DEFAULT NULL,
  `status` enum('OPEN','REJECTED','RESOLVED','UNDER_REVIEW') NOT NULL,
  `subject` varchar(150) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `against_user_id` bigint(20) NOT NULL,
  `job_id` bigint(20) NOT NULL,
  `reported_by_user_id` bigint(20) NOT NULL,
  `reviewed_by_admin_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`complaint_id`),
  KEY `FKnti8axx0odaopryt83exegh5l` (`against_user_id`),
  KEY `FK4wudv086qml9k5fw39sn3j0s2` (`job_id`),
  KEY `FKa44ns9fxsiq67a1x4q8o49yxv` (`reported_by_user_id`),
  KEY `FK4j85f7hw8w6gmdghqphyhul1n` (`reviewed_by_admin_id`),
  CONSTRAINT `FK4j85f7hw8w6gmdghqphyhul1n` FOREIGN KEY (`reviewed_by_admin_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FK4wudv086qml9k5fw39sn3j0s2` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`job_id`),
  CONSTRAINT `FKa44ns9fxsiq67a1x4q8o49yxv` FOREIGN KEY (`reported_by_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKnti8axx0odaopryt83exegh5l` FOREIGN KEY (`against_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `customer_addresses` (
  `address_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_label` varchar(30) NOT NULL,
  `address_line` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `default_address` bit(1) NOT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `locality` varchar(100) NOT NULL,
  `longitude` double DEFAULT NULL,
  `pincode` varchar(10) NOT NULL,
  `state` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`address_id`),
  KEY `FKo7mr3x5q0wbtx0xcvlgx7xawb` (`profile_id`),
  CONSTRAINT `FKo7mr3x5q0wbtx0xcvlgx7xawb` FOREIGN KEY (`profile_id`) REFERENCES `customer_profiles` (`profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `customer_notification_preferences` (
  `preference_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `booking_updates` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `promotional_updates` bit(1) NOT NULL,
  `quotation_updates` bit(1) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`preference_id`),
  UNIQUE KEY `UKku39ym978wgrof8ea2ynm8ndm` (`profile_id`),
  CONSTRAINT `FKh1gybd5la2tfxkq8txnp6obkb` FOREIGN KEY (`profile_id`) REFERENCES `customer_profiles` (`profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `customer_profiles` (
  `profile_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `preferred_language` enum('ENGLISH','HINDI','TELUGU') NOT NULL,
  `profile_photo` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `selected_service_address_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`profile_id`),
  UNIQUE KEY `UKcw536j6opmbegf01k4hykv2vs` (`user_id`),
  KEY `FKrf2c81q5aypfwh3ypp6x2wk9m` (`selected_service_address_id`),
  CONSTRAINT `FK69orkdj1un5rh845ngvvmd1xs` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKrf2c81q5aypfwh3ypp6x2wk9m` FOREIGN KEY (`selected_service_address_id`) REFERENCES `customer_addresses` (`address_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `identity_verification_reviews` (
  `review_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `document_id` bigint(20) NOT NULL,
  `new_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `previous_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `reason` varchar(500) NOT NULL,
  `reviewed_at` datetime(6) NOT NULL,
  `admin_user_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`review_id`),
  KEY `FKn8n2764kfse75ir6s1hafsusq` (`admin_user_id`),
  KEY `FKpmg7pokdr3osxj9x1gabfc7o3` (`worker_profile_id`),
  CONSTRAINT `FKn8n2764kfse75ir6s1hafsusq` FOREIGN KEY (`admin_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKpmg7pokdr3osxj9x1gabfc7o3` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `inspections` (
  `inspection_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `additional_notes` varchar(2000) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `diagnosis` varchar(2000) DEFAULT NULL,
  `inspection_findings` varchar(3000) DEFAULT NULL,
  `inspection_status` enum('CANCELLED','COMPLETED','IN_PROGRESS','SCHEDULED') NOT NULL,
  `recommended_work` varchar(2000) DEFAULT NULL,
  `started_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `booking_id` bigint(20) NOT NULL,
  PRIMARY KEY (`inspection_id`),
  UNIQUE KEY `uk_inspection_booking` (`booking_id`),
  KEY `idx_inspection_status` (`inspection_status`),
  CONSTRAINT `FK8a7o49f85dtygxpdn108qhmrl` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `inspection_fee_configurations` (
  `configuration_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `base_inspection_fee` decimal(10,2) NOT NULL,
  `configuration_key` varchar(30) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `maximum_inspection_fee` decimal(10,2) NOT NULL,
  `minimum_inspection_fee` decimal(10,2) NOT NULL,
  `travel_charge_per_km` decimal(10,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`configuration_id`),
  UNIQUE KEY `uk_inspection_fee_config_key` (`configuration_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `inspection_fee_payments` (
  `payment_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `customer_confirmed` bit(1) NOT NULL,
  `customer_confirmed_at` datetime(6) DEFAULT NULL,
  `payment_method` enum('BANK_TRANSFER','CASH','OTHER','UPI') DEFAULT NULL,
  `payment_status` enum('CONFIRMED','PENDING') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_confirmed` bit(1) NOT NULL,
  `worker_confirmed_at` datetime(6) DEFAULT NULL,
  `booking_id` bigint(20) NOT NULL,
  PRIMARY KEY (`payment_id`),
  UNIQUE KEY `uk_inspection_fee_payment_booking` (`booking_id`),
  CONSTRAINT `FK7nb29ni897vxpyqfo0gbcu2fi` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `jobs` (
  `job_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `completed_at` datetime(6) DEFAULT NULL,
  `completion_submitted_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `job_status` enum('CANCELLED','COMPLETED','COMPLETION_PENDING','IN_PROGRESS','NOT_STARTED') NOT NULL,
  `started_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `quotation_id` bigint(20) NOT NULL,
  `confirmed_payment_amount` decimal(12,2) DEFAULT NULL,
  `customer_payment_confirmed` bit(1) NOT NULL,
  `customer_payment_confirmed_at` datetime(6) DEFAULT NULL,
  `customer_work_accepted` bit(1) NOT NULL,
  `customer_work_accepted_at` datetime(6) DEFAULT NULL,
  `customer_work_issue` varchar(500) DEFAULT NULL,
  `customer_work_issue_reported_at` datetime(6) DEFAULT NULL,
  `payment_method` enum('BANK_TRANSFER','CASH','OTHER','UPI') DEFAULT NULL,
  `worker_payment_confirmed` bit(1) NOT NULL,
  `worker_payment_confirmed_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`job_id`),
  UNIQUE KEY `uk_job_quotation` (`quotation_id`),
  KEY `idx_job_status` (`job_status`),
  CONSTRAINT `FK98k9vjkcah0vpp89fcma31s7h` FOREIGN KEY (`quotation_id`) REFERENCES `quotations` (`quotation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `job_completion_otps` (
  `otp_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `attempts` int(11) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `otp_hash` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `verified` bit(1) NOT NULL,
  `verified_at` datetime(6) DEFAULT NULL,
  `job_id` bigint(20) NOT NULL,
  PRIMARY KEY (`otp_id`),
  UNIQUE KEY `UKss5ph9wi1tir9d4xpm7gb09sr` (`job_id`),
  CONSTRAINT `FKllo7qgysilugvuj4mnsde25ae` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`job_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `job_progress_updates` (
  `progress_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) NOT NULL,
  `status` varchar(30) NOT NULL,
  `updated_by_role` varchar(20) NOT NULL,
  `updated_by_user_id` bigint(20) NOT NULL,
  `job_id` bigint(20) NOT NULL,
  PRIMARY KEY (`progress_id`),
  KEY `idx_job_progress_job` (`job_id`),
  CONSTRAINT `FK7yudmkt04ruwdkgtp9yxfx6qi` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`job_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `material_bills` (
  `material_bill_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_type` varchar(100) NOT NULL,
  `file_size` bigint(20) NOT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `stored_file_name` varchar(100) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `uploaded_by_user_id` bigint(20) NOT NULL,
  `job_id` bigint(20) NOT NULL,
  PRIMARY KEY (`material_bill_id`),
  UNIQUE KEY `UKh0u8hserdbyjab8wlai4aamln` (`stored_file_name`),
  KEY `idx_material_bill_job` (`job_id`),
  CONSTRAINT `FK8bn8qut920pckcokrdl167noi` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`job_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `notifications` (
  `notification_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `event_key` varchar(160) NOT NULL,
  `message` varchar(1000) NOT NULL,
  `is_read` bit(1) NOT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `related_id` bigint(20) DEFAULT NULL,
  `related_type` varchar(40) DEFAULT NULL,
  `title` varchar(120) NOT NULL,
  `type` enum('ACCOUNT','BOOKING','COMPLAINT','INSPECTION','JOB','OPPORTUNITY','QUOTATION','TRAVEL_ORIGIN','VERIFICATION') NOT NULL,
  `recipient_user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`notification_id`),
  UNIQUE KEY `uk_notification_event_key` (`event_key`),
  KEY `idx_notification_recipient_created` (`recipient_user_id`,`created_at`),
  KEY `idx_notification_recipient_read` (`recipient_user_id`,`is_read`),
  CONSTRAINT `FKt8ievafor22iuvg5sd4p7lhbk` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `opportunities` (
  `opportunity_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_line` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(2000) NOT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `locality` varchar(100) NOT NULL,
  `longitude` double DEFAULT NULL,
  `maximum_budget` decimal(12,2) DEFAULT NULL,
  `minimum_budget` decimal(12,2) DEFAULT NULL,
  `pincode` varchar(10) NOT NULL,
  `preferred_date` date DEFAULT NULL,
  `state` varchar(100) NOT NULL,
  `status` enum('CLOSED','EXPIRED','FILLED','OPEN') NOT NULL,
  `title` varchar(150) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `customer_address_id` bigint(20) NOT NULL,
  `customer_profile_id` bigint(20) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  `selected_worker_profile_id` bigint(20) DEFAULT NULL,
  `preferred_time_slot` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`opportunity_id`),
  KEY `FKmcymwu434iovp1yc2twcq849v` (`customer_address_id`),
  KEY `FKprdhm2oekr78m8uufgywq8uyc` (`customer_profile_id`),
  KEY `FKaloskor1wytblpq27rifo6ohq` (`category_id`),
  KEY `FK5hvu6s7k9rvqok52eaukkmvap` (`selected_worker_profile_id`),
  CONSTRAINT `FK5hvu6s7k9rvqok52eaukkmvap` FOREIGN KEY (`selected_worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`),
  CONSTRAINT `FKaloskor1wytblpq27rifo6ohq` FOREIGN KEY (`category_id`) REFERENCES `service_categories` (`category_id`),
  CONSTRAINT `FKmcymwu434iovp1yc2twcq849v` FOREIGN KEY (`customer_address_id`) REFERENCES `customer_addresses` (`address_id`),
  CONSTRAINT `FKprdhm2oekr78m8uufgywq8uyc` FOREIGN KEY (`customer_profile_id`) REFERENCES `customer_profiles` (`profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `opportunity_interests` (
  `interest_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `message` varchar(1000) DEFAULT NULL,
  `status` enum('ACCEPTED','PENDING','REJECTED','WITHDRAWN') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `opportunity_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`interest_id`),
  UNIQUE KEY `uk_opportunity_worker_interest` (`opportunity_id`,`worker_profile_id`),
  KEY `FKky2b8qcpqp31u54x758vut367` (`worker_profile_id`),
  CONSTRAINT `FK1scwappbwlcc04l5sbckipqd0` FOREIGN KEY (`opportunity_id`) REFERENCES `opportunities` (`opportunity_id`),
  CONSTRAINT `FKky2b8qcpqp31u54x758vut367` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `opportunity_photos` (
  `photo_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_type` varchar(50) NOT NULL,
  `file_name` varchar(100) NOT NULL,
  `file_size` bigint(20) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `opportunity_id` bigint(20) NOT NULL,
  PRIMARY KEY (`photo_id`),
  UNIQUE KEY `UKn46j22pachpxg2wjirwefd0qd` (`file_name`),
  KEY `FK3x006un4tm7teqi35pvleeys6` (`opportunity_id`),
  CONSTRAINT `FK3x006un4tm7teqi35pvleeys6` FOREIGN KEY (`opportunity_id`) REFERENCES `opportunities` (`opportunity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quotations` (
  `quotation_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `additional_charges` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency_code` varchar(3) NOT NULL,
  `labour_charges` decimal(12,2) NOT NULL,
  `material_charges` decimal(12,2) NOT NULL,
  `quotation_status` enum('APPROVED','DRAFT','EXPIRED','REJECTED','REVISION_REQUESTED','SUBMITTED','SUPERSEDED') NOT NULL,
  `revision_number` int(11) NOT NULL,
  `terms_and_conditions` varchar(2000) DEFAULT NULL,
  `total_amount` decimal(12,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `work_description` varchar(3000) NOT NULL,
  `inspection_id` bigint(20) NOT NULL,
  `customer_decision_at` datetime(6) DEFAULT NULL,
  `customer_decision_note` varchar(1000) DEFAULT NULL,
  `customer_decision_user_id` bigint(20) DEFAULT NULL,
  `revision_request_reason` varchar(1000) DEFAULT NULL,
  `revision_requested_at` datetime(6) DEFAULT NULL,
  `submitted_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quotation_id`),
  UNIQUE KEY `uk_quotation_inspection_revision` (`inspection_id`,`revision_number`),
  KEY `idx_quotation_status` (`quotation_status`),
  KEY `idx_quotation_revision` (`inspection_id`,`revision_number`),
  CONSTRAINT `FKa72r6yxivkcy1ksx2s6rex7su` FOREIGN KEY (`inspection_id`) REFERENCES `inspections` (`inspection_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quotation_charge_items` (
  `charge_item_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(150) NOT NULL,
  `quotation_id` bigint(20) NOT NULL,
  PRIMARY KEY (`charge_item_id`),
  KEY `idx_charge_item_quotation` (`quotation_id`),
  CONSTRAINT `FK5hb3vouah6sjcows1av724kr` FOREIGN KEY (`quotation_id`) REFERENCES `quotations` (`quotation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quotation_material_bills` (
  `bill_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(12,2) NOT NULL,
  `content_type` varchar(100) NOT NULL,
  `description` varchar(200) NOT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `stored_file_name` varchar(100) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `quotation_id` bigint(20) NOT NULL,
  PRIMARY KEY (`bill_id`),
  KEY `idx_material_bill_quotation` (`quotation_id`),
  CONSTRAINT `FKrqcy6a8tq7ufp133yacpdxnda` FOREIGN KEY (`quotation_id`) REFERENCES `quotations` (`quotation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `reviews` (
  `review_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `comment` varchar(1000) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `rating` int(11) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `customer_profile_id` bigint(20) NOT NULL,
  `job_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`review_id`),
  UNIQUE KEY `uk_review_job` (`job_id`),
  KEY `FKk0crsbbji0x0xb70b3pilcjvr` (`customer_profile_id`),
  KEY `FKipk004fbe5mqtu4d9eab5y0g6` (`worker_profile_id`),
  CONSTRAINT `FKipk004fbe5mqtu4d9eab5y0g6` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`),
  CONSTRAINT `FKk0crsbbji0x0xb70b3pilcjvr` FOREIGN KEY (`customer_profile_id`) REFERENCES `customer_profiles` (`profile_id`),
  CONSTRAINT `FKqnic4bk1c0ljhjkvyrr055m4a` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`job_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `service_categories` (
  `category_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `category_name` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `uk_service_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `service_specialisations` (
  `specialisation_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `specialisation_name` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  PRIMARY KEY (`specialisation_id`),
  UNIQUE KEY `uk_category_specialisation` (`category_id`,`specialisation_name`),
  CONSTRAINT `FK4xrouklbw8b1q8gb4dwbiq64v` FOREIGN KEY (`category_id`) REFERENCES `service_categories` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `skill_verification_reviews` (
  `review_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `document_id` bigint(20) NOT NULL,
  `new_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `previous_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `reason` varchar(500) NOT NULL,
  `reviewed_at` datetime(6) NOT NULL,
  `admin_user_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`review_id`),
  KEY `FKq8atx67eev06ca5rtigkhov1y` (`admin_user_id`),
  KEY `FK16saxh9ki3fm0wywu1dj9hgtk` (`worker_profile_id`),
  CONSTRAINT `FK16saxh9ki3fm0wywu1dj9hgtk` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`),
  CONSTRAINT `FKq8atx67eev06ca5rtigkhov1y` FOREIGN KEY (`admin_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `support_requests` (
  `support_request_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_response` varchar(3000) DEFAULT NULL,
  `category` varchar(40) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(3000) NOT NULL,
  `responded_at` datetime(6) DEFAULT NULL,
  `status` enum('CLOSED','IN_PROGRESS','OPEN','RESOLVED') NOT NULL,
  `subject` varchar(150) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `requester_user_id` bigint(20) NOT NULL,
  `responded_by_admin_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`support_request_id`),
  KEY `FKpogc3wvbnnxgrv2yu8vexyuew` (`requester_user_id`),
  KEY `FKka61frern5urgcvvp4owr8b93` (`responded_by_admin_id`),
  CONSTRAINT `FKka61frern5urgcvvp4owr8b93` FOREIGN KEY (`responded_by_admin_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKpogc3wvbnnxgrv2yu8vexyuew` FOREIGN KEY (`requester_user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `users` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('CUSTOMER','WORKER','ADMIN') NOT NULL,
  `account_status` enum('ACTIVE','INACTIVE','BLOCKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `admin_profile_photo` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_appointment_slot_settings` (
  `settings_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `appointment_duration_minutes` int(11) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`settings_id`),
  UNIQUE KEY `uk_worker_appointment_slot_settings` (`worker_profile_id`),
  CONSTRAINT `FK9rwt8liqlpxkxpbdrno9x1h96` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_availability_settings` (
  `settings_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `available_for_work` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`settings_id`),
  UNIQUE KEY `UKobd9ed4dkiuil2fauvo4g8iqx` (`worker_profile_id`),
  CONSTRAINT `FKipm7bpu32xl40ljt8wtau08p0` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_blocked_periods` (
  `blocked_period_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `end_date_time` datetime(6) NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `start_date_time` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`blocked_period_id`),
  KEY `idx_worker_blocked_period` (`worker_profile_id`,`start_date_time`,`end_date_time`),
  CONSTRAINT `FK6sud0ebe7mt2ea5wqtvqjxqm5` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_documents` (
  `document_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_type` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `document_type` enum('AADHAAR','ADDRESS_PROOF','QUALIFICATION_CERTIFICATE','SKILL_CERTIFICATE') NOT NULL,
  `file_size` bigint(20) NOT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `stored_file_name` varchar(255) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`document_id`),
  UNIQUE KEY `UK1a1dcbjth4pjyvedoxbiw38pd` (`stored_file_name`),
  KEY `FKecrkq4o6udr1nwpr2l1aesfv8` (`worker_profile_id`),
  CONSTRAINT `FKecrkq4o6udr1nwpr2l1aesfv8` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_portfolio` (
  `portfolio_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `content_type` varchar(255) NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `original_file_name` varchar(255) DEFAULT NULL,
  `stored_file_name` varchar(255) NOT NULL,
  `title` varchar(255) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`portfolio_id`),
  KEY `FKpg5jiomxfcsrngd8ahp6v6idf` (`worker_profile_id`),
  CONSTRAINT `FKpg5jiomxfcsrngd8ahp6v6idf` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_profiles` (
  `worker_profile_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `city` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `experience_years` int(11) DEFAULT NULL,
  `identity_verification_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `locality` varchar(100) DEFAULT NULL,
  `profession` varchar(100) DEFAULT NULL,
  `professional_description` varchar(1000) DEFAULT NULL,
  `profile_photo` varchar(255) DEFAULT NULL,
  `residential_address` varchar(255) DEFAULT NULL,
  `skill_verification_status` enum('NOT_SUBMITTED','PENDING','REJECTED','VERIFIED') NOT NULL,
  `specialization` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`worker_profile_id`),
  UNIQUE KEY `UKljmkjf5tk6w2jt5w4q7rnv3er` (`user_id`),
  CONSTRAINT `FKcnisf432fdaiietnktm4a06nt` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_qualifications` (
  `qualification_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `certificate_reference` varchar(255) DEFAULT NULL,
  `issuing_organization` varchar(150) DEFAULT NULL,
  `qualification_name` varchar(150) NOT NULL,
  `year_obtained` int(11) DEFAULT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`qualification_id`),
  KEY `FKp0wlpjbb6uyi77drv7dsg4xl5` (`worker_profile_id`),
  CONSTRAINT `FKp0wlpjbb6uyi77drv7dsg4xl5` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_service_areas` (
  `service_area_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `city` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `latitude` double DEFAULT NULL,
  `locality` varchar(100) NOT NULL,
  `longitude` double DEFAULT NULL,
  `pincode` varchar(10) NOT NULL,
  `state` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`service_area_id`),
  UNIQUE KEY `uk_worker_service_area` (`worker_profile_id`,`locality`,`city`,`state`,`pincode`),
  KEY `idx_worker_service_area_location` (`city`,`state`,`locality`,`pincode`),
  CONSTRAINT `FKrriu2qtvxs6icubi6eqmt3xqy` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_service_mappings` (
  `mapping_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `specialisation_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`mapping_id`),
  UNIQUE KEY `uk_worker_specialisation` (`worker_profile_id`,`specialisation_id`),
  KEY `idx_worker_service_specialisation` (`specialisation_id`),
  CONSTRAINT `FK4h5ydhu78aqr7cn0lcwjk7mlx` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`),
  CONSTRAINT `FKsc31jedlsm80viuunkiiew7wn` FOREIGN KEY (`specialisation_id`) REFERENCES `service_specialisations` (`specialisation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_skills` (
  `skill_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `description` varchar(500) DEFAULT NULL,
  `experience_years` int(11) NOT NULL,
  `skill_name` varchar(100) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`skill_id`),
  KEY `FK4su08218arc4wh4gfc0nwrgba` (`worker_profile_id`),
  CONSTRAINT `FK4su08218arc4wh4gfc0nwrgba` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_travel_origins` (
  `origin_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_line` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `latitude` double NOT NULL,
  `locality` varchar(100) NOT NULL,
  `longitude` double NOT NULL,
  `pincode` varchar(10) NOT NULL,
  `state` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`origin_id`),
  UNIQUE KEY `uk_worker_travel_origin` (`worker_profile_id`),
  CONSTRAINT `FKqv8hs6cx7h3o7kmqxay8u1wrb` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_travel_origin_change_requests` (
  `request_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address_line` varchar(255) NOT NULL,
  `city` varchar(100) NOT NULL,
  `decided_at` datetime(6) DEFAULT NULL,
  `explanation` varchar(1000) DEFAULT NULL,
  `landmark` varchar(150) DEFAULT NULL,
  `latitude` double NOT NULL,
  `locality` varchar(100) NOT NULL,
  `longitude` double NOT NULL,
  `pincode` varchar(10) NOT NULL,
  `previous_address_line` varchar(255) DEFAULT NULL,
  `previous_city` varchar(100) DEFAULT NULL,
  `previous_landmark` varchar(150) DEFAULT NULL,
  `previous_latitude` double DEFAULT NULL,
  `previous_locality` varchar(100) DEFAULT NULL,
  `previous_longitude` double DEFAULT NULL,
  `previous_pincode` varchar(10) DEFAULT NULL,
  `previous_state` varchar(100) DEFAULT NULL,
  `rejection_reason` varchar(1000) DEFAULT NULL,
  `state` varchar(100) NOT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') NOT NULL,
  `submitted_at` datetime(6) NOT NULL,
  `decided_by_user_id` bigint(20) DEFAULT NULL,
  `proof_document_id` bigint(20) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`request_id`),
  UNIQUE KEY `UK6a0r9urjcb5uwluga078n9291` (`proof_document_id`),
  KEY `FK1830dkdoaqrl7usaafkq8t0ug` (`decided_by_user_id`),
  KEY `FKnlskk0wnt4ugdkdluyeu6y70d` (`worker_profile_id`),
  CONSTRAINT `FK1830dkdoaqrl7usaafkq8t0ug` FOREIGN KEY (`decided_by_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FK9p5hem55ooedan829v2927hwk` FOREIGN KEY (`proof_document_id`) REFERENCES `worker_documents` (`document_id`),
  CONSTRAINT `FKnlskk0wnt4ugdkdluyeu6y70d` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `worker_weekly_availability` (
  `schedule_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `day_of_week` enum('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY') NOT NULL,
  `end_time` time NOT NULL,
  `start_time` time NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `worker_profile_id` bigint(20) NOT NULL,
  PRIMARY KEY (`schedule_id`),
  KEY `idx_worker_weekly_day` (`worker_profile_id`,`day_of_week`),
  CONSTRAINT `FKkwu1gu3le2sdvnealmb7uqlx3` FOREIGN KEY (`worker_profile_id`) REFERENCES `worker_profiles` (`worker_profile_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

SET FOREIGN_KEY_CHECKS=1;

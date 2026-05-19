CREATE DATABASE IF NOT EXISTS lab16_mbti
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE lab16_mbti;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL COMMENT '用户名，唯一',
  email VARCHAR(100) NOT NULL COMMENT '邮箱，唯一',
  password_hash VARCHAR(255) DEFAULT NULL COMMENT '加密密码',
  role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT 'USER/ADMIN',
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/BANNED/DELETED',
  last_login_time DATETIME DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_username (username),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户账号表';

CREATE TABLE user_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  avatar_url VARCHAR(500) DEFAULT NULL,
  bio VARCHAR(300) DEFAULT NULL,
  current_mbti CHAR(4) DEFAULT NULL COMMENT '当前MBTI，如INFJ',
  current_mbti_variant CHAR(1) DEFAULT NULL COMMENT 'A/T，可为空',
  mbti_visible TINYINT NOT NULL DEFAULT 1,
  mbti_history_visible TINYINT NOT NULL DEFAULT 1,
  like_count INT NOT NULL DEFAULT 0,
  post_count INT NOT NULL DEFAULT 0,
  favorite_count INT NOT NULL DEFAULT 0,
  following_count INT NOT NULL DEFAULT 0,
  follower_count INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_profile_user_id (user_id),
  KEY idx_profile_mbti (current_mbti)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';

CREATE TABLE user_mbti_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  mbti CHAR(4) NOT NULL,
  variant CHAR(1) DEFAULT NULL COMMENT 'A/T，可为空',
  start_time DATETIME NOT NULL,
  end_time DATETIME DEFAULT NULL,
  visible TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_mbti_history_user (user_id),
  KEY idx_mbti_history_time (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户MBTI变更历史';

CREATE TABLE community (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  code VARCHAR(50) NOT NULL COMMENT '社区编码，如INFJ、INFP_ENFJ',
  type VARCHAR(30) NOT NULL COMMENT 'MBTI/COMBINATION/TOPIC',
  description TEXT DEFAULT NULL,
  cover_url VARCHAR(500) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  post_count INT NOT NULL DEFAULT 0,
  follow_count INT NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_community_code (code),
  KEY idx_community_type (type),
  KEY idx_community_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区表';

CREATE TABLE personality_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code CHAR(4) NOT NULL COMMENT 'INFJ、ENFP等',
  name_cn VARCHAR(50) NOT NULL,
  group_name VARCHAR(50) DEFAULT NULL COMMENT '分析家/外交家/守护者/探险家',
  summary VARCHAR(200) DEFAULT NULL,
  description TEXT DEFAULT NULL,
  strengths TEXT DEFAULT NULL,
  weaknesses TEXT DEFAULT NULL,
  social_style TEXT DEFAULT NULL,
  work_style TEXT DEFAULT NULL,
  relationship_style TEXT DEFAULT NULL,
  cover_url VARCHAR(500) DEFAULT NULL,
  community_id BIGINT DEFAULT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_personality_code (code),
  KEY idx_personality_group (group_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='16型人格介绍表';

CREATE TABLE personality_variant (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  personality_id BIGINT NOT NULL,
  variant CHAR(1) NOT NULL COMMENT 'A/T',
  code VARCHAR(10) NOT NULL COMMENT '如INFJ-A',
  summary VARCHAR(200) DEFAULT NULL,
  description TEXT DEFAULT NULL,
  pressure_style TEXT DEFAULT NULL,
  decision_style TEXT DEFAULT NULL,
  growth_advice TEXT DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_variant_code (code),
  UNIQUE KEY uk_variant_personality (personality_id, variant)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人格A/T细分介绍表';

CREATE TABLE post (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  community_id BIGINT NOT NULL,
  current_version_id BIGINT DEFAULT NULL,
  title VARCHAR(100) DEFAULT NULL,
  content TEXT DEFAULT NULL,
  cover_url VARCHAR(500) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PUBLISHED/HIDDEN/DELETED',
  view_count INT NOT NULL DEFAULT 0,
  like_count INT NOT NULL DEFAULT 0,
  favorite_count INT NOT NULL DEFAULT 0,
  comment_count INT NOT NULL DEFAULT 0,
  hot_score DECIMAL(12,2) NOT NULL DEFAULT 0,
  publish_time DATETIME DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_post_user (user_id),
  KEY idx_post_community_status (community_id, status),
  KEY idx_post_hot (hot_score),
  KEY idx_post_publish_time (publish_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子当前展示表';

CREATE TABLE post_version (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  post_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  community_id BIGINT NOT NULL,
  version_no INT NOT NULL DEFAULT 1,
  version_type VARCHAR(20) NOT NULL COMMENT 'CREATE/EDIT',
  title VARCHAR(100) NOT NULL,
  content TEXT DEFAULT NULL,
  audit_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  reject_reason VARCHAR(300) DEFAULT NULL,
  auditor_id BIGINT DEFAULT NULL,
  audit_time DATETIME DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_version_post (post_id),
  KEY idx_version_audit (audit_status),
  KEY idx_version_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子版本审核表';

CREATE TABLE post_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  version_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_post_image_version (version_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子图片表';

CREATE TABLE tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  use_count INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_tag_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='话题标签表';

CREATE TABLE post_tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  post_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_post_tag (post_id, tag_id),
  KEY idx_post_tag_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='当前帖子标签关系表';

CREATE TABLE post_version_tag (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  version_id BIGINT NOT NULL,
  tag_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_version_tag (version_id, tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子版本标签关系表';

CREATE TABLE comment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  post_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  parent_id BIGINT DEFAULT NULL,
  root_id BIGINT DEFAULT NULL,
  content VARCHAR(1000) NOT NULL,
  like_count INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/DELETED',
  deleted_by BIGINT DEFAULT NULL,
  delete_time DATETIME DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_comment_post (post_id, status),
  KEY idx_comment_parent (parent_id),
  KEY idx_comment_root (root_id),
  KEY idx_comment_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE like_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  target_type VARCHAR(20) NOT NULL COMMENT 'POST/COMMENT',
  target_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_like_target (user_id, target_type, target_id),
  KEY idx_like_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='点赞记录表';

CREATE TABLE favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  post_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_favorite_post (user_id, post_id),
  KEY idx_favorite_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE follow (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  follower_id BIGINT NOT NULL,
  following_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_follow (follower_id, following_id),
  KEY idx_following (following_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注表';

CREATE TABLE community_follow (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  community_id BIGINT NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_community_follow (user_id, community_id),
  KEY idx_community_follow_community (community_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区关注表';

CREATE TABLE report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  reporter_id BIGINT NOT NULL,
  target_type VARCHAR(20) NOT NULL COMMENT 'POST/COMMENT/USER',
  target_id BIGINT NOT NULL,
  reason_type VARCHAR(50) NOT NULL,
  reason_detail VARCHAR(300) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSED/REJECTED',
  handler_id BIGINT DEFAULT NULL,
  handle_result VARCHAR(300) DEFAULT NULL,
  handle_time DATETIME DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_report_status (status),
  KEY idx_report_target (target_type, target_id),
  KEY idx_report_reporter (reporter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

CREATE TABLE notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  type VARCHAR(30) NOT NULL COMMENT 'LIKE/COMMENT/FOLLOW/AUDIT/REPORT/SYSTEM',
  title VARCHAR(100) DEFAULT NULL,
  content VARCHAR(500) DEFAULT NULL,
  target_type VARCHAR(30) DEFAULT NULL,
  target_id BIGINT DEFAULT NULL,
  is_read TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_notification_user_read (user_id, is_read),
  KEY idx_notification_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

CREATE TABLE sensitive_word (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  word VARCHAR(100) NOT NULL,
  level VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sensitive_word (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

CREATE TABLE mbti_question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(300) NOT NULL,
  dimension VARCHAR(10) NOT NULL COMMENT 'EI/SN/TF/JP',
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_question_dimension (dimension),
  KEY idx_question_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MBTI测试题表';

CREATE TABLE mbti_option (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  question_id BIGINT NOT NULL,
  content VARCHAR(300) NOT NULL,
  direction CHAR(1) NOT NULL COMMENT 'E/I/S/N/T/F/J/P',
  score INT NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_option_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MBTI测试选项表';

CREATE TABLE mbti_test_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT DEFAULT NULL,
  result_mbti CHAR(4) NOT NULL,
  e_score INT NOT NULL DEFAULT 0,
  i_score INT NOT NULL DEFAULT 0,
  s_score INT NOT NULL DEFAULT 0,
  n_score INT NOT NULL DEFAULT 0,
  t_score INT NOT NULL DEFAULT 0,
  f_score INT NOT NULL DEFAULT 0,
  j_score INT NOT NULL DEFAULT 0,
  p_score INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_test_user (user_id),
  KEY idx_test_result (result_mbti)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MBTI测试记录表';

CREATE TABLE mbti_test_answer (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  record_id BIGINT NOT NULL,
  question_id BIGINT NOT NULL,
  option_id BIGINT NOT NULL,
  direction CHAR(1) NOT NULL,
  score INT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_answer_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MBTI测试答题记录表';

CREATE TABLE ai_conversation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(100) DEFAULT NULL,
  mbti_used CHAR(4) DEFAULT NULL,
  model_name VARCHAR(50) NOT NULL DEFAULT 'minimax',
  status VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_ai_conversation_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';

CREATE TABLE ai_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  conversation_id BIGINT NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT 'USER/ASSISTANT/SYSTEM',
  content TEXT NOT NULL,
  token_count INT DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_ai_message_conversation (conversation_id),
  KEY idx_ai_message_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息表';

CREATE TABLE admin_audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  admin_id BIGINT NOT NULL,
  action_type VARCHAR(50) NOT NULL,
  target_type VARCHAR(50) DEFAULT NULL,
  target_id BIGINT DEFAULT NULL,
  detail TEXT DEFAULT NULL,
  ip VARCHAR(64) DEFAULT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_admin_log_admin (admin_id),
  KEY idx_admin_log_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台操作日志表';

INSERT INTO community (name, code, type, description, sort_order) VALUES
('INTJ社区', 'INTJ', 'MBTI', '建筑师人格社区', 1),
('INTP社区', 'INTP', 'MBTI', '逻辑学家人格社区', 2),
('ENTJ社区', 'ENTJ', 'MBTI', '指挥官人格社区', 3),
('ENTP社区', 'ENTP', 'MBTI', '辩论家人格社区', 4),
('INFJ社区', 'INFJ', 'MBTI', '提倡者人格社区', 5),
('INFP社区', 'INFP', 'MBTI', '调停者人格社区', 6),
('ENFJ社区', 'ENFJ', 'MBTI', '主人公人格社区', 7),
('ENFP社区', 'ENFP', 'MBTI', '竞选者人格社区', 8),
('ISTJ社区', 'ISTJ', 'MBTI', '物流师人格社区', 9),
('ISFJ社区', 'ISFJ', 'MBTI', '守卫者人格社区', 10),
('ESTJ社区', 'ESTJ', 'MBTI', '总经理人格社区', 11),
('ESFJ社区', 'ESFJ', 'MBTI', '执政官人格社区', 12),
('ISTP社区', 'ISTP', 'MBTI', '鉴赏家人格社区', 13),
('ISFP社区', 'ISFP', 'MBTI', '探险家人格社区', 14),
('ESTP社区', 'ESTP', 'MBTI', '企业家人格社区', 15),
('ESFP社区', 'ESFP', 'MBTI', '表演者人格社区', 16);

INSERT INTO personality_type (code, name_cn, group_name, summary, community_id, sort_order) VALUES
('INTJ', '建筑师', '分析家', '独立、理性、重视长期规划。', 1, 1),
('INTP', '逻辑学家', '分析家', '好奇、抽象、喜欢理解系统。', 2, 2),
('ENTJ', '指挥官', '分析家', '果断、有目标感，擅长组织资源。', 3, 3),
('ENTP', '辩论家', '分析家', '灵活、创新，喜欢探索不同观点。', 4, 4),
('INFJ', '提倡者', '外交家', '安静而坚定，关注意义与他人感受。', 5, 5),
('INFP', '调停者', '外交家', '理想主义、共情，重视真实表达。', 6, 6),
('ENFJ', '主人公', '外交家', '热情、有感染力，关注他人成长。', 7, 7),
('ENFP', '竞选者', '外交家', '开放、热情，喜欢可能性与新鲜感。', 8, 8),
('ISTJ', '物流师', '守护者', '可靠、务实，重视规则与责任。', 9, 9),
('ISFJ', '守卫者', '守护者', '温和、细致，重视照顾与稳定。', 10, 10),
('ESTJ', '总经理', '守护者', '直接、高效，擅长管理事务。', 11, 11),
('ESFJ', '执政官', '守护者', '亲和、负责，重视关系与秩序。', 12, 12),
('ISTP', '鉴赏家', '探险家', '冷静、动手能力强，喜欢解决现实问题。', 13, 13),
('ISFP', '探险家', '探险家', '柔和、审美敏感，重视自由体验。', 14, 14),
('ESTP', '企业家', '探险家', '行动快、现实感强，喜欢即时挑战。', 15, 15),
('ESFP', '表演者', '探险家', '活泼、外向，擅长营造氛围。', 16, 16);

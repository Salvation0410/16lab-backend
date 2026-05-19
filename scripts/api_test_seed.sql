USE lab16_mbti;

INSERT INTO users (id, username, email, password_hash, role, status, create_time, update_time)
VALUES
(999001, 'admin_user', 'admin@example.com', '$2a$10$nfojwxiDoeFnCnvPqEOeZuInH5D0GHDHQdlhPkDjxOCSWkgHGEyni', 'ADMIN', 'NORMAL', NOW(), NOW()),
(999002, 'tester_user', 'tester@example.com', '$2a$10$nfojwxiDoeFnCnvPqEOeZuInH5D0GHDHQdlhPkDjxOCSWkgHGEyni', 'USER', 'NORMAL', NOW(), NOW())
ON DUPLICATE KEY UPDATE username = VALUES(username), email = VALUES(email), role = VALUES(role), status = VALUES(status);

INSERT INTO user_profile (user_id, nickname, avatar_url, bio, current_mbti, current_mbti_variant, mbti_visible, mbti_history_visible, like_count, post_count, favorite_count, following_count, follower_count, create_time, update_time)
VALUES
(999001, '管理员', NULL, '测试管理员', 'INTJ', 'A', 1, 1, 0, 0, 0, 0, 0, NOW(), NOW()),
(999002, '测试用户', NULL, '自动化测试账号', NULL, NULL, 1, 1, 0, 0, 0, 0, 0, NOW(), NOW())
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname), bio = VALUES(bio);

DELETE FROM mbti_option;
DELETE FROM mbti_question;

INSERT INTO mbti_question (id, title, dimension, sort_order, status, create_time, update_time) VALUES
(1, '你更倾向于通过哪种方式恢复精力？', 'EI', 1, 'ENABLED', NOW(), NOW()),
(2, '在社交场合中，你通常更像哪种状态？', 'EI', 2, 'ENABLED', NOW(), NOW()),
(3, '面对新的社交圈时，你更愿意？', 'EI', 3, 'ENABLED', NOW(), NOW()),
(4, '你更喜欢哪种信息输入方式？', 'SN', 4, 'ENABLED', NOW(), NOW()),
(5, '做决定时你更关注？', 'SN', 5, 'ENABLED', NOW(), NOW()),
(6, '你看待问题时更偏向？', 'SN', 6, 'ENABLED', NOW(), NOW()),
(7, '做判断时你更在意？', 'TF', 7, 'ENABLED', NOW(), NOW()),
(8, '朋友遇到问题时，你更容易先考虑？', 'TF', 8, 'ENABLED', NOW(), NOW()),
(9, '争论中你更倾向于？', 'TF', 9, 'ENABLED', NOW(), NOW()),
(10, '计划安排上你更喜欢？', 'JP', 10, 'ENABLED', NOW(), NOW()),
(11, '面对出行安排，你更倾向？', 'JP', 11, 'ENABLED', NOW(), NOW()),
(12, '完成任务时你更常见的状态是？', 'JP', 12, 'ENABLED', NOW(), NOW()),
(13, '你处理日常任务更喜欢？', 'EI', 13, 'ENABLED', NOW(), NOW()),
(14, '你获取灵感时更关注？', 'SN', 14, 'ENABLED', NOW(), NOW()),
(15, '评估观点时你更注重？', 'TF', 15, 'ENABLED', NOW(), NOW()),
(16, '时间安排上你更偏向？', 'JP', 16, 'ENABLED', NOW(), NOW()),
(17, '独处时你更常做什么？', 'EI', 17, 'ENABLED', NOW(), NOW()),
(18, '面对新计划你更希望？', 'SN', 18, 'ENABLED', NOW(), NOW());

INSERT INTO mbti_option (question_id, content, direction, score, sort_order) VALUES
(1, '独处放松', 'I', 2, 1), (1, '和别人交流', 'E', 2, 2),
(2, '先观察再参与', 'I', 2, 1), (2, '主动参与互动', 'E', 2, 2),
(3, '先熟悉环境', 'I', 2, 1), (3, '很快进入状态', 'E', 2, 2),
(4, '具体事实', 'S', 2, 1), (4, '抽象可能性', 'N', 2, 2),
(5, '现实可验证的细节', 'S', 2, 1), (5, '趋势和联想', 'N', 2, 2),
(6, '已发生的经验', 'S', 2, 1), (6, '未来可能的变化', 'N', 2, 2),
(7, '逻辑分析', 'T', 2, 1), (7, '人际感受', 'F', 2, 2),
(8, '公平和原则', 'T', 2, 1), (8, '共情和安慰', 'F', 2, 2),
(9, '直接指出问题', 'T', 2, 1), (9, '尽量照顾情绪', 'F', 2, 2),
(10, '提前规划', 'J', 2, 1), (10, '保持灵活', 'P', 2, 2),
(11, '行程明确', 'J', 2, 1), (11, '看情况调整', 'P', 2, 2),
(12, '完成后再放松', 'J', 2, 1), (12, '先感受再安排', 'P', 2, 2),
(13, '安静独立处理', 'I', 2, 1), (13, '边做边交流', 'E', 2, 2),
(14, '具体经验', 'S', 2, 1), (14, '新的可能', 'N', 2, 2),
(15, '客观标准', 'T', 2, 1), (15, '人情与氛围', 'F', 2, 2),
(16, '列好清单', 'J', 2, 1), (16, '随时调整', 'P', 2, 2),
(17, '自己安静活动', 'I', 2, 1), (17, '找人聊天', 'E', 2, 2),
(18, '明确下一步', 'J', 2, 1), (18, '先看看变化', 'P', 2, 2);

INSERT INTO personality_variant (personality_id, variant, code, summary, description, pressure_style, decision_style, growth_advice, status, create_time, update_time)
SELECT id, 'A', CONCAT(code, '-A'), CONCAT(name_cn, '（A型）'), 'A型更偏自信和外向一点。', '压力下更容易表现出坚持与推进。', '倾向快速拍板。', '在保持效率的同时也给自己留一点缓冲。', 'ENABLED', NOW(), NOW()
FROM personality_type
ON DUPLICATE KEY UPDATE code = VALUES(code);

INSERT INTO personality_variant (personality_id, variant, code, summary, description, pressure_style, decision_style, growth_advice, status, create_time, update_time)
SELECT id, 'T', CONCAT(code, '-T'), CONCAT(name_cn, '（T型）'), 'T型更偏谨慎和反思一点。', '压力下更容易自我怀疑和反复检查。', '倾向多想一层。', '可以在分析之外增加一点行动节奏。', 'ENABLED', NOW(), NOW()
FROM personality_type
ON DUPLICATE KEY UPDATE code = VALUES(code);

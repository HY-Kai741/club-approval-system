INSERT INTO sys_role (role_code, role_name, remark, status) VALUES
('ADMIN', '系统管理员', '负责用户、角色与菜单权限', 1),
('CLUB_ADMIN', '社团管理员', '负责社团资料与成员维护', 1),
('STUDENT', '学生', '提交活动申请并查看进度', 1),
('CLUB_LEADER', '社团负责人', '负责本社团活动初审', 1),
('ADVISOR', '指导教师', '负责活动终审', 1),
('EDITOR', '宣传与档案管理员', '负责公告与文件归档', 1);

INSERT INTO sys_user (username, password_hash, real_name, student_no, phone, email, status) VALUES
('admin', 'pbkdf2$120000$GZ1Do6RmWM3YtAx/YIjo8A==$Ut9PxUVWXIPY5OJjtTFNwrtEpqin6LjMuON2OuXZdzY=', '成员A', NULL, '13800000001', 'memberA@campus.edu.cn', 1),
('clubadmin', 'pbkdf2$120000$TvFtisN6RUR6cGxBkPQ20g==$oinFtGfOn2pMbv0j3F3iquGWxIiRboXWxj+Q0vSNIUc=', '成员B', NULL, '13800000002', 'memberB@campus.edu.cn', 1),
('student01', 'pbkdf2$120000$c6roPJ9zpXA2PbXq333qeQ==$IlxrJup34VQ/qXWlVbzJelhwxIb9RlniGn9IE/554h0=', '成员C', '20250001', '13800000003', 'memberC@campus.edu.cn', 1),
('leader01', 'pbkdf2$120000$iR0Yn6IyJyxQOFV1GFGehg==$WXB0owMNvDDZmrw9QoWV7SZFLfsDeWdMwsL90UuNzq8=', '成员D', '20250002', '13800000004', 'memberD@campus.edu.cn', 1),
('advisor01', 'pbkdf2$120000$jYBE1w6J9serZmfoSE9fCA==$u0x7J7xdg1Ow9X4yGhnePf4Ww3qgCEy9TqCdY6FqwZM=', '成员E', NULL, '13800000005', 'memberE@campus.edu.cn', 1),
('editor01', 'pbkdf2$120000$rz8lWeK66CYYJGKU+fZwrA==$+zGUwIOKFcJ3sxhhOnsfwYKUjAcqhN+bGDlsg1CM1WI=', '成员F', NULL, '13800000006', 'memberF@campus.edu.cn', 1),
('leader02', 'pbkdf2$120000$bPmkavDe9dnoZu2nFbpQiQ==$mMZEfr8mMebwxhxkzPWUMuozFxEB4Hl0H9MvO3Fv3FM=', '吉他社负责人', '20250007', '13800000007', 'leader02@campus.edu.cn', 1),
('leader03', 'pbkdf2$120000$bN0FI9nioDGO6JER/IY1eg==$VtTpMwXylvhzxVR0aKJoxnlWA1xOyeJMCljtciIhmGM=', '志愿社负责人', '20250008', '13800000008', 'leader03@campus.edu.cn', 1);

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'ADMIN' WHERE u.username = 'admin';
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'CLUB_ADMIN' WHERE u.username = 'clubadmin';
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'STUDENT' WHERE u.username = 'student01';
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'CLUB_LEADER' WHERE u.username IN ('leader01', 'leader02', 'leader03');
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'ADVISOR' WHERE u.username = 'advisor01';
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u JOIN sys_role r ON r.role_code = 'EDITOR' WHERE u.username = 'editor01';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no) VALUES
(NULL, '工作台', '/dashboard', 'dashboard:view', 'M', 10),
(NULL, '系统管理', '/system', NULL, 'M', 90),
(NULL, '社团管理', '/clubs', 'club:list', 'M', 20),
(NULL, '活动申请', '/applications', 'application:list', 'M', 30),
(NULL, '审批中心', '/approvals', 'approval:list', 'M', 40),
(NULL, '活动档案', '/activities', 'activity:list', 'M', 50),
(NULL, '数据驾驶舱', '/stats', 'stats:view', 'M', 60),
(NULL, '公告通知', '/notices', 'notice:list', 'M', 70),
(NULL, '文件中心', '/files', 'file:list', 'M', 75),
(NULL, '个人中心', '/profile', 'profile:view', 'M', 100);

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '用户管理', '/system/users', 'system:user:list', 'M', 10 FROM sys_menu WHERE path = '/system';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '角色管理', '/system/roles', 'system:role:list', 'M', 20 FROM sys_menu WHERE path = '/system';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '菜单权限', '/system/menus', 'system:menu:list', 'M', 30 FROM sys_menu WHERE path = '/system';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '新增用户', NULL, 'system:user:add', 'B', 1 FROM sys_menu WHERE path = '/system/users';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑用户', NULL, 'system:user:edit', 'B', 2 FROM sys_menu WHERE path = '/system/users';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除用户', NULL, 'system:user:delete', 'B', 3 FROM sys_menu WHERE path = '/system/users';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '启停用户', NULL, 'system:user:status', 'B', 4 FROM sys_menu WHERE path = '/system/users';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '分配角色', NULL, 'system:user:assign', 'B', 5 FROM sys_menu WHERE path = '/system/users';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '新增角色', NULL, 'system:role:add', 'B', 1 FROM sys_menu WHERE path = '/system/roles';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑角色', NULL, 'system:role:edit', 'B', 2 FROM sys_menu WHERE path = '/system/roles';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除角色', NULL, 'system:role:delete', 'B', 3 FROM sys_menu WHERE path = '/system/roles';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '分配权限', NULL, 'system:role:assign', 'B', 4 FROM sys_menu WHERE path = '/system/roles';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '新增社团', NULL, 'club:add', 'B', 1 FROM sys_menu WHERE path = '/clubs';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑社团', NULL, 'club:edit', 'B', 2 FROM sys_menu WHERE path = '/clubs';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除社团', NULL, 'club:delete', 'B', 3 FROM sys_menu WHERE path = '/clubs';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '成员维护', NULL, 'club:member', 'B', 4 FROM sys_menu WHERE path = '/clubs';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '新增申请', NULL, 'application:add', 'B', 1 FROM sys_menu WHERE path = '/applications';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑申请', NULL, 'application:edit', 'B', 2 FROM sys_menu WHERE path = '/applications';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除申请', NULL, 'application:delete', 'B', 3 FROM sys_menu WHERE path = '/applications';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '提交申请', NULL, 'application:submit', 'B', 4 FROM sys_menu WHERE path = '/applications';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '撤回申请', NULL, 'application:cancel', 'B', 5 FROM sys_menu WHERE path = '/applications';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '审批操作', NULL, 'approval:review', 'B', 1 FROM sys_menu WHERE path = '/approvals';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '维护活动档案', NULL, 'activity:edit', 'B', 1 FROM sys_menu WHERE path = '/activities';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '新增公告', NULL, 'notice:add', 'B', 1 FROM sys_menu WHERE path = '/notices';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑公告', NULL, 'notice:edit', 'B', 2 FROM sys_menu WHERE path = '/notices';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除公告', NULL, 'notice:delete', 'B', 3 FROM sys_menu WHERE path = '/notices';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '发布公告', NULL, 'notice:publish', 'B', 4 FROM sys_menu WHERE path = '/notices';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '上传文件', NULL, 'file:upload', 'B', 1 FROM sys_menu WHERE path = '/files';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '下载文件', NULL, 'file:download', 'B', 2 FROM sys_menu WHERE path = '/files';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '删除文件', NULL, 'file:delete', 'B', 3 FROM sys_menu WHERE path = '/files';

INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '编辑资料', NULL, 'profile:edit', 'B', 1 FROM sys_menu WHERE path = '/profile';
INSERT INTO sys_menu (parent_id, menu_name, path, permission, menu_type, sort_no)
SELECT id, '修改密码', NULL, 'profile:password', 'B', 2 FROM sys_menu WHERE path = '/profile';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r CROSS JOIN sys_menu m WHERE r.role_code = 'ADMIN';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r JOIN sys_menu m ON m.permission IN (
'dashboard:view', 'club:list', 'club:add', 'club:edit', 'club:delete', 'club:member',
'notice:list', 'file:list', 'file:upload', 'file:download', 'file:delete',
'profile:view', 'profile:edit', 'profile:password'
) WHERE r.role_code = 'CLUB_ADMIN';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r JOIN sys_menu m ON m.permission IN (
'dashboard:view', 'club:list', 'application:list', 'application:add', 'application:edit',
'application:delete', 'application:submit', 'application:cancel', 'notice:list',
'file:list', 'file:upload', 'file:download', 'profile:view', 'profile:edit', 'profile:password'
) WHERE r.role_code = 'STUDENT';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r JOIN sys_menu m ON m.permission IN (
'dashboard:view', 'club:list', 'approval:list', 'approval:review', 'activity:list',
'activity:edit', 'stats:view', 'notice:list', 'file:list', 'file:download',
'profile:view', 'profile:edit', 'profile:password'
) WHERE r.role_code = 'CLUB_LEADER';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r JOIN sys_menu m ON m.permission IN (
'dashboard:view', 'approval:list', 'approval:review', 'activity:list', 'activity:edit',
'stats:view', 'notice:list', 'file:list', 'file:download', 'profile:view',
'profile:edit', 'profile:password'
) WHERE r.role_code = 'ADVISOR';

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.id, m.id FROM sys_role r JOIN sys_menu m ON m.permission IN (
'dashboard:view', 'stats:view', 'notice:list', 'notice:add', 'notice:edit', 'notice:delete',
'notice:publish', 'file:list', 'file:upload', 'file:download', 'file:delete',
'profile:view', 'profile:edit', 'profile:password'
) WHERE r.role_code = 'EDITOR';

INSERT INTO activity_type (type_name, description, status) VALUES
('文体活动', '晚会、比赛、演出等', 1),
('学术讲座', '讲座、沙龙、分享会等', 1),
('志愿服务', '公益与社区服务活动', 1),
('社会实践', '调研、参观与实践活动', 1);

INSERT INTO club (club_code, name, category, description, leader_id, advisor_id, status) VALUES
('C001', '光影摄影协会', '文化艺术', '记录校园生活，开展摄影教学与外拍活动。', 
 (SELECT id FROM sys_user WHERE username = 'leader01'),
 (SELECT id FROM sys_user WHERE username = 'advisor01'), 1),
('C002', '青弦吉他社', '文化艺术', '组织校园音乐分享、弹唱夜与乐器交流。',
 (SELECT id FROM sys_user WHERE username = 'leader02'),
 (SELECT id FROM sys_user WHERE username = 'advisor01'), 1),
('C003', '青年志愿者协会', '志愿公益', '面向校园与社区开展常态化志愿服务。',
 (SELECT id FROM sys_user WHERE username = 'leader03'),
 (SELECT id FROM sys_user WHERE username = 'advisor01'), 1);

INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-01 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'student01' WHERE c.club_code = 'C001';
INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-02 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'student01' WHERE c.club_code = 'C002';
INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-03 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'student01' WHERE c.club_code = 'C003';
INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-04 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'leader01' WHERE c.club_code = 'C001';
INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-05 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'leader02' WHERE c.club_code = 'C002';
INSERT INTO club_member (club_id, user_id, joined_at, status)
SELECT c.id, u.id, '2026-09-06 09:00:00', 1 FROM club c JOIN sys_user u ON u.username = 'leader03' WHERE c.club_code = 'C003';

INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20260908001', '新生摄影入门工作坊',
 (SELECT id FROM club WHERE club_code = 'C001'),
 (SELECT id FROM activity_type WHERE type_name = '学术讲座'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '博学楼 A204', '2026-09-12 14:00:00', '2026-09-12 17:00:00', 40, 260.00,
 '面向新生的相机基础操作与校园主题拍摄练习。', 'APPROVED', '2026-09-08 10:20:00', '2026-09-08 10:10:00', '2026-09-09 09:00:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20260918001', '校园旧物交换市集',
 (SELECT id FROM club WHERE club_code = 'C003'),
 (SELECT id FROM activity_type WHERE type_name = '志愿服务'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '中心广场', '2026-09-25 09:00:00', '2026-09-25 17:00:00', 120, 800.00,
 '组织闲置物品交换，倡导绿色校园生活方式。', 'REJECTED', '2026-09-18 13:10:00', '2026-09-18 13:00:00', '2026-09-19 10:00:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261020001', '秋日校园志愿清洁行动',
 (SELECT id FROM club WHERE club_code = 'C003'),
 (SELECT id FROM activity_type WHERE type_name = '志愿服务'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '校园东区', '2026-10-24 08:30:00', '2026-10-24 11:30:00', 60, 360.00,
 '分组清理校园公共区域并开展垃圾分类宣传。', 'APPROVED', '2026-10-20 15:30:00', '2026-10-20 15:20:00', '2026-10-21 16:00:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261101001', '十一月校园音乐分享夜',
 (SELECT id FROM club WHERE club_code = 'C002'),
 (SELECT id FROM activity_type WHERE type_name = '文体活动'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '大学生活动中心 301', '2026-11-08 19:00:00', '2026-11-08 21:00:00', 150, 680.00,
 '社团成员弹唱展示与现场音乐互动。', 'APPROVED', '2026-11-01 11:00:00', '2026-11-01 10:40:00', '2026-11-02 09:30:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261128001', '冬日校园摄影漫步',
 (SELECT id FROM club WHERE club_code = 'C001'),
 (SELECT id FROM activity_type WHERE type_name = '文体活动'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '校园北门集合', '2026-12-06 15:00:00', '2026-12-06 17:30:00', 35, 200.00,
 '沿校园经典景观路线进行主题拍摄与作品交流。', 'PENDING_LEADER', '2026-11-28 09:30:00', '2026-11-28 09:20:00', '2026-11-28 09:30:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261129001', '吉他社年度草坪音乐会',
 (SELECT id FROM club WHERE club_code = 'C002'),
 (SELECT id FROM activity_type WHERE type_name = '文体活动'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '东区草坪', '2026-12-12 18:30:00', '2026-12-12 20:30:00', 220, 1200.00,
 '以乐队与个人弹唱形式开展年度社团展演。', 'PENDING_ADVISOR', '2026-11-29 14:20:00', '2026-11-29 14:10:00', '2026-11-30 10:00:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261201001', '社区儿童阅读陪伴计划',
 (SELECT id FROM club WHERE club_code = 'C003'),
 (SELECT id FROM activity_type WHERE type_name = '社会实践'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '青禾社区服务中心', '2026-12-20 14:00:00', '2026-12-20 17:00:00', 30, 450.00,
 '为社区儿童提供阅读陪伴和趣味手工活动。', 'PENDING_LEADER', '2026-12-01 16:10:00', '2026-12-01 16:00:00', '2026-12-01 16:10:00';
INSERT INTO activity_application
(application_no, title, club_id, type_id, applicant_id, location, start_time, end_time, expected_people, budget, content, status, submitted_at, created_at, updated_at)
SELECT 'APP20261202001', '摄影协会期末作品展',
 (SELECT id FROM club WHERE club_code = 'C001'),
 (SELECT id FROM activity_type WHERE type_name = '文体活动'),
 (SELECT id FROM sys_user WHERE username = 'student01'),
 '图书馆一层展厅', '2027-01-05 09:00:00', '2027-01-08 17:00:00', 300, 1500.00,
 '集中展示社团学期优秀摄影作品。', 'DRAFT', NULL, '2026-12-02 09:00:00', '2026-12-02 09:00:00';

INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'LEADER', 'APPROVED', '活动主题明确，同意提交终审。', '2026-09-09 09:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'leader01' WHERE a.application_no = 'APP20260908001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'ADVISOR', 'APPROVED', '方案完整，经费安排合理。', '2026-09-09 16:20:00'
FROM activity_application a JOIN sys_user u ON u.username = 'advisor01' WHERE a.application_no = 'APP20260908001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'LEADER', 'REJECTED', '预算说明不充分，请补充物资清单。', '2026-09-19 10:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'leader03' WHERE a.application_no = 'APP20260918001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'LEADER', 'APPROVED', '同意，请做好安全提示。', '2026-10-21 10:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'leader03' WHERE a.application_no = 'APP20261020001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'ADVISOR', 'APPROVED', '同意开展。', '2026-10-21 16:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'advisor01' WHERE a.application_no = 'APP20261020001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'LEADER', 'APPROVED', '节目内容健康，同意。', '2026-11-02 09:30:00'
FROM activity_application a JOIN sys_user u ON u.username = 'leader02' WHERE a.application_no = 'APP20261101001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'ADVISOR', 'APPROVED', '注意控制现场音量与散场秩序。', '2026-11-02 14:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'advisor01' WHERE a.application_no = 'APP20261101001';
INSERT INTO approval_record (application_id, approver_id, stage, decision, comment, created_at)
SELECT a.id, u.id, 'LEADER', 'APPROVED', '活动流程清晰，同意提交终审。', '2026-11-30 10:00:00'
FROM activity_application a JOIN sys_user u ON u.username = 'leader02' WHERE a.application_no = 'APP20261129001';

INSERT INTO activity_record (application_id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at)
SELECT id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at FROM (
 SELECT a.id, '新生摄影入门工作坊' AS activity_name, '2026-09-12 14:00:00' AS actual_start_time,
        '2026-09-12 17:00:00' AS actual_end_time, '完成相机基础教学与校园实拍，收集作品 36 份。' AS summary,
        (SELECT id FROM sys_user WHERE username = 'advisor01') AS created_by, '2026-09-09 16:20:00' AS created_at
 FROM activity_application a WHERE a.application_no = 'APP20260908001'
) activity_source;
INSERT INTO activity_record (application_id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at)
SELECT id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at FROM (
 SELECT a.id, '秋日校园志愿清洁行动' AS activity_name, '2026-10-24 08:30:00' AS actual_start_time,
        '2026-10-24 11:30:00' AS actual_end_time, '完成东区公共区域清洁与垃圾分类宣传。' AS summary,
        (SELECT id FROM sys_user WHERE username = 'advisor01') AS created_by, '2026-10-21 16:00:00' AS created_at
 FROM activity_application a WHERE a.application_no = 'APP20261020001'
) activity_source;
INSERT INTO activity_record (application_id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at)
SELECT id, activity_name, actual_start_time, actual_end_time, summary, created_by, created_at FROM (
 SELECT a.id, '十一月校园音乐分享夜' AS activity_name, '2026-11-08 19:00:00' AS actual_start_time,
        '2026-11-08 21:00:00' AS actual_end_time, '现场参与约 160 人，完成 12 个节目演出。' AS summary,
        (SELECT id FROM sys_user WHERE username = 'advisor01') AS created_by, '2026-11-02 14:00:00' AS created_at
 FROM activity_application a WHERE a.application_no = 'APP20261101001'
) activity_source;

INSERT INTO notice (title, content, publisher_id, status, publish_time, created_at, updated_at)
VALUES
('十二月活动申报时间提醒', '请各社团于每周五 17:00 前提交下一周活动申请，逾期将顺延至下一审批周期。',
 (SELECT id FROM sys_user WHERE username = 'editor01'), 1, '2026-12-01 09:00:00', '2026-12-01 08:50:00', '2026-12-01 09:00:00'),
('活动场地使用规范', '室内活动结束后请恢复桌椅并关闭电源，室外活动需提前确认天气与安全预案。',
 (SELECT id FROM sys_user WHERE username = 'editor01'), 1, '2026-11-26 10:00:00', '2026-11-26 09:40:00', '2026-11-26 10:00:00'),
('关于活动总结归档的说明', '活动结束后三个工作日内，请将现场照片与活动总结上传至文件中心，关联对应活动档案。',
 (SELECT id FROM sys_user WHERE username = 'editor01'), 1, '2026-11-20 15:00:00', '2026-11-20 14:50:00', '2026-11-20 15:00:00'),
('新成员账号开通说明', '新成员账号由系统管理员统一创建，默认启用，首次登录后请及时修改密码。',
 (SELECT id FROM sys_user WHERE username = 'admin'), 0, NULL, '2026-11-18 11:00:00', '2026-11-18 11:00:00');

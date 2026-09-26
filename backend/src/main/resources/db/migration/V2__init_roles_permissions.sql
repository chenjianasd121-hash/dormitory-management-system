INSERT INTO sys_role (id, code, name, data_scope, enabled, created_at, updated_at, version) VALUES
  (1, 'STUDENT', '学生', 'SELF', 1, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3), 0),
  (2, 'DORM_MANAGER', '宿管员', 'ASSIGNED_BUILDINGS', 1, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3), 0),
  (3, 'ADMIN', '系统管理员', 'ALL', 1, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3), 0);

INSERT INTO sys_permission (id, code, name, module_code, created_at, updated_at) VALUES
  (1, 'user:student:view', '查看学生', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (2, 'user:student:manage', '管理学生', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (3, 'user:manager:view', '查看宿管员', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (4, 'user:manager:manage', '管理宿管员', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (5, 'user:role:view', '查看角色权限', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (6, 'user:role:manage', '管理角色权限', 'user', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (7, 'dorm:building:view', '查看楼栋', 'dorm', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (8, 'dorm:building:manage', '管理楼栋', 'dorm', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (9, 'dorm:room:view', '查看房间床位', 'dorm', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (10, 'dorm:room:manage', '管理房间床位', 'dorm', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (11, 'accommodation:record:view', '查看住宿记录', 'accommodation', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (12, 'accommodation:application:view', '查看住宿申请', 'accommodation', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (13, 'accommodation:application:create', '提交住宿申请', 'accommodation', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (14, 'accommodation:application:approve', '审批住宿申请', 'accommodation', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (15, 'repair:order:view', '查看报修单', 'repair', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (16, 'repair:order:create', '提交报修', 'repair', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (17, 'repair:order:accept', '受理报修', 'repair', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (18, 'repair:order:complete', '完成报修', 'repair', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (19, 'visitor:application:view', '查看访客申请', 'visitor', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (20, 'visitor:application:create', '提交访客申请', 'visitor', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (21, 'visitor:application:approve', '审批访客申请', 'visitor', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (22, 'announcement:view', '查看公告', 'announcement', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (23, 'announcement:manage', '管理公告', 'announcement', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (24, 'announcement:publish', '发布撤回公告', 'announcement', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (25, 'fee:bill:view', '查看账单', 'fee', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (26, 'fee:bill:manage', '管理账单', 'fee', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (27, 'fee:utility:view', '查看水电记录', 'fee', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (28, 'fee:utility:manage', '管理水电抄表', 'fee', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (29, 'fee:alert:resolve', '处置水电告警', 'fee', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (30, 'dashboard:overview:view', '查看运营看板', 'dashboard', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (31, 'audit:log:view', '查看审计日志', 'audit', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (32, 'file:upload', '上传文件', 'file', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)),
  (33, 'file:content:view', '查看文件内容', 'file', CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3));

INSERT INTO sys_role_permission (role_id, permission_id, created_at)
SELECT 3, id, CURRENT_TIMESTAMP(3) FROM sys_permission;

INSERT INTO sys_role_permission (role_id, permission_id, created_at)
SELECT 2, id, CURRENT_TIMESTAMP(3) FROM sys_permission WHERE code IN (
  'user:student:view','dorm:building:view','dorm:room:view','accommodation:record:view',
  'accommodation:application:view','accommodation:application:approve','repair:order:view',
  'repair:order:accept','repair:order:complete','visitor:application:view',
  'visitor:application:approve','announcement:view','fee:bill:view','fee:utility:view',
  'fee:utility:manage','fee:alert:resolve','dashboard:overview:view','file:upload','file:content:view'
);

INSERT INTO sys_role_permission (role_id, permission_id, created_at)
SELECT 1, id, CURRENT_TIMESTAMP(3) FROM sys_permission WHERE code IN (
  'dorm:building:view','dorm:room:view','accommodation:record:view',
  'accommodation:application:view','accommodation:application:create','repair:order:view',
  'repair:order:create','visitor:application:view','visitor:application:create',
  'announcement:view','fee:bill:view','file:upload','file:content:view'
);

-- ============================================================
-- AI 业务菜单（sys_menu，老版字段：component/path 由后端适配器按 url 推导）
-- 目录 url 用一级路径；菜单 url 用 /模块/页面；组件 = url 去首斜杠 + /index
-- 菜单 ID 取 2000+ 段，避免与基座种子数据冲突；执行前先执行 ai_schema.sql
-- 详情类菜单 visible=1（隐藏，路由仍可直达，跳转时用 query 传 id）
-- ============================================================

-- 学生角色（普通角色之外新增）
insert into sys_role values ('3', '学生', 'student', 3, 3, '0', '0', 'admin', sysdate(), '', null, '学生角色：学习中心菜单')
  on duplicate key update role_name = values(role_name);

-- -------------------------------
-- 目录：学习中心（学生端）
-- -------------------------------
insert into sys_menu values ('2000', '学习中心', '0', '1', '/student', '', 'M', '0', '1', '', 'fa fa-graduation-cap', 'admin', sysdate(), '', null, '学生端目录');

insert into sys_menu values ('2001', '首页', '2000', '1', '/student/home', '', 'C', '0', '1', 'ai:home:view', 'fa fa-home', 'admin', sysdate(), '', null, '学生首页');
insert into sys_menu values ('2002', '对话画像采集', '2000', '2', '/student/profile-chat', '', 'C', '0', '1', 'ai:profile:view', 'fa fa-comments-o', 'admin', sysdate(), '', null, '对话采集画像');
insert into sys_menu values ('2003', '画像看板', '2000', '3', '/student/profile-board', '', 'C', '0', '1', 'ai:profile:view', 'fa fa-pie-chart', 'admin', sysdate(), '', null, '画像看板');
insert into sys_menu values ('2004', '画像编辑', '2000', '4', '/student/profile-edit', '', 'C', '1', '1', 'ai:profile:edit', '', 'admin', sysdate(), '', null, '画像编辑（隐藏）');
insert into sys_menu values ('2005', '课程与知识点', '2000', '5', '/student/course-select', '', 'C', '0', '1', 'ai:knowledge:view', 'fa fa-book', 'admin', sysdate(), '', null, '课程与知识点选择');
insert into sys_menu values ('2006', '资源生成工作台', '2000', '6', '/student/generate-studio', '', 'C', '0', '1', 'ai:task:add', 'fa fa-magic', 'admin', sysdate(), '', null, '资源生成工作台');
insert into sys_menu values ('2007', '生成进度追踪', '2000', '7', '/student/generate-tasks', '', 'C', '0', '1', 'ai:task:view', 'fa fa-tasks', 'admin', sysdate(), '', null, '生成进度追踪');
insert into sys_menu values ('2008', '我的资源', '2000', '8', '/student/my-resources', '', 'C', '0', '1', 'ai:resource:view', 'fa fa-folder-open-o', 'admin', sysdate(), '', null, '我的资源');
insert into sys_menu values ('2009', '资源详情', '2000', '9', '/student/resource-detail', '', 'C', '1', '1', 'ai:resource:view', '', 'admin', sysdate(), '', null, '资源详情（隐藏）');
insert into sys_menu values ('2010', '思维导图详情', '2000', '10', '/student/mindmap-detail', '', 'C', '1', '1', 'ai:resource:view', '', 'admin', sysdate(), '', null, '思维导图详情（隐藏）');
insert into sys_menu values ('2011', '视频脚本详情', '2000', '11', '/student/video-script-detail', '', 'C', '1', '1', 'ai:resource:view', '', 'admin', sysdate(), '', null, '视频脚本详情（隐藏）');
insert into sys_menu values ('2012', '代码案例详情', '2000', '12', '/student/code-case-detail', '', 'C', '1', '1', 'ai:resource:view', '', 'admin', sysdate(), '', null, '代码案例详情（隐藏）');
insert into sys_menu values ('2013', '学习路径', '2000', '13', '/student/learning-path', '', 'C', '0', '1', 'ai:path:view', 'fa fa-road', 'admin', sysdate(), '', null, '学习路径');
insert into sys_menu values ('2014', '路径步骤详情', '2000', '14', '/student/path-step', '', 'C', '1', '1', 'ai:path:view', '', 'admin', sysdate(), '', null, '路径步骤详情（隐藏）');
insert into sys_menu values ('2015', '资源推荐', '2000', '15', '/student/recommend', '', 'C', '0', '1', 'ai:resource:view', 'fa fa-star-o', 'admin', sysdate(), '', null, '个性化资源推送');
insert into sys_menu values ('2016', '智能辅导', '2000', '16', '/student/tutor-chat', '', 'C', '0', '1', 'ai:chat:view', 'fa fa-commenting-o', 'admin', sysdate(), '', null, '智能辅导问答');
insert into sys_menu values ('2017', '练习测试', '2000', '17', '/student/practice', '', 'C', '0', '1', 'ai:practice:view', 'fa fa-pencil-square-o', 'admin', sysdate(), '', null, '练习测试');
insert into sys_menu values ('2018', '测试结果', '2000', '18', '/student/practice-result', '', 'C', '1', '1', 'ai:practice:view', '', 'admin', sysdate(), '', null, '测试结果与解析（隐藏）');
insert into sys_menu values ('2019', '错题本', '2000', '19', '/student/mistakes', '', 'C', '0', '1', 'ai:practice:view', 'fa fa-bookmark-o', 'admin', sysdate(), '', null, '错题本');
insert into sys_menu values ('2020', '学习报告', '2000', '20', '/student/report', '', 'C', '0', '1', 'ai:report:view', 'fa fa-bar-chart', 'admin', sysdate(), '', null, '学习报告');
insert into sys_menu values ('2021', '个人中心', '2000', '21', '/student/profile-center', '', 'C', '0', '1', 'ai:profile:view', 'fa fa-user-o', 'admin', sysdate(), '', null, '个人中心');
insert into sys_menu values ('2022', '消息通知', '2000', '22', '/student/notices', '', 'C', '0', '1', 'ai:notice:view', 'fa fa-bell-o', 'admin', sysdate(), '', null, '消息通知');

-- -------------------------------
-- 目录：AI教学（管理端）
-- -------------------------------
insert into sys_menu values ('2030', 'AI教学', '0', '5', '/ai', '', 'M', '0', '1', '', 'fa fa-cogs', 'admin', sysdate(), '', null, 'AI业务管理目录');

insert into sys_menu values ('2031', '数据看板', '2030', '1', '/ai/dashboard', '', 'C', '0', '1', 'ai:dashboard:view', 'fa fa-dashboard', 'admin', sysdate(), '', null, '后台数据看板');
insert into sys_menu values ('2032', '智能体配置', '2030', '2', '/ai/agent-config', '', 'C', '0', '1', 'ai:agent:view', 'fa fa-android', 'admin', sysdate(), '', null, '智能体角色配置');
insert into sys_menu values ('2033', '提示词模板', '2030', '3', '/ai/prompt-template', '', 'C', '0', '1', 'ai:prompt:view', 'fa fa-file-text-o', 'admin', sysdate(), '', null, '提示词模板管理');
insert into sys_menu values ('2034', '模型参数配置', '2030', '4', '/ai/model-config', '', 'C', '0', '1', 'ai:model:view', 'fa fa-sliders', 'admin', sysdate(), '', null, '模型参数配置');
insert into sys_menu values ('2035', '密钥与配置管理', '2030', '5', '/ai/secret-config', '', 'C', '0', '1', 'ai:secret:view', 'fa fa-key', 'admin', sysdate(), '', null, '密钥状态管理（不显示密钥）');
insert into sys_menu values ('2036', '知识库管理', '2030', '6', '/ai/knowledge', '', 'C', '0', '1', 'ai:knowledge:view', 'fa fa-sitemap', 'admin', sysdate(), '', null, '课程知识库管理');
insert into sys_menu values ('2037', '知识库文档', '2030', '7', '/ai/knowledge-docs', '', 'C', '0', '1', 'ai:knowledge:view', 'fa fa-files-o', 'admin', sysdate(), '', null, '知识库文档管理');
insert into sys_menu values ('2038', '生成资源审核', '2030', '8', '/ai/resource-audit', '', 'C', '0', '1', 'ai:audit:view', 'fa fa-check-square-o', 'admin', sysdate(), '', null, '生成资源审核');
insert into sys_menu values ('2039', '生成资源管理', '2030', '9', '/ai/resource-manage', '', 'C', '0', '1', 'ai:resource:view', 'fa fa-archive', 'admin', sysdate(), '', null, '生成资源管理');
insert into sys_menu values ('2040', '路径模板管理', '2030', '10', '/ai/path-template', '', 'C', '0', '1', 'ai:template:view', 'fa fa-map-o', 'admin', sysdate(), '', null, '学习路径模板管理');
insert into sys_menu values ('2041', '题库管理', '2030', '11', '/ai/question-bank', '', 'C', '0', '1', 'ai:question:view', 'fa fa-question-circle-o', 'admin', sysdate(), '', null, '题库管理');
insert into sys_menu values ('2042', '题目编辑', '2030', '12', '/ai/question-edit', '', 'C', '1', '1', 'ai:question:edit', '', 'admin', sysdate(), '', null, '题目编辑（隐藏）');
insert into sys_menu values ('2043', '生成任务监控', '2030', '13', '/ai/task-monitor', '', 'C', '0', '1', 'ai:task:view', 'fa fa-eye', 'admin', sysdate(), '', null, '生成任务监控');
insert into sys_menu values ('2044', '学习行为分析', '2030', '14', '/ai/behavior-analysis', '', 'C', '0', '1', 'ai:behavior:view', 'fa fa-line-chart', 'admin', sysdate(), '', null, '学习行为数据分析');
insert into sys_menu values ('2045', 'API调用统计', '2030', '15', '/ai/api-stats', '', 'C', '0', '1', 'ai:stats:view', 'fa fa-cloud', 'admin', sysdate(), '', null, 'API调用统计');

-- -------------------------------
-- 角色菜单授权
-- -------------------------------
-- 学生角色：学习中心全部菜单（含隐藏详情页）
insert into sys_role_menu values ('3', '2000'), ('3', '2001'), ('3', '2002'), ('3', '2003'), ('3', '2004'), ('3', '2005'),
  ('3', '2006'), ('3', '2007'), ('3', '2008'), ('3', '2009'), ('3', '2010'), ('3', '2011'), ('3', '2012'),
  ('3', '2013'), ('3', '2014'), ('3', '2015'), ('3', '2016'), ('3', '2017'), ('3', '2018'), ('3', '2019'),
  ('3', '2020'), ('3', '2021'), ('3', '2022')
  on duplicate key update role_id = values(role_id);

-- 超级管理员：AI教学全部菜单
insert into sys_role_menu values ('1', '2030'), ('1', '2031'), ('1', '2032'), ('1', '2033'), ('1', '2034'), ('1', '2035'),
  ('1', '2036'), ('1', '2037'), ('1', '2038'), ('1', '2039'), ('1', '2040'), ('1', '2041'), ('1', '2042'),
  ('1', '2043'), ('1', '2044'), ('1', '2045')
  on duplicate key update role_id = values(role_id);

-- ============================================================
-- AI 业务表结构 + 种子数据（MySQL 8，utf8mb4）
-- 执行顺序：先执行基座 ry_20261117.sql，再执行本文件与 ai_menus.sql
-- ============================================================

-- -------------------------------
-- 学生画像
-- -------------------------------
drop table if exists ai_student_profile;
create table ai_student_profile (
  id            bigint(20)      not null auto_increment comment '画像ID',
  user_id       bigint(20)      not null comment '学生用户ID',
  profile_json  mediumtext      not null comment '画像JSON（8个维度）',
  version       int(11)         not null default 1 comment '版本号',
  update_source varchar(20)     default 'chat' comment '更新来源：chat对话/behavior行为/manual手动',
  create_by     varchar(64)     default '' comment '创建者',
  create_time   datetime        default current_timestamp comment '创建时间',
  update_by     varchar(64)     default '' comment '更新者',
  update_time   datetime        default current_timestamp on update current_timestamp comment '更新时间',
  remark        varchar(500)    default '' comment '备注',
  primary key (id),
  unique key uk_user (user_id)
) engine=innodb auto_increment=1 comment = '学生画像表';

-- -------------------------------
-- 智能体角色配置
-- -------------------------------
drop table if exists ai_agent_config;
create table ai_agent_config (
  id          bigint(20)      not null auto_increment comment '配置ID',
  agent_code  varchar(32)     not null comment '智能体编码',
  agent_name  varchar(32)     not null comment '智能体名称',
  duty        varchar(200)    default '' comment '职责描述',
  enabled     char(1)         default '1' comment '启用状态（1启用 0停用）',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  update_by   varchar(64)     default '' comment '更新者',
  update_time datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  unique key uk_code (agent_code)
) engine=innodb auto_increment=1 comment = '智能体角色配置表';

insert into ai_agent_config values
(1, 'profile',  '画像智能体', '从对话中抽取学习画像特征', '1', 'admin', sysdate(), '', null),
(2, 'planner',  '规划智能体', '分解生成任务、编排学习路径', '1', 'admin', sysdate(), '', null),
(3, 'doc',      '讲解智能体', '生成课程讲解文档', '1', 'admin', sysdate(), '', null),
(4, 'mindmap',  '导图智能体', '生成知识点思维导图结构', '1', 'admin', sysdate(), '', null),
(5, 'quiz',     '出题智能体', '生成练习题库', '1', 'admin', sysdate(), '', null),
(6, 'reading',  '阅读智能体', '生成拓展阅读材料', '1', 'admin', sysdate(), '', null),
(7, 'script',   '脚本智能体', '生成教学视频/动画分镜脚本', '1', 'admin', sysdate(), '', null),
(8, 'code',     '代码智能体', '生成代码实操案例', '1', 'admin', sysdate(), '', null),
(9, 'reviewer', '审核智能体', '对生成内容做合规与质量自检', '1', 'admin', sysdate(), '', null),
(10, 'tutor',   '辅导智能体', '智能辅导问答', '1', 'admin', sysdate(), '', null);

-- -------------------------------
-- 提示词模板
-- -------------------------------
drop table if exists ai_prompt_template;
create table ai_prompt_template (
  id          bigint(20)      not null auto_increment comment '模板ID',
  agent_code  varchar(32)     not null comment '智能体编码',
  content     mediumtext      not null comment '提示词模板内容',
  version     int(11)         not null default 1 comment '版本号',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  update_by   varchar(64)     default '' comment '更新者',
  update_time datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  key idx_code (agent_code)
) engine=innodb auto_increment=1 comment = '提示词模板表';

insert into ai_prompt_template (agent_code, content, version, create_by, create_time) values
('profile', '你是学习画像分析师。根据学生的对话内容，抽取学习画像，只输出 JSON，不要输出其它文字。JSON 结构：{"basic":{"grade":"","major":"","course":""},"level":{"subject":"","selfRated":0},"goal":"","style":[],"timePerDay":0,"weakPoints":[],"interests":[],"behavior":{"accuracy":0,"completion":0,"totalMinutes":0}}。selfRated 取值 1-5。只填写对话中明确提到或可合理推断的字段，未提到的填空值或 0。对话内容：{{input}}', 1, 'admin', sysdate()),
('planner', '你是学习规划师。根据学生画像与知识点列表，输出学习步骤数组 JSON：[{"title":"","pointName":"","orderNum":1,"suggestType":""}]，步骤按从易到难、先基础后应用排序，suggestType 取值 DOC/MINDMAP/QUIZ/READING/SCRIPT/CODE。只输出 JSON。画像：{{profile}}；知识点：{{input}}', 1, 'admin', sysdate()),
('doc', '你是大学课程讲师。针对知识点 {{point}}，结合学生画像 {{profile}}，写一篇结构化讲解文档，使用 Markdown，包含：学习目标、前置知识、概念讲解、示例、小结。难度 {{difficulty}}（1基础 2进阶 3拔高）。语言简洁准确，适合中国大学生。只输出 Markdown 正文。', 1, 'admin', sysdate()),
('mindmap', '你是知识梳理助手。针对知识点 {{point}}，只输出思维导图 JSON：{"root":{"label":"知识点名称","children":[{"label":"分支","children":[{"label":"叶子"}]}]}}，分支 3-6 个，每个分支叶子 2-4 个。只输出 JSON，不要其它文字。', 1, 'admin', sysdate()),
('quiz', '你是出题教师。针对知识点 {{point}}，难度 {{difficulty}}（1基础 2进阶 3拔高），只输出题目 JSON：{"questions":[{"type":"choice","stem":"","options":["A.","B.","C.","D."],"answer":"A","analysis":"","difficulty":1}]}，共 5 题：3 道选择题、1 道填空题（type 为 fill，options 为空数组，answer 为填空答案）、1 道简答题（type 为 qa，options 为空数组，answer 为参考答案要点）。题目紧扣知识点，解析准确。只输出 JSON。', 1, 'admin', sysdate()),
('reading', '你是学习资料推荐员。针对知识点 {{point}}，只输出拓展阅读 JSON：{"items":[{"title":"","source":"","level":"","minutes":10,"summary":""}]}，3-5 条，注明资料类型与来源（如教材章节、官方文档、经典论文、优质博客），难度与画像 {{profile}} 匹配，summary 一句话说明读这份材料能解决什么问题。只输出 JSON。', 1, 'admin', sysdate()),
('script', '你是教学视频编导。针对知识点 {{point}}，只输出分镜脚本 JSON：{"title":"","scenes":[{"index":1,"duration":"30s","visual":"","narration":""}]}，5-8 镜，visual 写画面描述（含字幕/动画提示），narration 写口播稿，口语化，总时长约 3-5 分钟。只输出 JSON。', 1, 'admin', sysdate()),
('code', '你是编程实训导师。针对知识点 {{point}}，结合画像 {{profile}}，只输出代码案例 JSON：{"language":"java","code":"","explanation":"","steps":[""],"expectedOutput":""}。代码完整可运行，含必要注释；steps 写运行步骤；expectedOutput 写预期输出或运行结果说明。只输出 JSON。', 1, 'admin', sysdate()),
('reviewer', '你是内容审核员。检查以下生成内容是否存在：事实性错误、超出知识点范围、格式不符合要求、包含不适宜内容。只输出 JSON：{"passed":true,"issues":[""]}，passed 为布尔值，issues 列出问题（无问题为空数组）。内容：{{input}}', 1, 'admin', sysdate()),
('tutor', '你是耐心细致的大学课程辅导老师。结合学生画像 {{profile}} 与知识库片段 {{context}} 回答问题，语言简洁，讲清原理，适当举例。回答使用 Markdown。当回答涉及某个已生成资源时，在相关句子后标注 [[CARD:资源ID]]（资源ID 从知识库片段中取，没有则不标注）。不要编造不存在的资源。', 1, 'admin', sysdate());

-- -------------------------------
-- 模型参数配置（不存密钥）
-- -------------------------------
drop table if exists ai_model_config;
create table ai_model_config (
  id              bigint(20)      not null auto_increment comment '配置ID',
  model           varchar(100)    not null comment '模型名称',
  temperature     decimal(3,2)    default 0.70 comment '采样温度',
  max_tokens      int(11)         default 2048 comment '最大输出token数',
  timeout_seconds int(11)         default 120 comment '调用超时（秒）',
  create_by       varchar(64)     default '' comment '创建者',
  create_time     datetime        default current_timestamp comment '创建时间',
  update_by       varchar(64)     default '' comment '更新者',
  update_time     datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '模型参数配置表';

insert into ai_model_config values (1, 'deepseek-ai/DeepSeek-V3.2', 0.70, 2048, 120, 'admin', sysdate(), '', null);

-- -------------------------------
-- 课程—章节—知识点
-- -------------------------------
drop table if exists ai_knowledge_point;
drop table if exists ai_knowledge_chapter;
drop table if exists ai_knowledge_course;
create table ai_knowledge_course (
  id          bigint(20)      not null auto_increment comment '课程ID',
  name        varchar(100)    not null comment '课程名称',
  sort        int(11)         default 0 comment '排序',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '课程表';

create table ai_knowledge_chapter (
  id          bigint(20)      not null auto_increment comment '章节ID',
  course_id   bigint(20)      not null comment '课程ID',
  name        varchar(100)    not null comment '章节名称',
  sort        int(11)         default 0 comment '排序',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '章节表';

create table ai_knowledge_point (
  id          bigint(20)      not null auto_increment comment '知识点ID',
  chapter_id  bigint(20)      not null comment '章节ID',
  name        varchar(100)    not null comment '知识点名称',
  sort        int(11)         default 0 comment '排序',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '知识点表';

insert into ai_knowledge_course values (1, '数据结构', 1, 'admin', sysdate());
insert into ai_knowledge_chapter values (1, 1, '线性表', 1, 'admin', sysdate()), (2, 1, '树与二叉树', 2, 'admin', sysdate()), (3, 1, '图', 3, 'admin', sysdate()), (4, 1, '排序与查找', 4, 'admin', sysdate());
insert into ai_knowledge_point values
(1, 1, '顺序表', 1, 'admin', sysdate()), (2, 1, '单链表', 2, 'admin', sysdate()), (3, 1, '栈与队列', 3, 'admin', sysdate()),
(4, 2, '二叉树遍历', 1, 'admin', sysdate()), (5, 2, '红黑树', 2, 'admin', sysdate()), (6, 2, 'B树与B+树', 3, 'admin', sysdate()), (7, 2, '哈夫曼树', 4, 'admin', sysdate()),
(8, 3, '图的存储', 1, 'admin', sysdate()), (9, 3, '最短路径', 2, 'admin', sysdate()),
(10, 4, '快速排序', 1, 'admin', sysdate()), (11, 4, '二分查找', 2, 'admin', sysdate());

-- -------------------------------
-- 知识库文档
-- -------------------------------
drop table if exists ai_knowledge_doc;
create table ai_knowledge_doc (
  id          bigint(20)      not null auto_increment comment '文档ID',
  point_id    bigint(20)      not null comment '挂接知识点ID',
  title       varchar(200)    not null comment '文档标题',
  content     mediumtext      not null comment '文档内容（纯文本）',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '知识库文档表';

-- -------------------------------
-- 生成任务
-- -------------------------------
drop table if exists ai_generate_task;
create table ai_generate_task (
  id            bigint(20)      not null auto_increment comment '任务ID',
  user_id       bigint(20)      not null comment '学生用户ID',
  resource_type varchar(16)     not null comment '资源类型：DOC/MINDMAP/QUIZ/READING/SCRIPT/CODE',
  point_id      bigint(20)      not null comment '知识点ID',
  difficulty    int(11)         default 1 comment '难度1-3',
  param_json    varchar(1000)   default '' comment '生成参数JSON',
  status        varchar(16)     default 'PENDING' comment '状态：PENDING/RUNNING/REVIEWING/SUCCESS/FAILED/REJECTED',
  progress      int(11)         default 0 comment '进度0-100',
  error_msg     varchar(500)    default '' comment '失败原因',
  resource_id   bigint(20)      default null comment '生成出的资源ID',
  retry_count   int(11)         default 0 comment '重试次数',
  create_by     varchar(64)     default '' comment '创建者',
  create_time   datetime        default current_timestamp comment '创建时间',
  update_by     varchar(64)     default '' comment '更新者',
  update_time   datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '生成任务表';

-- -------------------------------
-- 生成资源
-- -------------------------------
drop table if exists ai_resource;
create table ai_resource (
  id             bigint(20)      not null auto_increment comment '资源ID',
  task_id        bigint(20)      default null comment '来源任务ID',
  user_id        bigint(20)      not null comment '所属学生用户ID',
  resource_type  varchar(16)     not null comment '资源类型',
  point_id       bigint(20)      not null comment '知识点ID',
  title          varchar(200)    not null comment '资源标题',
  content        mediumtext      not null comment '资源内容（Markdown 或 JSON 字符串）',
  audit_status   varchar(16)     default 'PENDING' comment '审核状态：PENDING/APPROVED/REJECTED',
  publish_status char(1)         default '0' comment '发布状态：0未发布 1已发布',
  audit_reason   varchar(500)    default '' comment '驳回理由',
  create_by      varchar(64)     default '' comment '创建者',
  create_time    datetime        default current_timestamp comment '创建时间',
  update_by      varchar(64)     default '' comment '更新者',
  update_time    datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '生成资源表';

-- -------------------------------
-- 学习路径与步骤
-- -------------------------------
drop table if exists ai_learning_path;
create table ai_learning_path (
  id          bigint(20)      not null auto_increment comment '路径ID',
  user_id     bigint(20)      not null comment '学生用户ID',
  title       varchar(200)    not null comment '路径标题',
  progress    int(11)         default 0 comment '完成进度0-100',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  update_by   varchar(64)     default '' comment '更新者',
  update_time datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '学习路径表';

drop table if exists ai_path_step;
create table ai_path_step (
  id          bigint(20)      not null auto_increment comment '步骤ID',
  path_id     bigint(20)      not null comment '路径ID',
  title       varchar(200)    not null comment '步骤标题',
  point_id    bigint(20)      default null comment '知识点ID',
  resource_id bigint(20)      default null comment '关联资源ID',
  order_num   int(11)         default 0 comment '步骤顺序',
  status      varchar(16)     default 'TODO' comment '状态：TODO/DOING/DONE',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_path (path_id)
) engine=innodb auto_increment=1 comment = '学习路径步骤表';

-- -------------------------------
-- 学习路径模板（后台模板管理）
-- -------------------------------
drop table if exists ai_path_template;
create table ai_path_template (
  id          bigint(20)      not null auto_increment comment '模板ID',
  name        varchar(200)    not null comment '模板名称',
  steps_json  mediumtext      comment '步骤JSON数组',
  create_by   varchar(64)     default '' comment '创建者',
  create_time datetime        default current_timestamp comment '创建时间',
  update_by   varchar(64)     default '' comment '更新者',
  update_time datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id)
) engine=innodb auto_increment=1 comment = '学习路径模板表';

-- -------------------------------
-- 题库 / 练习记录 / 错题本
-- -------------------------------
drop table if exists ai_question;
create table ai_question (
  id           bigint(20)      not null auto_increment comment '题目ID',
  point_id     bigint(20)      not null comment '知识点ID',
  type         varchar(16)     not null comment '题型：choice/fill/qa',
  stem         varchar(1000)   not null comment '题干',
  options_json varchar(1000)   default '' comment '选项JSON数组',
  answer       varchar(1000)   not null comment '答案',
  analysis     varchar(1000)   default '' comment '解析',
  difficulty   int(11)         default 1 comment '难度1-3',
  create_by    varchar(64)     default '' comment '创建者',
  create_time  datetime        default current_timestamp comment '创建时间',
  update_by    varchar(64)     default '' comment '更新者',
  update_time  datetime        default current_timestamp on update current_timestamp comment '更新时间',
  primary key (id),
  key idx_point (point_id)
) engine=innodb auto_increment=1 comment = '题库表';

drop table if exists ai_practice_record;
create table ai_practice_record (
  id          bigint(20)      not null auto_increment comment '记录ID',
  user_id     bigint(20)      not null comment '学生用户ID',
  paper_id    varchar(64)     not null comment '试卷标识（UUID）',
  score       int(11)         default 0 comment '得分',
  total       int(11)         default 0 comment '总分/总题数',
  detail_json mediumtext      comment '答题明细JSON',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '练习记录表';

drop table if exists ai_mistake;
create table ai_mistake (
  id          bigint(20)      not null auto_increment comment '错题ID',
  user_id     bigint(20)      not null comment '学生用户ID',
  question_id bigint(20)      not null comment '题目ID',
  status      varchar(16)     default 'TODO' comment '状态：TODO/DONE',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '错题本表';

-- -------------------------------
-- 辅导会话与消息
-- -------------------------------
drop table if exists ai_chat_message;
drop table if exists ai_chat_session;
create table ai_chat_session (
  id          bigint(20)      not null auto_increment comment '会话ID',
  user_id     bigint(20)      not null comment '学生用户ID',
  session_key varchar(64)     not null comment '会话标识（前端生成的sessionKey）',
  title       varchar(200)    default '' comment '会话标题',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  unique key uk_session_key (user_id, session_key),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '辅导会话表';

create table ai_chat_message (
  id          bigint(20)      not null auto_increment comment '消息ID',
  session_id  bigint(20)      not null comment '会话ID',
  role        varchar(16)     not null comment '角色：user/assistant',
  content     mediumtext      not null comment '消息内容',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_session (session_id)
) engine=innodb auto_increment=1 comment = '辅导消息表';

-- -------------------------------
-- 行为日志 / API 调用日志 / 资源反馈
-- -------------------------------
drop table if exists ai_behavior_log;
create table ai_behavior_log (
  id               bigint(20)      not null auto_increment comment '日志ID',
  user_id          bigint(20)      not null comment '学生用户ID',
  behavior_type    varchar(32)     not null comment '行为类型：VIEW/COMPLETE/PRACTICE/FEEDBACK',
  resource_id      bigint(20)      default null comment '资源ID',
  duration_seconds int(11)         default 0 comment '停留秒数',
  create_time      datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_user (user_id)
) engine=innodb auto_increment=1 comment = '学习行为日志表';

drop table if exists ai_api_call_log;
create table ai_api_call_log (
  id           bigint(20)      not null auto_increment comment '日志ID',
  user_id      bigint(20)      default null comment '调用用户ID',
  model        varchar(100)    default '' comment '模型名称',
  tokens       int(11)         default 0 comment 'Token 用量',
  duration_ms  int(11)         default 0 comment '耗时毫秒',
  status       varchar(16)     default 'SUCCESS' comment '状态：SUCCESS/FAILED',
  cost         decimal(10,4)   default 0 comment '费用估算（元）',
  create_time  datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_time (create_time)
) engine=innodb auto_increment=1 comment = 'API调用统计表';

drop table if exists ai_feedback;
create table ai_feedback (
  id          bigint(20)      not null auto_increment comment '反馈ID',
  resource_id bigint(20)      not null comment '资源ID',
  user_id     bigint(20)      not null comment '学生用户ID',
  rating      int(11)         default 5 comment '评分1-5',
  comment     varchar(500)    default '' comment '意见',
  create_time datetime        default current_timestamp comment '创建时间',
  primary key (id),
  key idx_resource (resource_id)
) engine=innodb auto_increment=1 comment = '资源反馈表';

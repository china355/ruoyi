# 接口与数据契约（前后端协作唯一依据）

> 基座：RuoYi 4.8.3 + RuoYi-Vue3 3.9.2。本地代码目录：`~/workspace/ruoyi-ai-learning/ruoyivue/`。
> 后端新模块：`RuoYi/ruoyi-ai`，包名 `com.ruoyi.ai.*`。前端新页面只放在 `RuoYi-Vue3/src/views/student/*`（学生端）与 `src/views/ai/*`（管理端）。
> 铁律：**不改 `src/router`、不改 `permission.js`**（路由全部由后端菜单动态下发）；前端统一组合式 API + `<script setup>`，Element Plus，缩进 2 空格，单个 `.vue` 不超过 500 行（超了就拆组件到 `src/components/ai/`）；所有请求走 `src/utils/request`；界面文字简体中文。

## 1. 通用约定

- 响应信封（RuoYi 原生）：成功 `{code:200, msg:"操作成功", data:{...}}`；失败 `{code:500, msg:"原因"}`。
- 列表接口返回 RuoYi `TableDataInfo`：`{total, rows:[...], code:200, msg:"查询成功"}`，分页参数 `pageNum/pageSize`。
- 鉴权：登录后请求头带 `Authorization: Bearer <token>`（`request` 工具已处理）。权限标识格式 `模块:功能:操作`，例如 `ai:profile:edit`；学生角色 `student`，管理员 `admin`。
- 时间格式：`yyyy-MM-dd HH:mm:ss`。ID 统一 `Long`（雪花/自增均可，前端当数字或字符串均可，统一按字符串渲染）。

## 2. 画像 Profile

画像 JSON（`ai_student_profile.profile_json`）结构，8 个维度，字段名固定：

```json
{
  "basic": {"grade": "大二", "major": "计算机科学与技术", "course": "数据结构"},
  "level": {"subject": "数据结构", "selfRated": 2},
  "goal": "通过期末考试，掌握树与图",
  "style": ["图文", "刷题"],
  "timePerDay": 30,
  "weakPoints": ["红黑树", "B树"],
  "interests": ["人工智能"],
  "behavior": {"accuracy": 0.62, "completion": 0.5, "totalMinutes": 320}
}
```

看板接口返回维度得分数组：`[{key:"basic", label:"基础信息", score:70, desc:"..."}, ...]`，8 项，`score` 0–100。

| 方法与路径 | 说明 | 请求 / 响应 |
|---|---|---|
| POST `/ai/profile/chat` | 画像对话（非流式） | 请求 `{message}`；响应 `{reply, profileDelta:{...}, finished:boolean}` |
| GET `/ai/profile/me` | 我的画像 | 响应画像 JSON + `version` |
| PUT `/ai/profile/me` | 手动编辑画像 | 请求画像 JSON；响应 `{version}` |
| GET `/ai/profile/board` | 画像看板 | 响应 `{dimensions:[...8项], version, updatedTime}` |
| GET `/ai/knowledge/tree` | 课程—章节—知识点树 | 响应树 `[{id, label, children:[...]}]` |

## 3. 生成任务与资源

任务状态机：`PENDING 排队 → RUNNING 生成中 → REVIEWING 待审核 → SUCCESS 已完成 / FAILED 失败`（驳回后回到 `RUNNING`？不：驳回状态用 `REJECTED`，学生端显示"被驳回"，可重新下单）。

资源类型 `resourceType`：`DOC 讲解文档 / MINDMAP 思维导图 / QUIZ 练习题库 / READING 拓展阅读 / SCRIPT 视频脚本 / CODE 代码案例`。

内容 `content` 按类型存 JSON 字符串：

- DOC：`{markdown:"..."}`（Markdown 全文）
- MINDMAP：`{root:{label:"...", children:[{label, children:[...]}]}}`
- QUIZ：`{questions:[{type:"choice", stem:"...", options:["A..."], answer:"A", analysis:"...", difficulty:2}]}`，`type` 含 `choice/fill/qa`
- READING：`{items:[{title, source, level, minutes, summary}]}`，`items` ≥ 3
- SCRIPT：`{title, scenes:[{index:1, duration:"30s", visual:"...", narration:"..."}]}`，`scenes` ≥ 5
- CODE：`{language:"java", code:"...", explanation:"...", steps:["..."], expectedOutput:"..."}`

| 方法与路径 | 说明 |
|---|---|
| POST `/ai/task/generate` | 下单：`{resourceType, pointId, difficulty, remark}` → `{taskId}` |
| GET `/ai/task/{id}` | 任务详情：`{taskId, status, progress:0-100, resourceId, errorMsg}` |
| GET `/ai/task/list` | 我的任务列表（分页） |
| GET `/ai/resource/list` | 我的资源列表（可按 `resourceType` 筛选，分页） |
| GET `/ai/resource/{id}` | 资源详情：`{id, resourceType, title, content, status, pointName}` |
| POST `/ai/resource/{id}/feedback` | 反馈：`{rating:1-5, comment}` |

## 4. 学习路径与推送

| 方法与路径 | 说明 |
|---|---|
| POST `/ai/path/generate` | 生成路径：`{pointIds:[...]}` → `{pathId}` |
| GET `/ai/path/current` | 当前路径：`{pathId, title, progress, steps:[{stepId, title, pointName, resourceId, status}]}`，`status`：`TODO/DOING/DONE` |
| POST `/ai/path/step/{id}/complete` | 步骤完成打勾 |
| GET `/ai/recommend` | 推送列表：`[{resourceId, resourceType, title, reason, pointName}]`，`reason` 必须给出推送理由 |

## 5. 辅导问答（SSE）

- `POST /ai/chat/sse`：请求 `{message, sessionId}`；响应 `text/event-stream`，每段 `data: {"delta":"..."}`，结束 `data: [DONE]`；回答中引用资源时模型输出形如 `[[CARD:resourceId]]` 标记，前端解析为资源卡片（卡片数据用 `GET /ai/resource/{id}` 补取）。
- `GET /ai/chat/sessions`：会话列表；`GET /ai/chat/session/{id}`：历史消息 `[{role:"user"/"assistant", content}]`。

## 6. 练习、错题、报告

| 方法与路径 | 说明 |
|---|---|
| POST `/ai/practice/generate` | 组卷：`{pointIds, count, difficulty}` → `{paperId, questions:[{questionId, type, stem, options}]}`（不含答案） |
| POST `/ai/practice/submit` | 交卷：`{paperId, answers:[{questionId, answer}]}` → `{score, total, details:[{questionId, correct, answer, analysis}]}` |
| GET `/ai/mistakes` | 错题本列表（分页，可按 `pointId` 筛选） |
| POST `/ai/mistake/{id}/retry` | 重练：返回题目（不含答案） |
| GET `/ai/report/weekly` | 学习报告：`{accuracy, completion, minutes, weakPoints:[...], suggestions:[...], trend:[{date, minutes}]}` |

## 7. 后台管理接口（`/ai/admin/*`，仅 admin）

| 分组 | 路径（REST） |
|---|---|
| 智能体配置 | GET/POST/PUT/DELETE `/ai/admin/agent`（字段：`agentCode, agentName, duty, enabled`）；GET `/ai/admin/agent/{id}` |
| 提示词模板 | GET/POST/PUT/DELETE `/ai/admin/prompt`（字段：`agentCode, content, version`） |
| 模型参数 | GET/PUT `/ai/admin/model-config`（字段：`model, temperature, maxTokens, timeoutSeconds`） |
| 密钥状态 | GET `/ai/admin/secret-status` → `{configured:boolean}`（**只返回是否已配置，绝不返回密钥**） |
| 知识库 | GET/POST/PUT/DELETE `/ai/admin/knowledge/course|chapter|point`；文档：GET/POST/DELETE `/ai/admin/knowledge/doc`（上传用 `multipart/form-data`，字段 `file, pointId`） |
| 资源审核 | GET `/ai/admin/resource/audit`（待审列表）；POST `/ai/admin/resource/{id}/approve`；POST `/ai/admin/resource/{id}/reject`（`{reason}`） |
| 资源管理 | GET `/ai/admin/resource`（分页）；DELETE `/ai/admin/resource/{id}`；POST `/ai/admin/resource/{id}/offline` |
| 路径模板 | GET/POST/PUT/DELETE `/ai/admin/path-template`（字段：`name, steps:[{title, pointId, orderNum}]`） |
| 题库 | GET/POST/PUT/DELETE `/ai/admin/question`（字段同 §3 QUIZ 题目结构 + `pointId`）；POST `/ai/admin/question/import`（`multipart`，JSON 数组文件） |
| 任务监控 | GET `/ai/admin/task-monitor`（分页，含 `status` 筛选）；POST `/ai/admin/task/{id}/retry` |
| 数据看板 | GET `/ai/admin/dashboard` → `{userCount, resourceCount, taskCount, todayCalls}` |
| 行为分析 | GET `/ai/admin/behavior` → `{activeUsers, completionRate, weakPoints:[{pointName, count}], trend:[...]}` |
| API 统计 | GET `/ai/admin/api-stats` → 分页日志 `{model, tokens, durationMs, status, cost, createTime}` + 汇总 |

## 8. 数据库表（MySQL 8，`utf8mb4`，建表 SQL 由后端负责，表名与核心字段固定）

`ai_student_profile(id, user_id, profile_json, version, update_source, create_time, update_time)`；
`ai_agent_config(id, agent_code, agent_name, duty, enabled)`；
`ai_prompt_template(id, agent_code, content, version)`；
`ai_model_config(id, model, temperature, max_tokens, timeout_seconds)`；
`ai_knowledge_course(id, name, sort)`；
`ai_knowledge_chapter(id, course_id, name, sort)`；
`ai_knowledge_point(id, chapter_id, name, sort)`；
`ai_knowledge_doc(id, point_id, title, content, create_time)`；
`ai_generate_task(id, user_id, resource_type, point_id, difficulty, param_json, status, progress, error_msg, create_time)`；
`ai_resource(id, task_id, user_id, resource_type, point_id, title, content, audit_status, publish_status, create_time)`（`audit_status: PENDING/APPROVED/REJECTED`）；
`ai_learning_path(id, user_id, title, progress, create_time)`；
`ai_path_step(id, path_id, title, point_id, resource_id, order_num, status)`；
`ai_question(id, point_id, type, stem, options_json, answer, analysis, difficulty)`；
`ai_practice_record(id, user_id, paper_id, score, total, detail_json, create_time)`；
`ai_mistake(id, user_id, question_id, status, create_time)`；
`ai_chat_session(id, user_id, title, create_time)`；
`ai_chat_message(id, session_id, role, content, create_time)`；
`ai_behavior_log(id, user_id, behavior_type, resource_id, duration_seconds, create_time)`；
`ai_api_call_log(id, user_id, model, tokens, duration_ms, status, cost, create_time)`；
`ai_feedback(id, resource_id, user_id, rating, comment, create_time)`。

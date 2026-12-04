# 项目基座 · 长期记忆

## 技术栈约定
- 当前/后续项目技术栈明确为 **RuoYi（后端） + Vue3（前端）**，即若依前后端分离版。
- 代码位置：`D:/Sias/100-项目基座/ruoyivue/`
  - 后端 `RuoYi`：RuoYi 4.8.3，Spring Boot 4.1.2，Java 17，Maven 多模块（admin/framework/system/common/generator/quartz）
  - 前端 `RuoYi-Vue3`：RuoYi-Vue3 3.9.2，Vue 3.5 + Vite 6 + Element Plus 2.13 + Pinia 3 + Vue Router 4 + axios + echarts 5
- 不要混用 Vue2 版前端（RuoYi-Vue）。

## 仓库约定
- 基座根目录统一维护 `.gitignore`（node_modules / dist / target / 日志 / env 本地文件 / IDE / 系统文件），子项目原有 .gitignore 保留。
- 根目录 `README.md` 作为"下一个项目的阅读文件"，说明技术栈与目录结构。
- 根目录 `AGENTS.md` 为强制开发规则：路由一律走后端菜单管理动态路由（sys_menu + permission.js addRoutes），禁止静态路由代码/router/index.js；表单字段（目录M/菜单C/按钮F、path、component、perms、name 大驼峰唯一）；Vue3 组合式 API、2 空格缩进、Vue 文件>500行抽离、特效优先 3D；交流用简体中文、简洁直接。

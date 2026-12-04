# 项目基座（100-项目基座）

> 给下一个项目看的说明文件：**当前技术栈明确为 RuoYi（后端） + Vue3（前端）**，即经典的「若依前后端分离」组合。

## 技术栈

| 层次 | 框架 / 版本 | 说明 |
| --- | --- | --- |
| 后端 | **RuoYi 4.8.3** | 若依后台管理框架，Spring Boot 4.1.2，Java 17，Maven 多模块 |
| 前端 | **RuoYi-Vue3 3.9.2** | 若依 Vue3 版前端，Vue 3.5 + Vite 6 + Element Plus + Pinia + Vue Router 4 |

### 后端要点
- 工程：`ruoyivue/RuoYi`（Maven 多模块）
- 模块：`ruoyi-admin`（启动）、`ruoyi-framework`、`ruoyi-system`、`ruoyi-common`、`ruoyi-generator`、`ruoyi-quartz`
- 主要依赖：Spring Boot、Spring Security、MyBatis、Druid、Redis、Quartz、PageHelper、SpringDoc(OpenAPI)
- 启动入口：`ruoyi-admin`，脚本 `ry.sh` / `ry.bat`

### 前端要点
- 工程：`ruoyivue/RuoYi-Vue3`（Vite + Vue3）
- 核心依赖：vue 3.5、vite 6、element-plus 2.13、pinia 3、vue-router 4、axios、echarts 5
- 构建插件：unplugin-auto-import、vite-plugin-svg-icons、vite-plugin-compression、sass-embedded
- 常用命令：`npm install` → `npm run dev`；打包 `npm run build:prod`

## 目录结构

```
100-项目基座/
├── ruoyivue/
│   ├── RuoYi/          # 后端：RuoYi 4.8.3（Spring Boot + Java 17）
│   └── RuoYi-Vue3/     # 前端：Vue3 + Vite6 + Element Plus
├── .gitignore          # 全局忽略规则（node_modules / dist / target / 日志 / IDE 等）
└── README.md           # 本文件
```

## 约定
- 新项目沿用本基座的技术栈：**后端 RuoYi + 前端 Vue3**，不要混用 Vue2 版前端。
- 依赖目录（`node_modules`）、构建产物（`dist` / `target`）、日志、本地环境配置等均已加入根目录 `.gitignore`，无需提交。
- **开发前必读 [`AGENTS.md`](./AGENTS.md)**：包含路由动态分发（后端菜单管理，禁止静态路由）、菜单表单字段规则、沟通方式与编码规范等强制规则。

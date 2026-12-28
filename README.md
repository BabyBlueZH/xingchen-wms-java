# 星辰 WMS 仓储管理系统（校内综合实训 · 第八组）

> **课程名称**：2026-2027-1《校内综合实训》基于星辰 WMS 的 Java 开发实训  
> **班级小组**：广东海洋大学 · 信息管理与信息系统 · 信管 1241 班（第八组）  
> **指导教师**：车向前  
> **小组成员**：周子皓（`202411671132`，组长）、郑楚周（`202411671128`）、陈杰润（`202411671103`）  
> **后端仓库**：https://github.com/BabyBlueZH/xingchen-wms-java  
> **前端仓库**：https://github.com/BabyBlueZH/xingchen-wms-web  

---

## 一、项目简介与技术栈

本项目基于 **JeecgBoot 3.8.1 + Spring Boot 3.4.5 + MyBatis-Plus + Vue 3** 前后端分离框架，围绕中小型仓储物流核心场景，重点完成了 **Docker 容器化环境搭建、基础资料与仓库/储区/储位三级空间建模、入库单主从表与状态机审核流转** 等核心功能开发，并对入库收货上架及课程第三章出库主流程进行了业务梳理与拓展衔接。

| 类别 | 实测组件与版本 | 用途 |
| :--- | :--- | :--- |
| 后端语言与构建 | Oracle JDK `21.0.4 LTS` / Apache Maven `3.9.11` | 后端业务编译与多模块管理 |
| 核心框架 | JeecgBoot `3.8.1` / Spring Boot `3.4.5` / MyBatis-Plus | 低代码骨架、分层开发、分页与条件构造 |
| 数据库 | MySQL `8.0`（Docker 容器 `wms-mysql`，库 `xingchenwms`，149 张表） | 业务数据持久化 |
| 缓存 | Redis `7.2-alpine`（Docker 容器 `wms-redis`） | 令牌会话、业务编码与 ASN 入库单号原子自增 |
| 消息队列 | RabbitMQ `3.13-management`（Docker 容器 `wms-rabbitmq`） | 容器编排就绪，预留异步拓展能力 |
| 前端技术栈 | Vue 3 + TypeScript + Vite + Ant Design Vue（Node `v24.12.0` / pnpm `10.27.0`） | 管理后台页面与前后端联调 |
| 容器编排 | Docker `29.10.1` / Docker Compose `v5.8.1` | 一键启停 MySQL / Redis / RabbitMQ |

---

## 二、快速启动说明

1. **一键启动中间件**：在后端项目根目录执行 `docker compose up -d`，确认 `wms-mysql (3306)`、`wms-redis (6379)`、`wms-rabbitmq (5672/15672)` 均为 `healthy`。
2. **启动后端**：使用 IntelliJ IDEA 运行 `JeecgSystemApplication`（端口 `8080`，上下文路径 `/jeecg-boot`，接口文档 `http://127.0.0.1:8080/jeecg-boot/doc.html`）。
3. **启动前端**：在前端工程根目录执行 `pnpm install` 后运行 `pnpm dev`，浏览器访问 `http://localhost:3100/` 登录验证。

---

## 三、每日代码提交与迭代进度记录

分支协作规范：`master`（初始基准/里程碑） ← `dev`（每日集成主干） ← `feat/dX-*`（按日功能分支，通过 GitHub Pull Request 审查合并至 `dev`）。

| 日期 / 阶段 | 后端分支 / PR | 前端分支 / PR | 核心提交与关键改进 | 状态 |
| :--- | :--- | :--- | :--- | :--- |
| **Day 1（12-21 ~ 12-22）** | `feat/d1-env-setup`（PR #1，`7c2c0b4`） | `feat/d1-env-setup` | `a3514bf` 升级 `docker-compose.yml` 编排三大中间件并完成 149 张表核对；`779471c` 补充前后端登录联调验收截图与第八组 3 人名单。 | ✅ 已合入 `dev` |
| **Day 2（12-23）** | `feat/d2-warehouse-location`（PR #2，`582e220`）<br>`feat/d2-goods-warehouse-codegen`（PR #3，`2cac098`） | `feat/d2-goods-warehouse-codegen`（PR #1，`471e390`） | `e8901b7` 完成货主/商品多货主隔离与仓库/储区/储位 CRUD；`bf6cdb7` 对齐 JeecgBoot Online 代码生成器结构（`goods`/`warehouse`），接入 Redis 原子编码生成；前端新增货主/商品/仓库/储区/储位 Vue 3 页面并跑通联调。 | ✅ 已合入 `dev` |
| **Day 3（12-25）** | `feat/d3-warehouse-enhance`（PR #4，`6ea063a`） | `feat/d3-warehouse-enhance`（PR #2，`7420ed2`） | `5737958` 完善仓库启用/禁用状态守卫与安全删除（仅创建态可删）、储区关联仓库名批量回填、储位编码防重与仓库/储区双 `Map` 批量回填（消除 N+1）；前端实现仓库启停按钮、储区仓库下拉与储位「仓库 → 储区」二级联动及编辑回显。 | ✅ 已合入 `dev` |
| **Day 4（12-27 ~ 12-28）** | `feat/d4-inbound-flow`（PR #5，`2e0093e`） | `feat/d4-inbound-flow`（PR #3，`5c744cc`） | `dbb06eb` 实现入库单主从表（`wms_stock_in_orders` / `wms_stock_in_order_items`）、`StringRedisTemplate` 按日生成 `ASN+yyyyMMdd+4位流水`、预计到货日期校验、同单重复商品校验及 `AsnStatusEnum` 状态机审核流转；前端补齐预计到货必填校验、修复删除状态判断并按状态动态显隐操作按钮。 | ✅ 已合入 `dev` |
| **Day 5（12-28 ~ 12-29）** | `feat/d5-receive-inventory` | `feat/d5-receive-inventory` | 完成收货/上架及库存表结构摸底、梳理课程第三章出库主流程拓展设计，整理实训报告、答辩 PPT 与 README 工程文档。 | 🟡 梳理与答辩阶段 |

---

## 四、关键问题排查与解决记录

| 序号 | 阶段 | 问题现象 | 排查与解决方案 |
| :---: | :--- | :--- | :--- |
| 1 | Day 1 环境搭建 | 启动 `wms-mysql` 容器时提示宿主机 `3306` 端口被占用。 | 排查发现本机已安装并自启了 `MySQL80` 服务；使用管理员权限执行 `Stop-Service MySQL80` 后，Docker Compose 正常启动并健康检查通过。 |
| 2 | Day 2 架构对齐 | 初期手写 `base` 包与 JeecgBoot Online 代码生成器目录结构不一致，导致前端路由和字典映射难以复用。 | 统一重构对齐为 `org.jeecg.modules.wms.goods` 与 `org.jeecg.modules.wms.warehouse`，保留手写的 Redis 编码与查重逻辑，移除临时 `base` 包。 |
| 3 | Day 3 性能优化 | 储区/储位列表展示所属仓库名和储区名时，逐条查库会导致 N+1 查询问题。 | 实体增加 `@TableField(exist = false)` 展示字段，Controller 用 Stream 收集本页去重 ID，调用 `listByIds` 一次查出并转 `Map` 内存回填，将单页查询固定压缩为 2 次 SQL。 |
| 4 | Day 3 前后端联调 | 前端调用仓库启用/禁用 `PUT` 接口时后端 `@RequestParam("id")` 报参数缺失。 | `defHttp.put` 默认将参数放入请求体，补充 `{ joinParamsToUrl: true }` 将 `id` 拼接至 URL 查询串后解决。 |
| 5 | Day 3 前端回显 | 储位编辑弹窗打开时「所属储区」下拉框显示雪花 ID 而非中文名。 | 编辑弹窗打开时尚未触发仓库 `onChange`，库区下拉选项为空；在 `WmsStorageLocationsModal.vue` 的 `useModalInner` 中按 `record.warehouseId` 主动预加载库区选项并调用 `updateSchema` 后恢复中文回显。 |
| 6 | Day 4 编译与联调 | ① `AsnStatusEnum` 漏加 `@Getter` 导致 `getCode()` 编译报红；② 前端入库单操作列对已审核单据仍展示编辑/删除按钮。 | ① 补齐 Lombok `@Getter` 注解并校验枚举守卫方法；② 前端改造操作列配置，严格按 `INITIAL / REJECTED / SUBMITTED` 动态控制按钮显隐。 |

---

## 五、组内联调与三人分工说明

| 成员姓名 | 学号 | 角色定位 | 主要负责模块与组内联调职责 |
| :--- | :--- | :--- | :--- |
| **周子皓** | `202411671132` | 组长 / 核心后端 / 主讲 | Docker 环境搭建、仓库/储区/储位核心开发（防重与批量回填）、入库单主从表与状态机实现、GitHub 分支与 PR 集成、答辩主讲 |
| **郑楚周** | `202411671128` | 基础资料与测试数据 | 货主/商品 SKU 基础资料维护、数据库表结构核对与测试样本数据录入、实训文档辅助整理 |
| **陈杰润** | `202411671103` | 前端联调与功能测试 | Vue 3 管理端菜单配置与页面联调、仓库启停/储位二级联动表单核对、核心用例测试验收与运行截图整理 |

- **组内联调流程**：后端每日开发完先用 Knife4j（`/jeecg-boot/doc.html`）自测接口与异常提示，再通知前端联调页面表单、状态按钮与二级联动，测试样本与联调截图统一归档至 `docs/daily/` 目录。

# 过程评估代理 (Process Eval Agent)

基于 **Spring AI Alibaba** 的 Web Coding 过程性评价智能体系统。项目会追踪代码快照与行为事件，执行规则评分和 AI 语义评分，并提供实时与最终评价报告。

## ✨ 功能特性

### 核心功能
- ✅ 代码快照采集与行为事件跟踪
- ✅ 五维度评价体系（规范、逻辑、调试、效率、迭代）
- ✅ **AI 语义评分**（基于通义千问大模型）
- ✅ **Prompt 模板管理**（支持 CRUD、版本控制、热更新）
- ✅ WebSocket 与 REST 实时评分推送
- ✅ 最终报告生成与历史查询
- ✅ 评价维度权重与提示词模板可配置
- ✅ 降级策略（AI 失败时自动回退到规则评分）

### 评价维度
1. **代码规范** (20%) - 命名、缩进、注释、格式、HTML 语义化
2. **逻辑完整性** (25%) - 需求覆盖、边界处理、控制流、正确性、可执行性
3. **调试纠错** (20%) - 错误发现、定位准确性、修复方案、调试手段
4. **编写效率** (15%) - 时间比、产出率、节奏、复用、自动补全
5. **迭代优化** (20%) - 重构质量、性能优化、可读性、模块化、最终质量

## 🚀 快速开始

### ⚡ 最快启动方式（推荐）

**如果遇到问题或想快速体验系统**，请先使用规则评分引擎（无需 AI 配置）：

```bash
# Windows - 双击运行
start.bat

# 或手动执行
mvn clean compile
mvn spring-boot:run
```

访问 http://localhost:8080/ 即可使用完整功能（规则评分）。

详细指南请查看：[QUICKSTART.md](QUICKSTART.md)

---

### 前置要求
- Java 21+
- Maven 3.6+
- MySQL 8.0+（或使用 H2 内存数据库）

### 步骤 1：数据库准备

```sql
-- 创建数据库
CREATE DATABASE process_eval_agent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 步骤 2：配置数据库连接

编辑 `src/main/resources/application.yaml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/process_eval_agent?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码  # 修改为你的数据库密码
```

### 步骤 3：启动服务

```bash
# 运行测试
mvn test

# 启动服务
mvn spring-boot:run
```

### 步骤 4：访问系统

- **前端界面**: http://localhost:8080/
- **API 文档**: http://localhost:8080/swagger-ui.html

## 📡 API 接口

### 数据采集
- `POST /api/v1/sessions` - 创建编码会话
- `POST /api/v1/snapshots` - 提交代码快照
- `POST /api/v1/events` - 提交行为事件

### 评价服务
- `POST /api/v1/evaluation/realtime` - 实时评估
- `POST /api/v1/evaluation/final` - 最终评估
- `GET /api/v1/evaluation/report/{reportId}` - 获取评价报告
- `GET /api/v1/evaluation/history/{userId}` - 获取历史记录
- `GET /api/v1/evaluation/session/{sessionId}/timeline` - 获取会话时间线
- `GET /api/v1/evaluation/class/{classId}/overview` - 获取班级概览

### 配置管理
- `GET /api/v1/config/dimensions` - 获取所有评价维度
- `PUT /api/v1/config/dimensions/{code}` - 更新维度配置
- `GET /api/v1/config/prompts` - 获取所有 Prompt 模板
- `GET /api/v1/config/prompts/{dimensionCode}` - 获取指定维度模板
- `POST /api/v1/config/prompts` - 创建新模板
- `PUT /api/v1/config/prompts/{id}` - 更新模板

详细 API 文档请访问：http://localhost:8080/swagger-ui.html

## 🔌 WebSocket 实时推送

- **Endpoint**: `/ws/coding`
- **Topic**: `/topic/sessions/{sessionId}/score`
- **用途**: 实时推送评分更新和问题标注

## 🎨 前端界面

静态前端页面由服务直接提供，已完全中文化，支持：
- 创建会话
- 提交代码快照和行为事件
- 触发实时/最终评价
- 查询评价报告和班级概览

访问：http://localhost:8080/

## 🗄️ 数据库说明

### 使用 MySQL（推荐生产环境）

1. 创建数据库 `process_eval_agent`
2. 修改 `src/main/resources/application.yaml` 中的数据库账号密码
3. 启动服务，自动创建表结构和导入示例数据

```bash
mvn spring-boot:run
```

### 使用 H2（开发环境）

默认配置使用 H2 内存数据库，无需额外配置，适合快速开发和测试。

**数据初始化**：
- 表结构：`src/main/resources/schema.sql`
- 示例数据：`src/main/resources/data.sql`（包含 5 个维度的默认 Prompt 模板）

## 🤖 AI 评分功能

系统已完整集成 **Spring AI Alibaba**，支持基于通义千问大模型的 AI 语义评分。

### 启用 AI 评分

#### 步骤 1：配置 API Key

**方式一：环境变量（推荐）**
```bash
# Windows CMD
set DASHSCOPE_API_KEY=your-api-key-here

# Windows PowerShell
$env:DASHSCOPE_API_KEY="your-api-key-here"

# Linux/Mac
export DASHSCOPE_API_KEY=your-api-key-here
```

**方式二：直接配置**
编辑 `application.yaml`：
```yaml
spring:
  ai:
    alibaba:
      api-key: your-api-key-here  # 直接填写 API Key
```

> 获取 API Key：访问 [阿里云 DashScope](https://dashscope.aliyun.com/) 注册并获取。

#### 步骤 2：启用 AI 功能

编辑 `application.yaml`：
```yaml
process-eval:
  ai:
    enabled: true  # 改为 true 启用 AI 评分
```

#### 步骤 3：重启服务

```bash
mvn spring-boot:run
```

### AI 功能特性

- ✅ **五维度智能评价**：每个维度都有专门的 Prompt 模板
- ✅ **动态 Prompt 管理**：支持 CRUD、版本控制、热更新
- ✅ **结构化输出**：JSON 格式评分结果，便于解析
- ✅ **降级策略**：AI 服务不可用时自动回退到规则评分
- ✅ **占位符替换**：支持 `{problem_description}`、`{final_code}` 等

### 配置说明

```yaml
spring:
  ai:
    alibaba:
      api-key: ${DASHSCOPE_API_KEY:your-api-key-here}
      chat:
        options:
          model: qwen-plus          # 模型选择：qwen-plus / qwen-max
          temperature: 0.1          # 温度参数（0-1，越低越确定）

process-eval:
  ai:
    enabled: false  # AI 开关
```

### 注意事项

⚠️ **API 费用**：通义千问按 Token 计费，建议开发阶段使用 qwen-plus  
⚠️ **性能**：AI 评分耗时约 2-5秒/维度  
⚠️ **安全**：不要将 API Key 硬编码或提交到 Git  
✅ **降级**：AI 失败时自动使用规则评分，不影响系统运行

### 详细文档

查看完整的 AI 使用指南：[docs/ai-setup-guide.md](docs/ai-setup-guide.md)

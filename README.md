# Task Manager

**作品分類：進階 Java 後端作品。** 重點是多使用者資料模型與專案角色權限。

一個以前後端分離方式實作的多人任務管理系統。使用者可以建立專案、管理任務，並透過 `OWNER`、`EDITOR`、`VIEWER` 三種角色控制專案權限。

## 功能

- 使用者註冊、登入、登出
- 使用 Session 維持登入狀態
- 建立、修改、刪除專案
- 建立、修改、刪除任務
- 任務狀態、優先級與截止日期管理
- 依關鍵字與任務狀態搜尋
- 專案成員管理
- 三級角色權限：
  - `OWNER`：管理專案、任務與成員
  - `EDITOR`：查看並編輯任務
  - `VIEWER`：唯讀查看

## 技術架構

### Backend

- Java 17
- Spring Boot
- Spring MVC
- JDBC
- MySQL
- BCrypt
- Maven

### Frontend

- React
- Vite
- Fetch API
- CSS

## 專案結構

```text
.
├─ database/
│  └─ schema.sql
├─ frontend/
│  ├─ src/
│  ├─ .env.example
│  └─ package.json
├─ src/main/java/
├─ src/main/resources/
├─ .env.example
└─ pom.xml
```

## 本機啟動

### 1. 建立資料庫

使用 MySQL 執行：

```sql
source database/schema.sql;
```

也可以在 DBeaver 或 MySQL Workbench 中直接開啟並執行 `database/schema.sql`。

### 2. 設定後端環境變數

後端會讀取：

```text
DB_USERNAME
DB_PASSWORD
```

PowerShell 範例：

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的 MySQL 密碼"
```

### 3. 啟動後端

Windows：

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
./mvnw spring-boot:run
```

後端預設位址：`http://localhost:8082`

### 4. 啟動前端

```bash
cd frontend
npm install
npm run dev
```

前端預設位址：`http://localhost:5173`

如需修改後端位址，先複製環境設定：

```bash
cp .env.example .env
```

Windows PowerShell：

```powershell
Copy-Item .env.example .env
```

## API 概覽

| Method | Endpoint | 功能 |
|---|---|---|
| POST | `/register` | 註冊 |
| POST | `/login` | 登入 |
| POST | `/logout` | 登出 |
| GET | `/me` | 取得目前登入使用者 |
| GET | `/projects` | 查看可存取的專案 |
| POST | `/projects` | 建立專案 |
| PUT | `/projects/{id}` | 修改專案 |
| DELETE | `/projects/{id}` | 刪除專案 |
| GET | `/projects/{projectId}/tasks` | 查看任務 |
| POST | `/projects/{projectId}/tasks` | 建立任務 |
| PUT | `/projects/{projectId}/tasks/{taskId}` | 修改任務 |
| DELETE | `/projects/{projectId}/tasks/{taskId}` | 刪除任務 |
| GET | `/projects/{projectId}/members` | 查看成員 |
| POST | `/projects/{projectId}/members` | 新增成員 |
| PUT | `/projects/{projectId}/members/{userId}` | 修改角色 |
| DELETE | `/projects/{projectId}/members/{userId}` | 移除成員 |

## 安全設定

- 密碼使用 BCrypt 雜湊後儲存。
- 登入狀態由伺服器端 Session 管理。
- 資料庫帳號與密碼不會提交到 GitHub。
- 前端請求使用 `credentials: 'include'` 傳送 Session Cookie。

## 目前限制

- 目前以本機 MySQL 與固定開發環境 CORS 位址執行。
- 尚未加入自動化整合測試。
- 尚未處理多人同時修改時的樂觀鎖定或版本衝突。

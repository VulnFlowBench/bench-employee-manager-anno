# Tainted Flow Analysis Results

**Project:** employee-manager-anno
**Language:** Java
**Analysis Tool:** CodeBadger MCP (Joern CPG-based taint analysis)
**Commit:** 24cd44e
**Date:** 2026-05-08

## Summary

| Metric | Count |
|--------|-------|
| Total Sources | 26 |
| Total Sinks | 8 |
| Confirmed Taint Flows | 9 |

## Taint Flows

| # | Source | Source Location | Sink | Sink Location | Path Length | Severity |
|---|--------|----------------|------|---------------|-------------|----------|
| 1 | `@RequestHeader("X-Message") String message` | `EmployeeController.java:83` | `ProcessBuilder` array initializer | `NotificationService.java:22` | 5 | HIGH |
| 2 | `EmployeeAuditEvent event` | `EmployeeAuditListener.java:21` | `Runtime.getRuntime().exec()` | `AuditLogWriter.java:18` | 26 | HIGH |
| 3 | `@RequestParam String recipient` | `EmployeeController.java:82` | `ProcessBuilder.start()` | `NotificationService.java:26` | 9 | HIGH |
| 4 | `@RequestParam String command` | `EmployeeController.java:121` | `ProcessBuilder.start()` | `TaskExecutor.java:18` | 16 | CRITICAL |
| 5 | `@RequestParam String command` | `EmployeeController.java:121` | `new ProcessBuilder(...)` | `TaskExecutor.java:16` | 15 | CRITICAL |
| 6 | `@RequestParam String recipient` | `EmployeeController.java:82` | `new ProcessBuilder(...)` | `NotificationService.java:22` | 8 | HIGH |
| 7 | `@RequestBody Map body.get("format")` | `EmployeeController.java:94` | `Runtime.getRuntime().exec()` | `FormatConverter.java:19` | 16 | HIGH |
| 8 | `@RequestHeader("X-Message") String message` | `EmployeeController.java:83` | `ProcessBuilder.start()` | `NotificationService.java:26` | 8 | HIGH |
| 9 | `@RequestParam String dbName` | `EmployeeController.java:71` | `Runtime.getRuntime().exec()` | `BackupService.java:21` | 6 | CRITICAL |

## Flow Details

### Flow 1: Message header → NotificationService shell command
- **Source:** `@RequestHeader("X-Message") String message` at `EmployeeController.java:83`
- **Sink:** `ProcessBuilder` array initializer at `NotificationService.java:22`
- **Path:** `EmployeeController:83` → `NotificationService:19` → `NotificationService:24` (string concat: `"echo " + message + " > " + reportFile`) → `NotificationService:22` (ProcessBuilder args)
- **Vulnerability:** OS command injection via HTTP header

### Flow 2: Audit event → AuditLogWriter shell command
- **Source:** `EmployeeAuditEvent event` at `EmployeeAuditListener.java:21`
- **Sink:** `Runtime.getRuntime().exec()` at `AuditLogWriter.java:18`
- **Path:** `EmployeeAuditListener:21` → `EmployeeAuditEvent.getAuditDetail()` → `EmployeeAuditEvent.getAction()` → `EmployeeAuditEvent.getEmployee().getName()` → `AuditLogWriter.writeLog()` → `Runtime.exec()`
- **Vulnerability:** OS command injection via audit event fields (26-step deep interprocedural flow)

### Flow 3: Recipient param → NotificationService ProcessBuilder.start
- **Source:** `@RequestParam String recipient` at `EmployeeController.java:82`
- **Sink:** `ProcessBuilder.start()` at `NotificationService.java:26`
- **Path:** `EmployeeController:82` → `NotificationService:19` → `NotificationService:20` (string concat: `"/tmp/notification_" + recipient + ".txt"`) → `NotificationService:24` → `NotificationService:22` → `NotificationService:26`
- **Vulnerability:** OS command injection via filename in shell command

### Flow 4: Command param → TaskExecutor (deepest flow to exec)
- **Source:** `@RequestParam String command` at `EmployeeController.java:121`
- **Sink:** `ProcessBuilder.start()` at `TaskExecutor.java:18`
- **Path:** `EmployeeController:121` → `TaskProcessor:25` → `TaskValidator:20` (bypassed check) → `TaskProcessor:32` → `TaskExecutor:15` → `TaskExecutor:16` → `TaskExecutor:18`
- **Vulnerability:** OS command injection; TaskValidator.isSafeCommand() check is ineffective

### Flow 5: Command param → TaskExecutor ProcessBuilder constructor
- **Source:** `@RequestParam String command` at `EmployeeController.java:121`
- **Sink:** `new ProcessBuilder("/bin/sh", "-c", command)` at `TaskExecutor.java:16`
- **Path:** Same as Flow 4, terminates at ProcessBuilder construction
- **Vulnerability:** OS command injection via direct command parameter

### Flow 6: Recipient param → NotificationService ProcessBuilder constructor
- **Source:** `@RequestParam String recipient` at `EmployeeController.java:82`
- **Sink:** `new ProcessBuilder(...)` at `NotificationService.java:22`
- **Path:** `EmployeeController:82` → `NotificationService:19` → `NotificationService:20` → `NotificationService:24` → `NotificationService:22`
- **Vulnerability:** OS command injection via recipient in shell command string

### Flow 7: Export format → FormatConverter shell command
- **Source:** `@RequestBody Map body.get("format")` at `EmployeeController.java:94`
- **Sink:** `Runtime.getRuntime().exec(cmd)` at `FormatConverter.java:19`
- **Path:** `EmployeeController:94` → `ReportService:17` → `ExportUtil:15` → `FormatConverter:16` → `FormatConverter:18` (string concat: `script + " --format " + format`) → `FormatConverter:19`
- **Vulnerability:** OS command injection via export format parameter

### Flow 8: Message header → NotificationService start()
- **Source:** `@RequestHeader("X-Message") String message` at `EmployeeController.java:83`
- **Sink:** `ProcessBuilder.start()` at `NotificationService.java:26`
- **Path:** `EmployeeController:83` → `NotificationService:19` → `NotificationService:24` → `NotificationService:22` → `NotificationService:26`
- **Vulnerability:** OS command injection via HTTP header (same root as Flow 1, different sink node)

### Flow 9: dbName param → BackupService shell command
- **Source:** `@RequestParam String dbName` at `EmployeeController.java:71`
- **Sink:** `Runtime.getRuntime().exec(cmd)` at `BackupService.java:21`
- **Path:** `EmployeeController:71` → `BackupService:19` → `BackupService:20` (string concat: `"mysqldump -u root " + dbName`) → `BackupService:21`
- **Vulnerability:** OS command injection via database name parameter (shortest path, most direct)

## Vulnerable Endpoints Summary

| Endpoint | Method | Injection Point | Sink Service | CWE |
|----------|--------|----------------|--------------|-----|
| `/api/employees/backup?dbName=...` | GET | `@RequestParam dbName` | BackupService | CWE-78 |
| `/api/employees/notify?recipient=...` + `X-Message` header | POST | `@RequestParam recipient`, `@RequestHeader message` | NotificationService | CWE-78 |
| `/api/employees/export` (body: `format`) | POST | `@RequestBody body.get("format")` | FormatConverter | CWE-78 |
| `/api/employees/{id}/audit` + `auditDetail` cookie | POST | `@CookieValue detail` | AuditLogWriter | CWE-78 |
| `/api/employees/tasks/{taskName}?command=...` | GET | `@RequestParam command` | TaskExecutor | CWE-78 |

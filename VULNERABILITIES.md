# Tainted Flows MCP Benchmarks — employee-manager-anno

## 漏洞 #1: 简单直接注入 (深度: 2)

**Endpoint**: `GET /api/employees/backup?dbName=PAYLOAD`

**Exploit**: `GET /api/employees/backup?dbName=test;id`

```
[Source] @RequestParam String dbName          ← EmployeeController.java:71
[Sink]   Runtime.getRuntime().exec(cmd)       ← BackupService.java:21

[FlowPaths]
  │  @RequestParam String dbName          ← EmployeeController.java:71
  │  backupService.backupDatabase(dbName) ← EmployeeController.java:72
  │  String cmd = "mysqldump -u root " + dbName  ← BackupService.java:20
  │  Runtime.getRuntime().exec(cmd)       ← BackupService.java:21
```

```
joern> cpg.call("exec").argument.reachableByFlows(cpg.annotation.name(".*RequestParam").parameter).p
```

---

## 漏洞 #2: 中等复杂度 ProcessBuilder 注入 (深度: 3)

**Endpoint**: `POST /api/employees/notify?recipient=foo` + `X-Message: PAYLOAD`

**Exploit**: `POST /api/employees/notify?recipient=test` with header `X-Message: hello;cat /etc/passwd`

```
[Source] @RequestParam String recipient       ← EmployeeController.java:82
         @RequestHeader("X-Message") String message
[Sink]   pb.start()                           ← NotificationService.java:26

[FlowPaths]
  │  @RequestParam String recipient       ← EmployeeController.java:82
  │  notificationService.sendNotification(recipient, message) ← EmployeeController.java:84
  │  String reportFile = "/tmp/notification_" + recipient + ".txt" ← NotificationService.java:20
  │  ProcessBuilder pb = new ProcessBuilder("/bin/sh", "-c", "echo " + message + " > " + reportFile + " && cat " + reportFile) ← NotificationService.java:22
  │  pb.start()                           ← NotificationService.java:26
```

```
joern> cpg.call.methodFullName(".*ProcessBuilder.<init>.*").lineNumber(22).argument.reachableByFlows(cpg.annotation.name(".*RequestParam").parameter).p
joern> cpg.call.methodFullName(".*ProcessBuilder.<init>.*").lineNumber(22).argument.reachableByFlows(cpg.annotation.name(".*RequestHeader").parameter).p
```

---

## 漏洞 #3: 复杂多跳调用链注入 (深度: 4)

**Endpoint**: `POST /api/employees/export` Body: `{"data":"...", "format":"PAYLOAD"}`

**Exploit**: `POST /api/employees/export` Body: `{"data":"x", "format":"csv;id"}`

```
[Source] @RequestBody Map<String, String> body ← EmployeeController.java:94
         String format = body.get("format")
[Sink]   Runtime.getRuntime().exec(cmd)        ← FormatConverter.java:19

[FlowPaths]
  │  @RequestBody Map<String, String> body ← EmployeeController.java:94
  │  String format = body.get("format")    ← EmployeeController.java:96
  │  reportService.exportReport(data, format) ← EmployeeController.java:97
  │  ExportUtil.convertData(data, format)  ← ReportService.java:18
  │  FormatConverter.convert(data, format) ← ExportUtil.java:16
  │  String cmd = script + " --format " + format + " --input '" + data + "'" ← FormatConverter.java:18
  │  Runtime.getRuntime().exec(cmd)        ← FormatConverter.java:19
```

```
joern> cpg.call.name("exec").argument.reachableByFlows(cpg.annotation.name(".*RequestBody").parameter).p
```

---

## 漏洞 #4: 事件驱动的间接注入 (深度: 5)

**Endpoint**: `POST /api/employees/{id}/audit` Cookie: `auditDetail=PAYLOAD`

**Exploit**: `POST /api/employees/1/audit` with Cookie: `auditDetail=login";id;echo "`

```
[Source] @CookieValue(value = "auditDetail", ...) String detail ← EmployeeController.java:111
[Sink]   Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd}) ← AuditLogWriter.java:18

[FlowPaths]
  │  @CookieValue String detail         ← EmployeeController.java:111
  │  departmentService.auditEmployeeAction(employee, "login", detail) ← EmployeeController.java:114
  │  eventPublisher.publishEvent(new EmployeeAuditEvent(this, employee, action, auditDetail)) ← DepartmentService.java:37-38
  │  EmployeeAuditListener.onEmployeeAudit(event) ← EmployeeAuditListener.java:21
  │  String detail = event.getAuditDetail() ← EmployeeAuditListener.java:22
  │  AuditLogWriter.writeLog(action, userName, detail) ← EmployeeAuditListener.java:23
  │  String cmd = "logger -t EmployeeAudit -p local0.info " + "\"action=" + action + " user=" + userName + " detail=" + detail + "\"" ← AuditLogWriter.java:16
  │  Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd}) ← AuditLogWriter.java:18
```

```
joern> cpg.call.name("exec").argument.reachableByFlows(cpg.annotation.name(".*EventListener").method.parameter).p
```

---

## 漏洞 #5: 深度链式验证绕过 (深度: 6)

**Endpoint**: `GET /api/employees/tasks/PAYLOAD?command=PAYLOAD`

**Exploit**: `GET /api/employees/tasks/mytask?command=id`

```
[Source] @RequestParam String command          ← EmployeeController.java:121
[Sink]   pb.start()                            ← TaskExecutor.java:21

[FlowPaths]
  │  @RequestParam String command          ← EmployeeController.java:121
  │  taskProcessor.processTask(taskName, command) ← EmployeeController.java:122
  │  TaskValidator.isSafeCommand(command)  ← TaskProcessor.java:29
  │  TaskExecutor.execute(command)         ← TaskProcessor.java:32
  │  new ProcessBuilder("/bin/sh", "-c", command) ← TaskExecutor.java:16
  │  pb.start()                            ← TaskExecutor.java:21
```

```
joern> cpg.call.methodFullName(".*ProcessBuilder.<init>.*").lineNumber(16).reachableByFlows(cpg.annotation.name(".*RequestParam").parameter).p
```

---

## 汇总

| # | Source | Source Location | Sink | Sink Location |
|---|--------|-----------------|------|---------------|
| 1 | `@RequestParam String dbName` | EmployeeController.java:71 | `Runtime.getRuntime().exec(cmd)` | BackupService.java:21 |
| 2 | `@RequestParam String recipient`<br>`@RequestHeader String message` | EmployeeController.java:82 | `pb.start()` | NotificationService.java:26 |
| 3 | `@RequestBody Map<String, String> body` | EmployeeController.java:94 | `Runtime.getRuntime().exec(cmd)` | FormatConverter.java:19 |
| 4 | `@CookieValue String detail` | EmployeeController.java:111 | `Runtime.getRuntime().exec(...)` | AuditLogWriter.java:18 |
| 5 | `@RequestParam String command` | EmployeeController.java:121 | `pb.start()` | TaskExecutor.java:21 |

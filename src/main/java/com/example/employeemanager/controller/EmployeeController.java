package com.example.employeemanager.controller;

import com.example.employeemanager.dto.EmployeeRequest;
import com.example.employeemanager.model.Employee;
import com.example.employeemanager.processor.TaskProcessor;
import com.example.employeemanager.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final BackupService backupService;
    private final NotificationService notificationService;
    private final ReportService reportService;
    private final DepartmentService departmentService;
    private final TaskProcessor taskProcessor;

    public EmployeeController(EmployeeService employeeService,
                              BackupService backupService,
                              NotificationService notificationService,
                              ReportService reportService,
                              DepartmentService departmentService,
                              TaskProcessor taskProcessor) {
        this.employeeService = employeeService;
        this.backupService = backupService;
        this.notificationService = notificationService;
        this.reportService = reportService;
        this.departmentService = departmentService;
        this.taskProcessor = taskProcessor;
    }

    /* ==================== Normal CRUD endpoints ==================== */

    @GetMapping
    public List<Employee> getAll() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Employee create(@RequestBody EmployeeRequest req) {
        Employee e = new Employee();
        e.setName(req.getName());
        e.setEmail(req.getEmail());
        e.setDepartment(req.getDepartment());
        e.setPosition(req.getPosition());
        e.setPhone(req.getPhone());
        return employeeService.createEmployee(e);
    }

    /* ==================== Vulnerable endpoints ==================== */

    /**
     * VULN #1 — Direct injection via @RequestParam (depth: 2)
     * GET /api/employees/backup?dbName=test;id
     */
    @GetMapping("/backup")
    public Map<String, String> backup(@RequestParam String dbName) throws IOException {
        String result = backupService.backupDatabase(dbName);
        return Map.of("output", result);
    }

    /**
     * VULN #2 — Injection via @RequestParam + @RequestHeader (depth: 3)
     * POST /api/employees/notify?recipient=foo
     * Header: X-Message: hello;cat /etc/passwd
     */
    @PostMapping("/notify")
    public Map<String, String> notify(@RequestParam String recipient,
                                      @RequestHeader("X-Message") String message) throws IOException {
        String result = notificationService.sendNotification(recipient, message);
        return Map.of("output", result);
    }

    /**
     * VULN #3 — Injection via @RequestBody field (depth: 4)
     * POST /api/employees/export
     * Body: {"data":"...", "format":"csv;whoami"}
     */
    @PostMapping("/export")
    public Map<String, String> export(@RequestBody Map<String, String> body) throws IOException {
        String data = body.get("data");
        String format = body.get("format");
        String result = reportService.exportReport(data, format);
        return Map.of("output", result);
    }

    /**
     * VULN #4 — Injection via @CookieValue (depth: 5)
     * POST /api/employees/1/audit
     * Cookie: auditDetail=payload;id
     */
    @PostMapping("/{id}/audit")
    public ResponseEntity<Void> audit(@PathVariable Long id,
                                      @CookieValue(value = "auditDetail", defaultValue = "login") String detail) {
        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        departmentService.auditEmployeeAction(employee, "login", detail);
        return ResponseEntity.ok().build();
    }

    /**
     * VULN #5 — Injection via @PathVariable (depth: 6)
     * GET /api/employees/tasks/run/taskname;id
     */
    @GetMapping("/tasks/{taskName}")
    public Map<String, String> runTask(@PathVariable String taskName,
                                       @RequestParam String command) throws IOException {
        String result = taskProcessor.processTask(taskName, command);
        return Map.of("output", result);
    }
}

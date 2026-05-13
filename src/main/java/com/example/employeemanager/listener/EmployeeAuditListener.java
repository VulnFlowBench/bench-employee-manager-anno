package com.example.employeemanager.listener;

import com.example.employeemanager.event.EmployeeAuditEvent;
import com.example.employeemanager.util.AuditLogWriter;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Listens for employee audit events and writes audit logs.
 */
@Component
public class EmployeeAuditListener {

    /**
     * VULN #4 — Event-driven indirect injection (depth: 5).
     * Flow: Controller → DepartmentService → publishEvent → Listener → AuditLogWriter → exec
     */
    @EventListener
    public void onEmployeeAudit(EmployeeAuditEvent event) throws IOException {
        String detail = event.getAuditDetail();
        AuditLogWriter.writeLog(event.getAction(), event.getEmployee().getName(), detail);
    }
}

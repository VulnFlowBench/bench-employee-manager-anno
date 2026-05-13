package com.example.employeemanager.event;

import com.example.employeemanager.model.Employee;
import org.springframework.context.ApplicationEvent;

public class EmployeeAuditEvent extends ApplicationEvent {

    private final Employee employee;
    private final String action;
    private final String auditDetail;

    public EmployeeAuditEvent(Object source, Employee employee, String action, String auditDetail) {
        super(source);
        this.employee = employee;
        this.action = action;
        this.auditDetail = auditDetail;
    }

    public Employee getEmployee() {
        return employee;
    }

    public String getAction() {
        return action;
    }

    public String getAuditDetail() {
        return auditDetail;
    }
}

package com.example.employeemanager.service;

import com.example.employeemanager.event.EmployeeAuditEvent;
import com.example.employeemanager.model.Employee;
import com.example.employeemanager.repository.EmployeeRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for department-related employee operations.
 */
@Service
public class DepartmentService {

    private final EmployeeRepository employeeRepository;
    private final ApplicationEventPublisher eventPublisher;

    public DepartmentService(EmployeeRepository employeeRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.employeeRepository = employeeRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department);
    }

    /**
     * Audits an employee action by publishing an event.
     * The auditDetail parameter flows through to the listener (Vuln #4).
     */
    public void auditEmployeeAction(Employee employee, String action, String auditDetail) {
        EmployeeAuditEvent event = new EmployeeAuditEvent(this, employee, action, auditDetail);
        eventPublisher.publishEvent(event);
    }
}

package com.example.employeemanager.validator;

import org.springframework.stereotype.Component;

/**
 * Validates scheduled task names against a whitelist pattern.
 * Only checks that the name is not empty — the actual command parameter is NOT validated.
 */
@Component
public class TaskValidator {

    public boolean isValidTaskName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * Intended to validate the command, but only checks length, not content.
     * This gives a false sense of security.
     */
    public boolean isSafeCommand(String cmd) {
        return cmd != null && cmd.length() < 500;
    }
}

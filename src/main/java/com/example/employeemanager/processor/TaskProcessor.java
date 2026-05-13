package com.example.employeemanager.processor;

import com.example.employeemanager.validator.TaskValidator;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Processes scheduled maintenance tasks.
 */
@Component
public class TaskProcessor {

    private final TaskValidator taskValidator;

    public TaskProcessor(TaskValidator taskValidator) {
        this.taskValidator = taskValidator;
    }

    /**
     * VULN #5 — Deepest chain with validation bypass (depth: 6).
     * Validates task name and command length but not command content,
     * then delegates to TaskExecutor which shells out.
     */
    public String processTask(String taskName, String command) throws IOException {
        if (!taskValidator.isValidTaskName(taskName)) {
            throw new IllegalArgumentException("Invalid task name");
        }
        if (!taskValidator.isSafeCommand(command)) {
            throw new IllegalArgumentException("Command too long");
        }
        return TaskExecutor.execute(command);
    }
}

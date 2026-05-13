package com.example.employeemanager.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Writes audit logs via the system logger utility.
 */
public class AuditLogWriter {

    /**
     * VULN #4 (sink) — User-controlled detail reaches shell command.
     */
    public static void writeLog(String action, String userName, String detail) throws IOException {
        String cmd = "logger -t EmployeeAudit -p local0.info " +
                     "\"action=" + action + " user=" + userName + " detail=" + detail + "\"";
        Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", cmd});
        try {
            process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

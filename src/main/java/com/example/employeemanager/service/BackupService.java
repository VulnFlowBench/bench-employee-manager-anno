package com.example.employeemanager.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Backup & restore service for employee data.
 */
@Service
public class BackupService {

    /**
     * VULN #1 — Simple direct command injection (depth: 2).
     * User-supplied dbName is concatenated directly into a shell command.
     */
    public String backupDatabase(String dbName) throws IOException {
        String cmd = "mysqldump -u root " + dbName;
        Process process = Runtime.getRuntime().exec(cmd);
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }
        return output.toString();
    }
}

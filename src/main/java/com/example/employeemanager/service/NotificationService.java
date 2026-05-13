package com.example.employeemanager.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Notification service that sends emails and generates delivery reports.
 */
@Service
public class NotificationService {

    /**
     * VULN #2 — Medium complexity via ProcessBuilder (depth: 3).
     * User input flows through this service method into ProcessBuilder.
     */
    public String sendNotification(String recipient, String message) throws IOException {
        String reportFile = "/tmp/notification_" + recipient + ".txt";

        ProcessBuilder pb = new ProcessBuilder(
                "/bin/sh", "-c",
                "echo " + message + " > " + reportFile + " && cat " + reportFile
        );
        Process process = pb.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }
        return output.toString();
    }
}

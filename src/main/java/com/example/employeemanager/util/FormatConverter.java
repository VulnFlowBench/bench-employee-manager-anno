package com.example.employeemanager.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Low-level format converter that shells out to external tools.
 */
public class FormatConverter {

    /**
     * VULN #3 — Complex multi-hop injection (depth: 4).
     * Flow: Controller → ReportService → ExportUtil → FormatConverter → exec
     */
    public static String convert(String data, String format) throws IOException {
        String script = "/opt/tools/convert.sh";
        String cmd = script + " --format " + format + " --input '" + data + "'";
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

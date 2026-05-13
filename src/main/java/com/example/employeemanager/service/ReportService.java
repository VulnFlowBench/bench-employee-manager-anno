package com.example.employeemanager.service;

import com.example.employeemanager.util.ExportUtil;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Service for generating employee reports in various formats.
 */
@Service
public class ReportService {

    /**
     * Delegates format conversion to ExportUtil (part of Vuln #3 chain).
     */
    public String exportReport(String data, String format) throws IOException {
        return ExportUtil.convertData(data, format);
    }
}

package com.example.employeemanager.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Utility for exporting employee data to various formats.
 */
public class ExportUtil {

    /**
     * Delegates to FormatConverter for the actual conversion.
     */
    public static String convertData(String data, String format) throws IOException {
        return FormatConverter.convert(data, format);
    }
}

package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.LogEntry;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * LogParser Service is a component responsible for parsing CSV log files.
 * 
 * The service's logic is straightforward: 
 * - it reads the log file line by line and 
 * - converts each line into a LogEntry object.
 * 
 * @author Madhusudhan Konda
 */

@Service
public class LogParser {
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Parses a CSV log file and returns a list of LogEntry objects.
     * Expected CSV format: timestamp,job_description,status,process_id
     * 
     * @param filePath the path to the log file
     * @return list of parsed log entries
     * @throws IOException if file reading fails
     */
    public List<LogEntry> parseLogFile(String filePath) throws IOException {
        List<LogEntry> logEntries = new ArrayList<>();
        
        // Read the file line by line
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    // Parse the line into a LogEntry object - call the helper method
                    LogEntry entry = parseLine(line);
                    if (entry != null) {
                        logEntries.add(entry);
                    }
                } catch (Exception e) {
                    System.err.printf("Error parsing line %d: %s - %s%n", lineNumber, line, e.getMessage());
                }
            }
        }
        
        return logEntries;
    }

    /**
     * Helper method that parses a single CSV line into a LogEntry object.
     * 
     * @param line the CSV line to parse
     * @return LogEntry object or null if parsing fails
     */
    private LogEntry parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        // Split by comma, handling potential spaces
        String[] parts = line.split(",");

        // Validate the number of parts
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid CSV - expected 4 columns, but got " + parts.length);
        }

        try {
            // Parse each part into the corresponding LogEntry fields
            LocalTime timestamp = LocalTime.parse(parts[0].trim(), TIME_FORMATTER);
            String jobDescription = parts[1].trim();
            String status = parts[2].trim().toUpperCase();
            String processId = parts[3].trim();

            // Validate status - the status must be either START or END
            if (!status.equals("START") && !status.equals("END")) {
                throw new IllegalArgumentException("Invalid status: " + status + ". Expected START or END");
            }

            return new LogEntry(timestamp, jobDescription, status, processId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse line: " + line, e);
        }
    }
}

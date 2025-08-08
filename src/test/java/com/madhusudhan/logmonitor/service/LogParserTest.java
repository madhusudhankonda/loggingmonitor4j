package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.LogEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Test class for LogParser
// @TODO: Add more test cases to cover edge cases and error handling
class LogParserTest {

    private LogParser logParser;

    @BeforeEach
    void setUp() {
        logParser = new LogParser();
    }

    @Test
    void testParseValidLogFile(@TempDir Path tempDir) throws IOException {
        // Create a temporary log file with valid entries
        Path logFile = tempDir.resolve("test.log");
        String logContent = "09:12:30,Data Processing Task,START,46578\n" +
                           "09:15:45,Data Processing Task,END,46578\n" +
                           "09:20:10,Email Service,START,47821\n" +
                           "09:23:20,Email Service,END,47821";
        Files.write(logFile, logContent.getBytes());

        // Parse the file
        List<LogEntry> entries = logParser.parseLogFile(logFile.toString());

        // Verify results
        assertEquals(4, entries.size());
        
        LogEntry firstEntry = entries.get(0);
        assertEquals(LocalTime.of(9, 12, 30), firstEntry.getTimestamp());
        assertEquals("Data Processing Task", firstEntry.getJobDescription());
        assertEquals("START", firstEntry.getStatus());
        assertEquals("46578", firstEntry.getProcessId());
    }

    @Test
    void testParseLogFileWithInvalidLines(@TempDir Path tempDir) throws IOException {
        // Create a log file with some invalid lines
        Path logFile = tempDir.resolve("test_invalid.log");
        String logContent = "09:12:30,Valid Task,START,46578\n" +
                           "invalid line with wrong format\n" +
                           "09:15:45,Valid Task,END,46578\n" +
                           "09:20:10,Invalid Task,INVALID_STATUS,47821\n";
        Files.write(logFile, logContent.getBytes());

        // Parse the file (should handle errors gracefully)
        List<LogEntry> entries = logParser.parseLogFile(logFile.toString());

        // Should only parse valid lines
        assertEquals(2, entries.size());
        assertEquals("START", entries.get(0).getStatus());
        assertEquals("END", entries.get(1).getStatus());
    }
}

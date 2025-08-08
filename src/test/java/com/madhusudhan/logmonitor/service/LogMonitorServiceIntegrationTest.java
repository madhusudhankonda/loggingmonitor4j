package com.madhusudhan.logmonitor.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LogMonitorServiceIntegrationTest {

    @Autowired
    private LogMonitorService logMonitorService;

    @Test
    void testCompleteLogMonitoringWorkflow(@TempDir Path tempDir) throws IOException {
        // Create a comprehensive test log file
        Path logFile = tempDir.resolve("integration_test.log");
        String logContent = 
            "09:12:30,Quick Task,START,46578\n" +
            "09:15:30,Quick Task,END,46578\n" +          // 3 minutes - normal
            "09:20:10,Medium Task,START,47821\n" +
            "09:27:20,Medium Task,END,47821\n" +         // 7 minutes - warning
            "09:30:00,Slow Task,START,48102\n" +
            "09:45:15,Slow Task,END,48102\n" +           // 15 minutes - error
            "10:00:00,Another Quick Task,START,49123\n" +
            "10:02:30,Another Quick Task,END,49123\n";   // 2.5 minutes - normal

        Files.write(logFile, logContent.getBytes());

        // Execute log monitoring
        LogMonitorService.MonitoringReport report = logMonitorService.monitorLogFile(logFile.toString());

        // Verify overall results
        assertEquals(8, report.getTotalLogEntries());
        assertEquals(4, report.getCompletedJobs().size());

        // Verify alert summary
        AlertService.AlertSummary summary = report.getAlertSummary();
        assertEquals(2, summary.getNormalCount());   // Quick Task, Another Quick Task
        assertEquals(1, summary.getWarningCount());  // Medium Task
        assertEquals(1, summary.getErrorCount());    // Slow Task

        // Verify report status methods
        assertTrue(report.hasErrors());
        assertTrue(report.hasWarnings());
    }

    @Test
    void testLogMonitoringWithNonExistentFile() {
        // Test with non-existent file
        assertThrows(IOException.class, () -> {
            logMonitorService.monitorLogFile("/path/to/non/existent/file.log");
        });
    }
}

package com.madhusudhan.logmonitor.demo;

import com.madhusudhan.logmonitor.service.LogMonitorService;
import com.madhusudhan.logmonitor.service.AlertService;
import com.madhusudhan.logmonitor.model.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Demonstration test that shows how our application processes the updated logs.log file.
 * This test analyzes the real log data and shows the monitoring results.
 */
@SpringBootTest
@ActiveProfiles("test")
class RealLogFileAnalysisTest {

    @Autowired
    private LogMonitorService logMonitorService;

    @Test
    void analyzeRealLogFile() throws IOException {
        System.out.println("\n=== ANALYZING REAL LOG FILE ===");
        
        // Process the actual logs.log file
        LogMonitorService.MonitoringReport report = logMonitorService.monitorLogFile("logs.log");
        
        // Print comprehensive analysis
        System.out.printf("Total log entries processed: %d%n", report.getTotalLogEntries());
        System.out.printf("Completed jobs tracked: %d%n", report.getCompletedJobs().size());
        
        AlertService.AlertSummary summary = report.getAlertSummary();
        System.out.printf("Normal jobs (≤5 min): %d%n", summary.getNormalCount());
        System.out.printf("Warning jobs (5-10 min): %d%n", summary.getWarningCount());
        System.out.printf("Error jobs (>10 min): %d%n", summary.getErrorCount());
        
        // Analyze job patterns
        analyzeJobPatterns(report.getCompletedJobs());
        
        // Verify we have data to work with
        assertTrue(report.getTotalLogEntries() > 0, "Should have processed log entries");
        assertTrue(report.getCompletedJobs().size() > 0, "Should have completed jobs");
        
        System.out.println("\n=== ANALYSIS COMPLETE ===\n");
    }
    
    private void analyzeJobPatterns(List<JobExecution> jobs) {
        System.out.println("\n--- Job Pattern Analysis ---");
        
        // Group by job type
        long scheduledTasks = jobs.stream()
            .filter(job -> job.getJobDescription().startsWith("scheduled task"))
            .count();
        
        long backgroundJobs = jobs.stream()
            .filter(job -> job.getJobDescription().startsWith("background job"))
            .count();
        
        System.out.printf("Scheduled tasks: %d%n", scheduledTasks);
        System.out.printf("Background jobs: %d%n", backgroundJobs);
        
        // Find longest and shortest jobs
        JobExecution longestJob = jobs.stream()
            .max((j1, j2) -> Long.compare(j1.getDurationInMinutes(), j2.getDurationInMinutes()))
            .orElse(null);
        
        JobExecution shortestJob = jobs.stream()
            .min((j1, j2) -> Long.compare(j1.getDurationInMinutes(), j2.getDurationInMinutes()))
            .orElse(null);
        
        if (longestJob != null) {
            System.out.printf("Longest job: %s (PID: %s) - %d minutes%n", 
                longestJob.getJobDescription(), longestJob.getProcessId(), longestJob.getDurationInMinutes());
        }
        
        if (shortestJob != null) {
            System.out.printf("Shortest job: %s (PID: %s) - %d minutes%n", 
                shortestJob.getJobDescription(), shortestJob.getProcessId(), shortestJob.getDurationInMinutes());
        }
        
        // Calculate average duration
        double avgDuration = jobs.stream()
            .mapToLong(JobExecution::getDurationInMinutes)
            .average()
            .orElse(0.0);
        
        System.out.printf("Average job duration: %.1f minutes%n", avgDuration);
    }
}

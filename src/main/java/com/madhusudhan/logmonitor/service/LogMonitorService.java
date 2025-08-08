package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import com.madhusudhan.logmonitor.model.LogEntry;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * Main service that orchestrates log monitoring operations.
 * Coordinates between LogParser, JobTracker, and AlertService to provide complete log monitoring functionality.
 */
@Service
public class LogMonitorService {

    private final LogParser logParser;
    private final JobTracker jobTracker;
    private final AlertService alertService;

    public LogMonitorService(LogParser logParser, JobTracker jobTracker, AlertService alertService) {
        this.logParser = logParser;
        this.jobTracker = jobTracker;
        this.alertService = alertService;
    }

    /**
     * Monitors a log file and generates a comprehensive report.
     * This is the main entry point for log monitoring functionality.
     * 
     * @param logFilePath path to the log file to monitor
     * @return monitoring report with job statistics and alerts
     * @throws IOException if log file cannot be read
     */
    public MonitoringReport monitorLogFile(String logFilePath) throws IOException {
        System.out.println("=== Log Monitoring Report ===");
        System.out.printf("Processing log file: %s%n%n", logFilePath);

        // Step 1: Parse the log file
        List<LogEntry> logEntries = logParser.parseLogFile(logFilePath);
        System.out.printf("Parsed %d log entries%n", logEntries.size());

        // Step 2: Track job executions
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);
        System.out.printf("Tracked %d completed jobs%n", completedJobs.size());

        if (jobTracker.getActiveJobCount() > 0) {
            System.out.printf("Warning: %d jobs are still active (never ended)%n", jobTracker.getActiveJobCount());
        }

        System.out.println("\n=== Job Execution Details ===");

        // Step 3: Generate alerts and report
        AlertService.AlertSummary alertSummary = alertService.processAlerts(completedJobs);

        System.out.println("\n=== Summary ===");
        System.out.println(alertSummary);

        return new MonitoringReport(logEntries.size(), completedJobs, alertSummary);
    }

    /**
     * Represents the result of a monitoring operation.
     */
    public static class MonitoringReport {
        private final int totalLogEntries;
        private final List<JobExecution> completedJobs;
        private final AlertService.AlertSummary alertSummary;

        public MonitoringReport(int totalLogEntries, List<JobExecution> completedJobs, 
                              AlertService.AlertSummary alertSummary) {
            this.totalLogEntries = totalLogEntries;
            this.completedJobs = completedJobs;
            this.alertSummary = alertSummary;
        }

        public int getTotalLogEntries() {
            return totalLogEntries;
        }

        public List<JobExecution> getCompletedJobs() {
            return completedJobs;
        }

        public AlertService.AlertSummary getAlertSummary() {
            return alertSummary;
        }

        /**
         * Checks if any errors were detected during monitoring.
         */
        public boolean hasErrors() {
            return alertSummary.getErrorCount() > 0;
        }

        /**
         * Checks if any warnings were detected during monitoring.
         */
        public boolean hasWarnings() {
            return alertSummary.getWarningCount() > 0;
        }
    }
}

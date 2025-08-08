package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import com.madhusudhan.logmonitor.model.LogEntry;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/**
 * The LogMonitorService is the main service that orchestrates the entire log monitring operations.
 * 
 * It 
 * - coordinates between LogParser, JobTracker, and AlertService 
 * - Provides complete log monitoring functionality.
 */

 
@Service
public class LogMonitorService {

    Logger logger = Logger.getLogger(LogMonitorService.class.getName());

    // Dependencies for parsing logs, tracking jobs, and generating alerts
    private final LogParser logParser;
    private final JobTracker jobTracker;
    private final AlertService alertService;

    /**
     * Constructor to inject dependencies.
     * 
     * @param logParser the service responsible for parsing log files
     * @param jobTracker the service responsible for tracking job executions
     * @param alertService the service responsible for generating alerts based on job durations
     */
    public LogMonitorService(LogParser logParser, JobTracker jobTracker, AlertService alertService) {
        this.logParser = logParser;
        this.jobTracker = jobTracker;
        this.alertService = alertService;
    }

    /**
     * This is the main entry point for log monitoring functionality.
     * Monitors a log file and generates a comprehensive report.
     * 
     * @param logFilePath path to the log file to monitor - local file path
     * @return monitoring report with job statistics and alerts
     * @throws IOException if log file cannot be read
     */
    public MonitoringReport monitorLogFile(String logFilePath) throws IOException {
        logger.info("=== Log Monitoring Report ===");
        logger.info(String.format("Processing log file: %s%n%n", logFilePath));

        // Step 1: Parse the log file
        List<LogEntry> logEntries = logParser.parseLogFile(logFilePath);
        logger.info(String.format("Parsed %d log entries%n", logEntries.size()));

        // Step 2: Track job executions
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);
        logger.info(String.format("Tracked %d completed jobs%n", completedJobs.size()));

        if (jobTracker.getActiveJobCount() > 0) {
            logger.warning(String.format("Warning: %d jobs are still active (never ended)%n", jobTracker.getActiveJobCount()));
        }

        logger.info("\n=== Job Execution Details ===");

        // Step 3: Generate alerts and report
        AlertService.AlertSummary alertSummary = alertService.processAlerts(completedJobs);

        logger.info("\n=== Summary ===");
        logger.info(alertSummary.toString());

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

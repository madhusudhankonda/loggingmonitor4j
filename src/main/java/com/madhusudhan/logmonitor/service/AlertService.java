package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Logger;

/**
 * Ths is the service responsible for generating alerts based on our job execution durations.
 * 
 * Generates:
 * - Warnings for jobs exceeding 5 minutes and 
 * - Errors for jobs exceeding 10 minutes.
 */
@Service
public class AlertService {

    private static final long WARNING_THRESHOLD_MINUTES = 5;
    private static final long ERROR_THRESHOLD_MINUTES = 10;

    /**
     * Processes completed job executions and generates appropriate alerts.
     * 
     * @param completedJobs list of completed job executions
     * @return summary of alerts generated
     */
    public AlertSummary processAlerts(List<JobExecution> completedJobs) {
        AlertSummary summary = new AlertSummary();
        
        for (JobExecution job : completedJobs) {
            if (!job.isComplete()) {
                continue; // Skip incomplete jobs - we don't generate alerts for them
            }
            
            long durationMinutes = job.getDurationInMinutes();
            
            // Generate alerts based on duration thresholds
            if (durationMinutes > ERROR_THRESHOLD_MINUTES) {
                generateErrorAlert(job, durationMinutes);
                summary.incrementErrorCount();
            } else if (durationMinutes > WARNING_THRESHOLD_MINUTES) {
                generateWarningAlert(job, durationMinutes);
                summary.incrementWarningCount();
            } else {
                generateInfoAlert(job, durationMinutes);
                summary.incrementNormalCount();
            }
        }
        
        return summary;
    }

    /**
     * Generates an error alert for jobs exceeding 10 minutes.
     */
    private void generateErrorAlert(JobExecution job, long durationMinutes) {
        System.err.println(String.format(
            "ERROR: Job '%s' (PID: %s) took %d minutes (threshold: %d). Start: %s, End: %s",
            job.getJobDescription(),
            job.getProcessId(),
            durationMinutes,
            ERROR_THRESHOLD_MINUTES,
            job.getStartTime(),
            job.getEndTime()
        ));
    }

    //Generates a warning alert for jobs exceeding 5 minutes but under 10 minutes.
     
    private void generateWarningAlert(JobExecution job, long durationMinutes) {
        System.out.println(String.format(
            "WARNING: Job '%s' (PID: %s) took %d minutes (threshold: %d). Start: %s, End: %s",
            job.getJobDescription(),
            job.getProcessId(),
            durationMinutes,
            WARNING_THRESHOLD_MINUTES,
            job.getStartTime(),
            job.getEndTime()
        ));
    }

    //Generates an info alert for jobs completing within normal time.
    private void generateInfoAlert(JobExecution job, long durationMinutes) {
        System.out.println(String.format(
            "INFO: Job '%s' (PID: %s) completed successfully in %d minutes. Start: %s, End: %s",
            job.getJobDescription(),
            job.getProcessId(),
            durationMinutes,
            job.getStartTime(),
            job.getEndTime()
        ));
    }

    //Inner class to track alert summary statistics.
    public static class AlertSummary {
        private int warningCount = 0;
        private int errorCount = 0;
        private int normalCount = 0;

        public void incrementWarningCount() {
            warningCount++;
        }

        public void incrementErrorCount() {
            errorCount++;
        }

        public void incrementNormalCount() {
            normalCount++;
        }

        public int getWarningCount() {
            return warningCount;
        }

        public int getErrorCount() {
            return errorCount;
        }

        public int getNormalCount() {
            return normalCount;
        }

        public int getTotalJobs() {
            return warningCount + errorCount + normalCount;
        }

        @Override
        public String toString() {
            return String.format("Alert Summary: %d TOTAL jobs, %d NORMAL, %d WARNINGS, %d ERRORS",
                    getTotalJobs(), normalCount, warningCount, errorCount);
        }
    }
}

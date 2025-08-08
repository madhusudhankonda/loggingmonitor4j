package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlertServiceTest {

    private AlertService alertService;

    @BeforeEach
    void setUp() {
        alertService = new AlertService();
    }

    @Test
    void testNormalJobExecution() {
        // Create a job that completes within normal time (< 5 minutes)
        JobExecution job = new JobExecution("12345", "Quick Job");
        job.setStartTime(LocalTime.of(9, 0, 0));
        job.setEndTime(LocalTime.of(9, 3, 0)); // 3 minutes

        List<JobExecution> jobs = Arrays.asList(job);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results
        assertEquals(1, summary.getNormalCount());
        assertEquals(0, summary.getWarningCount());
        assertEquals(0, summary.getErrorCount());
        assertEquals(1, summary.getTotalJobs());
    }

    @Test
    void testWarningJobExecution() {
        // Create a job that triggers a warning (> 5 minutes, < 10 minutes)
        JobExecution job = new JobExecution("12345", "Medium Job");
        job.setStartTime(LocalTime.of(9, 0, 0));
        job.setEndTime(LocalTime.of(9, 7, 0)); // 7 minutes

        List<JobExecution> jobs = Arrays.asList(job);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results
        assertEquals(0, summary.getNormalCount());
        assertEquals(1, summary.getWarningCount());
        assertEquals(0, summary.getErrorCount());
        assertEquals(1, summary.getTotalJobs());
    }

    @Test
    void testErrorJobExecution() {
        // Create a job that triggers an error (> 10 minutes)
        JobExecution job = new JobExecution("12345", "Slow Job");
        job.setStartTime(LocalTime.of(9, 0, 0));
        job.setEndTime(LocalTime.of(9, 15, 0)); // 15 minutes

        List<JobExecution> jobs = Arrays.asList(job);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results
        assertEquals(0, summary.getNormalCount());
        assertEquals(0, summary.getWarningCount());
        assertEquals(1, summary.getErrorCount());
        assertEquals(1, summary.getTotalJobs());
    }

    @Test
    void testMixedJobExecutions() {
        // Create multiple jobs with different durations
        JobExecution normalJob = new JobExecution("12345", "Normal Job");
        normalJob.setStartTime(LocalTime.of(9, 0, 0));
        normalJob.setEndTime(LocalTime.of(9, 2, 0)); // 2 minutes

        JobExecution warningJob = new JobExecution("67890", "Warning Job");
        warningJob.setStartTime(LocalTime.of(9, 10, 0));
        warningJob.setEndTime(LocalTime.of(9, 18, 0)); // 8 minutes

        JobExecution errorJob = new JobExecution("11111", "Error Job");
        errorJob.setStartTime(LocalTime.of(9, 20, 0));
        errorJob.setEndTime(LocalTime.of(9, 35, 0)); // 15 minutes

        List<JobExecution> jobs = Arrays.asList(normalJob, warningJob, errorJob);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results
        assertEquals(1, summary.getNormalCount());
        assertEquals(1, summary.getWarningCount());
        assertEquals(1, summary.getErrorCount());
        assertEquals(3, summary.getTotalJobs());
    }

    @Test
    void testIncompleteJobsAreSkipped() {
        // Create an incomplete job (no end time)
        JobExecution incompleteJob = new JobExecution("12345", "Incomplete Job");
        incompleteJob.setStartTime(LocalTime.of(9, 0, 0));
        // No end time set

        List<JobExecution> jobs = Arrays.asList(incompleteJob);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results - incomplete jobs should be skipped
        assertEquals(0, summary.getNormalCount());
        assertEquals(0, summary.getWarningCount());
        assertEquals(0, summary.getErrorCount());
        assertEquals(0, summary.getTotalJobs());
    }

    @Test
    void testBoundaryConditions() {
        // Test exactly 5 minutes (should be normal)
        JobExecution exactlyFiveMinutes = new JobExecution("12345", "5 Minute Job");
        exactlyFiveMinutes.setStartTime(LocalTime.of(9, 0, 0));
        exactlyFiveMinutes.setEndTime(LocalTime.of(9, 5, 0)); // Exactly 5 minutes

        // Test exactly 10 minutes (should be warning)
        JobExecution exactlyTenMinutes = new JobExecution("67890", "10 Minute Job");
        exactlyTenMinutes.setStartTime(LocalTime.of(9, 10, 0));
        exactlyTenMinutes.setEndTime(LocalTime.of(9, 20, 0)); // Exactly 10 minutes

        List<JobExecution> jobs = Arrays.asList(exactlyFiveMinutes, exactlyTenMinutes);

        // Process alerts
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        // Verify results
        assertEquals(1, summary.getNormalCount()); // 5 minutes is still normal
        assertEquals(1, summary.getWarningCount()); // 10 minutes is warning, not error
        assertEquals(0, summary.getErrorCount());
        assertEquals(2, summary.getTotalJobs());
    }

    @Test
    void testAlertSummaryToString() {
        JobExecution normalJob = new JobExecution("12345", "Normal Job");
        normalJob.setStartTime(LocalTime.of(9, 0, 0));
        normalJob.setEndTime(LocalTime.of(9, 2, 0));

        JobExecution warningJob = new JobExecution("67890", "Warning Job");
        warningJob.setStartTime(LocalTime.of(9, 10, 0));
        warningJob.setEndTime(LocalTime.of(9, 18, 0));

        List<JobExecution> jobs = Arrays.asList(normalJob, warningJob);
        AlertService.AlertSummary summary = alertService.processAlerts(jobs);

        String summaryString = summary.toString();
        assertTrue(summaryString.contains("2 total jobs"));
        assertTrue(summaryString.contains("1 normal"));
        assertTrue(summaryString.contains("1 warnings"));
        assertTrue(summaryString.contains("0 errors"));
    }
}

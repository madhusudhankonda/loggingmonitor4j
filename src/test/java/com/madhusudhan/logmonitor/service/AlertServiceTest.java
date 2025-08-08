package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Simple test cases
// @TODO: We can add more test cases
class AlertServiceTest {

    private AlertService alertService;

    @BeforeEach
    void setUp() {
        alertService = new AlertService();
    }

    @Test
    void testMixedJobExecutions() {
        // Create jobs with different durations to test all alert levels

        // Normal job (2 minutes)
        JobExecution normalJob = new JobExecution("12345", "Normal Job");
        normalJob.setStartTime(LocalTime.of(9, 0, 0));
        normalJob.setEndTime(LocalTime.of(9, 2, 0)); // 2 minutes

        // Warning job (8 minutes)
        JobExecution warningJob = new JobExecution("67890", "Warning Job");
        warningJob.setStartTime(LocalTime.of(9, 10, 0));
        warningJob.setEndTime(LocalTime.of(9, 18, 0)); // 8 minutes

        // Error job (15 minutes)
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
}

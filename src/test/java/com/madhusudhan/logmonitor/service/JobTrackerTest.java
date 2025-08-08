package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import com.madhusudhan.logmonitor.model.LogEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JobTrackerTest {

    private JobTracker jobTracker;

    @BeforeEach
    void setUp() {
        jobTracker = new JobTracker();
    }

    @Test
    void testTrackCompleteJob() {
        // Create log entries for a complete job
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 0, 0), "Test Job", "START", "12345"),
                new LogEntry(LocalTime.of(9, 5, 0), "Test Job", "END", "12345")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results
        assertEquals(1, completedJobs.size());
        assertEquals(0, jobTracker.getActiveJobCount());

        JobExecution job = completedJobs.get(0);
        assertEquals("12345", job.getProcessId());
        assertEquals("Test Job", job.getJobDescription());
        assertEquals(LocalTime.of(9, 0, 0), job.getStartTime());
        assertEquals(LocalTime.of(9, 5, 0), job.getEndTime());
        assertEquals(5, job.getDurationInMinutes());
        assertTrue(job.isComplete());
    }

    @Test
    void testTrackMultipleJobs() {
        // Create log entries for multiple jobs
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 0, 0), "Job 1", "START", "12345"),
                new LogEntry(LocalTime.of(9, 2, 0), "Job 2", "START", "67890"),
                new LogEntry(LocalTime.of(9, 3, 0), "Job 1", "END", "12345"),
                new LogEntry(LocalTime.of(9, 8, 0), "Job 2", "END", "67890")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results
        assertEquals(2, completedJobs.size());
        assertEquals(0, jobTracker.getActiveJobCount());

        // Find jobs by process ID
        JobExecution job1 = completedJobs.stream()
                .filter(job -> "12345".equals(job.getProcessId()))
                .findFirst().orElse(null);
        JobExecution job2 = completedJobs.stream()
                .filter(job -> "67890".equals(job.getProcessId()))
                .findFirst().orElse(null);

        assertNotNull(job1);
        assertNotNull(job2);

        assertEquals(3, job1.getDurationInMinutes());
        assertEquals(6, job2.getDurationInMinutes());
    }

    @Test
    void testTrackJobWithoutEnd() {
        // Create log entries for a job that starts but never ends
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 0, 0), "Incomplete Job", "START", "12345")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results
        assertEquals(0, completedJobs.size()); // No completed jobs
        assertEquals(0, jobTracker.getActiveJobCount()); // Should be handled as incomplete
    }

    @Test
    void testTrackJobWithoutStart() {
        // Create log entries for a job that ends but never started
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 5, 0), "Orphan Job", "END", "12345")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results
        assertEquals(0, completedJobs.size()); // No completed jobs
        assertEquals(0, jobTracker.getActiveJobCount());
    }

    @Test
    void testTrackJobsWithDayRollover() {
        // Create log entries where end time is "before" start time (next day)
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(23, 50, 0), "Overnight Job", "START", "12345"),
                new LogEntry(LocalTime.of(1, 10, 0), "Overnight Job", "END", "12345")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results
        assertEquals(1, completedJobs.size());
        JobExecution job = completedJobs.get(0);
        
        // Should handle day rollover: 1:10 + 24:00 - 23:50 = 1:20 = 80 minutes
        assertEquals(80, job.getDurationInMinutes());
    }

    @Test
    void testTrackJobsWithDuplicateProcessIds() {
        // Create log entries with duplicate process IDs (should generate warnings)
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 0, 0), "Job 1", "START", "12345"),
                new LogEntry(LocalTime.of(9, 2, 0), "Job 2", "START", "12345"), // Duplicate PID
                new LogEntry(LocalTime.of(9, 5, 0), "Job 2", "END", "12345")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Should still track the completed job
        assertEquals(1, completedJobs.size());
        JobExecution job = completedJobs.get(0);
        assertEquals("Job 2", job.getJobDescription());
        assertEquals(3, job.getDurationInMinutes());
    }
}

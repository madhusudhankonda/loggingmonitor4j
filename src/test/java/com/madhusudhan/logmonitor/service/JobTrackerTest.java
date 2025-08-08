package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import com.madhusudhan.logmonitor.model.LogEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// @TODO add more tests
class JobTrackerTest {

    private JobTracker jobTracker;

    @BeforeEach
    void setUp() {
        jobTracker = new JobTracker();
    }

    @Test
    void testTrackCompleteJobs() {
        // Create log entries for multiple complete jobs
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

        // check job details
        assertNotNull(job1);
        assertNotNull(job2);
        assertEquals(3, job1.getDurationInMinutes());
        assertEquals(6, job2.getDurationInMinutes());
        assertTrue(job1.isComplete());
        assertTrue(job2.isComplete());
    }

    @Test
    void testTrackIncompleteJobs() {
        // Create log entries with incomplete jobs 
        // (start without end, end without start)
        List<LogEntry> logEntries = Arrays.asList(
                new LogEntry(LocalTime.of(9, 0, 0), "Incomplete Job", "START", "12345"),
                new LogEntry(LocalTime.of(9, 5, 0), "Orphan Job", "END", "67890")
        );

        // Track jobs
        List<JobExecution> completedJobs = jobTracker.trackJobs(logEntries);

        // Verify results - no completed jobs due to mismatched START/END
        assertEquals(0, completedJobs.size());
        assertEquals(0, jobTracker.getActiveJobCount());
    }
}

package com.madhusudhan.logmonitor.service;

import com.madhusudhan.logmonitor.model.JobExecution;
import com.madhusudhan.logmonitor.model.LogEntry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Service responsible for tracking job executions and calculating their durations.
 * Maintains a map of active jobs and processes START/END events to create complete job executions.
 */
@Service
public class JobTracker {

    Logger logger = Logger.getLogger(JobTracker.class.getName());

    // we create two data structures:
    // 1. Map to track active jobs by process ID - ActiveJobs as Map<String, JobExecution>
    // 2. List to store completed job executions - CompletedJobs as List<JobExecution>
    
    // Map to track active jobs by process ID
    private final Map<String, JobExecution> activeJobs = new HashMap<>();
    
    // List to store completed job executions
    private final List<JobExecution> completedJobs = new ArrayList<>();

    /**
     * Processes a list of log entries and tracks job executions.
     * Pairs START and END entries by process ID to create complete job executions.
     * 
     * @param logEntries list of log entries to process
     * @return list of completed job executions
     */
    public List<JobExecution> trackJobs(List<LogEntry> logEntries) {
        // Clear previous tracking data
        activeJobs.clear();
        completedJobs.clear();
        
        for (LogEntry entry : logEntries) {
            processLogEntry(entry);
        }
        
        // Handle any remaining active jobs (jobs that started but never ended)
        handleIncompleteJobs();
        
        return new ArrayList<>(completedJobs);
    }

    /**
     * Processes a single log entry and updates job tracking accordingly.
     * 
     * @param entry the log entry to process
     */
    private void processLogEntry(LogEntry entry) {
        String processId = entry.getProcessId();
        
        if ("START".equals(entry.getStatus())) {
            handleJobStart(entry, processId);
        } else if ("END".equals(entry.getStatus())) {
            handleJobEnd(entry, processId);
        }
    }

    /**
     * Handles a job START event by creating a new JobExecution or updating an existing one.
     * 
     * @param entry the START log entry
     * @param processId the process ID of the job
     */
    private void handleJobStart(LogEntry entry, String processId) {
        // Check if there's already an active job with this process ID
        if (activeJobs.containsKey(processId)) {
            System.err.printf("Warning: Process ID %s already has an active job. Previous job: %s%n", 
                processId, activeJobs.get(processId).getJobDescription());
        }
        
        // Create new job execution
        JobExecution jobExecution = new JobExecution(processId, entry.getJobDescription());
        jobExecution.setStartTime(entry.getTimestamp());

        // Add to active jobs
        activeJobs.put(processId, jobExecution);
    }

    /**
     * here's where we handles a job END event by completing the corresponding JobExecution.
     * 
     * @param entry the END log entry
     * @param processId the process ID of the job
     */
    private void handleJobEnd(LogEntry entry, String processId) {
        JobExecution jobExecution = activeJobs.get(processId);
        
        if (jobExecution == null) {
            logger.warning(String.format("Warning: No active job found for process ID %s (END event)%n", processId));
            return;
        }
        
        // Set end time and complete the job
        jobExecution.setEndTime(entry.getTimestamp());
        
        // Verify job description matches
        if (!jobExecution.getJobDescription().equals(entry.getJobDescription())) {
            logger.warning(String.format("Warning: Job description mismatch for process ID %s. Start: '%s', End: '%s'%n",
                processId, jobExecution.getJobDescription(), entry.getJobDescription()));
        }
        
        // Move to completed jobs
        completedJobs.add(jobExecution);
        activeJobs.remove(processId);
    }

    /**
     * Handles any jobs that started but never ended.
     * Logs warnings for incomplete jobs.
     */
    private void handleIncompleteJobs() {
        for (JobExecution incompleteJob : activeJobs.values()) {
            System.err.printf("Warning: Job '%s' (PID: %s) started at %s but never ended%n",
                incompleteJob.getJobDescription(),
                incompleteJob.getProcessId(),
                incompleteJob.getStartTime());
        }
    }

    /**
     * Returns the count of currently active jobs.
     * 
     * @return number of active jobs
     */
    public int getActiveJobCount() {
        return activeJobs.size();
    }

    /**
     * Returns the count of completed jobs.
     * 
     * @return number of completed jobs
     */
    public int getCompletedJobCount() {
        return completedJobs.size();
    }
}

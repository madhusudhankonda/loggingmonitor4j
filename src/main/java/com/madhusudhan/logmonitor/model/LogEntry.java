package com.madhusudhan.logmonitor.model;

import java.time.LocalTime;

/**
 * Represents a single log entry from the CSV log file.
 * 
 * Each entry contains timestamp, job description, status (START/END), and process ID.
 * 
 * @TODO: Use Lombok annotations to reduce boilerplate code (or a Recred?)
 */
public class LogEntry {
    private LocalTime timestamp;
    private String jobDescription;
    private String status;
    private String processId;

    public LogEntry() {}

    public LogEntry(LocalTime timestamp, String jobDescription, String status, String processId) {
        this.timestamp = timestamp;
        this.jobDescription = jobDescription;
        this.status = status;
        this.processId = processId;
    }

    // Getters and Setters
    public LocalTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    @Override
    public String toString() {
        return "LogEntry{" +
                "timestamp=" + timestamp +
                ", jobDescription='" + jobDescription + '\'' +
                ", status='" + status + '\'' +
                ", processId='" + processId + '\'' +
                '}';
    }
}

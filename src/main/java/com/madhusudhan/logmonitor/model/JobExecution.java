package com.madhusudhan.logmonitor.model;

import java.time.Duration;
import java.time.LocalTime;

/**
 * This class represents a job execution with start time, end time, and calculated duration.
 * 
 * We use this clas s to track the complete lifecycle of a job from start to finish.
 */
public class JobExecution {
    private String processId;
    private String jobDescription;
    private LocalTime startTime;
    private LocalTime endTime;
    private Duration duration;

    public JobExecution(String processId, String jobDescription) {
        this.processId = processId;
        this.jobDescription = jobDescription;
    }

    // Sets the start time and calculates duration if end time is already set
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
        calculateDuration();
    }


    // Sets the end time and calculates duration if start time is already set
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
        calculateDuration();
    }

    // Calculates the duration between start and end times.
    // Handles day rollover by adding 24 hours if end time is before start time.
    private void calculateDuration() {
        if (startTime != null && endTime != null) {
            if (endTime.isBefore(startTime)) {
                // Handle day rollover - add 24 hours to end time - 
                // this is a common case in job executions where jobs may run past midnight
                duration = Duration.between(startTime, endTime.plusHours(24));
            } else {
                duration = Duration.between(startTime, endTime);
            }
        }
    }

    // Returns the duration in minutes for easy threshold comparison
    public long getDurationInMinutes() {
        return duration != null ? duration.toMinutes() : 0;
    }

    // Checks if the job execution is complete (has both start and end times)
    public boolean isComplete() {
        return startTime != null && endTime != null;
    }

    // Getters
    public String getProcessId() {
        return processId;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Duration getDuration() {
        return duration;
    }

    @Override
    public String toString() {
        return "JobExecution{" +
                "processId='" + processId + '\'' +
                ", jobDescription='" + jobDescription + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", duration=" + (duration != null ? duration.toMinutes() + " minutes" : "-- N/A") +
                '}';
    }
}

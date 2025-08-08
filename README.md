# Log Monitor Application

A Spring Boot application that monitors log files to track job execution times and generates alerts based on performance thresholds.

## Features

- **CSV Log Parsing**: Reads and parses CSV log files with timestamp, job description, status (START/END), and process ID
- **Job Duration Tracking**: Calculates execution time for each job from start to finish
- **Smart Alert System**: 
  - **INFO**: Jobs completing within 5 minutes
  - **WARNING**: Jobs taking longer than 5 minutes but under 10 minutes  
  - **ERROR**: Jobs taking longer than 10 minutes

## Log File Format

The application expects CSV log files with the following format:
```
HH:MM:SS,Job Description,START|END,ProcessID
```

Example:
```
11:35:23,scheduled task 032,START,37980
11:35:56,scheduled task 032,END,37980
11:36:11,scheduled task 796,START,57672
11:36:18,scheduled task 796,END,57672
11:36:58,background job wmy,START,81258
11:41:44,background job wmy,END,81258
```

The application handles both **scheduled tasks** and **background jobs**, automatically calculating durations and generating appropriate alerts.

## Getting Started

### Prerequisites

- Java 17 or higher (I am on 17)
- Spring Boot (3.5)

### Building the Application

```bash
# Clone the repository
git clone https://github.com/madhusudhankonda/logmonitor.git
cd logmonitor

# Build the application
mvn clean package
```

### Running the Application

```bash
# Using Maven - (the default logs.log will be used)
mvn spring-boot:run

# With custom log file using Maven
mvn spring-boot:run -Dspring-boot.run.arguments="/path/to/your/logfile.log"
```

### Running Tests

```bash
# Run all tests
mvn test
```

## Application Architecture

### Core Components
The whole application has just four main modules:


-  **LogParser** - Parses CSV log files into structured LogEntry objects
- **JobTracker** - Tracks job lifecycle, pairing START/END events by process ID
- **AlertService** - Generates alerts based on job duration thresholds
- **LogMonitorService** - Main orchestrator that coordinates all components

### Data Models

We use two classes as our model:

- **LogEntry** - Represents a single log line (timestamp, description, status, process ID)
- **JobExecution** - Represents a complete job with start/end times and calculated duration

## Example Output

```
=== Log Monitoring Report ===
Processing log file: logs.log

Parsed 84 log entries
Tracked 42 completed jobs

=== Job Execution Details ===
INFO: Job 'scheduled task 032' (PID: 37980) completed successfully in 0 minutes. Start: 11:35:23, End: 11:35:56
INFO: Job 'scheduled task 796' (PID: 57672) completed successfully in 0 minutes. Start: 11:36:11, End: 11:36:18
WARNING: Job 'background job wmy' (PID: 81258) took 14 minutes to complete (threshold: 5 minutes). Start: 11:36:58, End: 11:51:44
WARNING: Job 'scheduled task 515' (PID: 45135) took 12 minutes to complete (threshold: 5 minutes). Start: 11:37:14, End: 11:49:37
ERROR: Job 'scheduled task 051' (PID: 39547) took 11 minutes to complete (threshold: 10 minutes). Start: 11:37:53, End: 11:49:22

=== Summary ===
Alert Summary: 42 total jobs, 28 normal, 11 warnings, 3 errors
```

## Advanced Analysis Features

The application provides detailed analysis of job patterns:

- **Job Type Classification**: Automatically distinguishes between scheduled tasks and background jobs
- **Duration Statistics**: Calculates min, max, and average job durations  
- **Performance Insights**: Identifies longest-running and fastest jobs
- **Trend Analysis**: Shows distribution of jobs across different time ranges
- **Alert Distribution**: Breaks down jobs by alert levels (normal, warning, error)

### Sample Analysis Output

The output would be something lie this:

```
--- Job Pattern Analysis ---
Scheduled tasks: 35
Background jobs: 7
Longest job: scheduled task 182 (PID: 70808) - 33 minutes
Shortest job: scheduled task 032 (PID: 37980) - 0 minutes  
Average job duration: 8.2 minutes
```

## Project Structure

```
src/
├── main/java/com/madhusudhan/logmonitor/
│   ├── LogmonitorApplication.java          # Main application class
│   ├── model/
│   │   ├──-- LogEntry.java                   # Log entry data model
│   │   └──-- JobExecution.java               # Job execution data model  
│   └── service/
│       ├── LogParser.java                  # CSV log file parser
│       ├── JobTracker.java                 # Job lifecycle tracker
│       ├── AlertService.java               # Alert generation service
│       └── LogMonitorService.java          # Main orchestration service
└── test/java/                              # Comprehensive test suite
```

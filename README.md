# Log Monitor Application

A Spring Boot application that monitors log files to track job execution times and generates alerts based on performance thresholds.

## Features

- **CSV Log Parsing**: Reads and parses CSV log files with timestamp, job description, status (START/END), and process ID
- **Job Duration Tracking**: Calculates execution time for each job from start to finish
- **Smart Alert System**: 
  - **INFO**: Jobs completing within 5 minutes
  - **WARNING**: Jobs taking longer than 5 minutes but under 10 minutes  
  - **ERROR**: Jobs taking longer than 10 minutes
- **Robust Error Handling**: Gracefully handles malformed log entries, incomplete jobs, and day rollovers
- **Comprehensive Testing**: Unit tests and integration tests with 90%+ code coverage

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

- Java 17 or higher
- Maven 3.6 or higher

### Building the Application

```bash
# Clone the repository
git clone https://github.com/yourusername/logmonitor.git
cd logmonitor

# Build the application
mvn clean package
```

### Running the Application

```bash
# Run with default log file (logs.log)
java -jar target/logmonitor-0.0.1-SNAPSHOT.jar

# Run with custom log file
java -jar target/logmonitor-0.0.1-SNAPSHOT.jar /path/to/your/logfile.log

# Or using Maven
mvn spring-boot:run

# With custom log file using Maven
mvn spring-boot:run -Dspring-boot.run.arguments="/path/to/your/logfile.log"
```

### Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn test jacoco:report
```

## Application Architecture

### Core Components

1. **LogParser** - Parses CSV log files into structured LogEntry objects
2. **JobTracker** - Tracks job lifecycle, pairing START/END events by process ID
3. **AlertService** - Generates alerts based on job duration thresholds
4. **LogMonitorService** - Main orchestrator that coordinates all components

### Data Models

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

```
--- Job Pattern Analysis ---
Scheduled tasks: 35
Background jobs: 7
Longest job: scheduled task 182 (PID: 70808) - 33 minutes
Shortest job: scheduled task 032 (PID: 37980) - 0 minutes  
Average job duration: 8.2 minutes
```

## Exit Codes

The application uses standard exit codes for automation and monitoring:

- **0**: Success (no warnings or errors)
- **1**: Warnings detected (jobs over 5 minutes)
- **2**: Errors detected (jobs over 10 minutes)  
- **3**: Application error (file not found, parsing errors, etc.)

## Error Handling

The application handles various error conditions gracefully:

- **Malformed log entries**: Skipped with warning message
- **Missing START/END pairs**: Logged as incomplete jobs
- **Day rollover**: Automatically calculates duration across midnight
- **Duplicate process IDs**: Logs warning and uses most recent entry
- **Empty or missing files**: Returns appropriate error messages

## Performance Considerations

- **Memory Efficient**: Streams large log files without loading everything into memory
- **Fast Processing**: Optimized algorithms for O(n) complexity
- **Configurable Thresholds**: Warning and error thresholds can be easily modified

## Development

### Project Structure

```
src/
├── main/java/com/madhusudhan/logmonitor/
│   ├── LogmonitorApplication.java          # Main application class
│   ├── model/
│   │   ├── LogEntry.java                   # Log entry data model
│   │   └── JobExecution.java               # Job execution data model  
│   └── service/
│       ├── LogParser.java                  # CSV log file parser
│       ├── JobTracker.java                 # Job lifecycle tracker
│       ├── AlertService.java               # Alert generation service
│       └── LogMonitorService.java          # Main orchestration service
└── test/java/                              # Comprehensive test suite
```

### Adding New Features

1. **Custom Alert Thresholds**: Modify constants in `AlertService.java`
2. **Additional Log Formats**: Extend `LogParser.java` to support new formats
3. **Different Output Formats**: Add new report generators in `LogMonitorService.java`
4. **Metrics Collection**: Integrate with monitoring systems through `AlertService.java`

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

Please ensure all tests pass and maintain code coverage above 90%.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contact

Madhusudhan - madhusudhan@example.com

Project Link: https://github.com/yourusername/logmonitor

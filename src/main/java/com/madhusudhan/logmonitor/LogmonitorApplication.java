package com.madhusudhan.logmonitor;

import com.madhusudhan.logmonitor.service.LogMonitorService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class LogmonitorApplication implements CommandLineRunner {

	private final LogMonitorService logMonitorService;
	private final Environment environment;

	public LogmonitorApplication(LogMonitorService logMonitorService, Environment environment) {
		this.logMonitorService = logMonitorService;
		this.environment = environment;
	}

	public static void main(String[] args) {
		SpringApplication.run(LogmonitorApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// Don't run the log monitoring during tests
		if (isTestEnvironment()) {
			return;
		}
		
		// Default log file path - can be overridden via command line arguments
		String logFilePath = args.length > 0 ? args[0] : "logs.log";
		
		try {
			LogMonitorService.MonitoringReport report = logMonitorService.monitorLogFile(logFilePath);
			
			// Exit with appropriate code based on monitoring results
			if (report.hasErrors()) {
				System.exit(2); // Exit code 2 for errors
			} else if (report.hasWarnings()) {
				System.exit(1); // Exit code 1 for warnings
			} else {
				System.exit(0); // Exit code 0 for success
			}
		} catch (Exception e) {
			System.err.printf("Error processing log file: %s%n", e.getMessage());
			e.printStackTrace();
			System.exit(3); // Exit code 3 for application errors
		}
	}

	private boolean isTestEnvironment() {
		// Check if we're running in test mode
		return environment.getProperty("spring.profiles.active", "").contains("test") ||
			   Boolean.parseBoolean(environment.getProperty("spring.test.context.cache.maxSize", "false"));
	}

}

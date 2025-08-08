package com.madhusudhan.logmonitor;

import com.madhusudhan.logmonitor.service.LogMonitorService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

/**
 * Main application class for the Log Monitor service.
 * 
 * This application monitors log files for job execution durations 
 * and generates alerts based on thresholds.
 * 
 * @author Madhusudhan Konda
 */


@SpringBootApplication
public class LogmonitorApplication implements CommandLineRunner {

	private final LogMonitorService logMonitorService;
	private final Environment environment;

	/**
	 * Constructor to inject dependencies.
	 * 
	 * @param logMonitorService the service responsible for monitoring logs
	 * @param environment the Spring environment to check active profiles
	 */
	public LogmonitorApplication(LogMonitorService logMonitorService, Environment environment) {
		this.logMonitorService = logMonitorService;
		this.environment = environment;
	}

	public static void main(String[] args) {
		SpringApplication.run(LogmonitorApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		
		// Default log file path - can be overridden via command line arguments
		// we are assuming the log file is named "logs.log" in the current directory
		String logFilePath = args.length > 0 ? args[0] : "logs.log";
		
		try {
			LogMonitorService.MonitoringReport report = logMonitorService.monitorLogFile(logFilePath);
			
			System.out.println(report);
		} catch (Exception e) {
			System.err.printf("Error processing log file: %s%n", e.getMessage());
			e.printStackTrace();
		}
	}
}

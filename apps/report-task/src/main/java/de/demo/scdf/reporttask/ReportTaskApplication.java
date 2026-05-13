package de.demo.scdf.reporttask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.task.configuration.EnableTask;

/**
 * SCDF Task-Anwendung.
 *
 * <p>{@link EnableTask} registriert die Anwendung als SCDF Task und
 * sorgt dafür, dass Ausführungshistorie und Status im SCDF-Dashboard sichtbar sind.
 */
@EnableTask
@SpringBootApplication
public class ReportTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReportTaskApplication.class, args);
    }
}

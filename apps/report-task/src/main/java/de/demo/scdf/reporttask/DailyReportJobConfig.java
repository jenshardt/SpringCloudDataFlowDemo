package de.demo.scdf.reporttask;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.util.Map;

/**
 * Spring Batch Konfiguration für den Tagesbericht.
 *
 * <p>Der Job liest alle Bestellungen des aktuellen Tages aus der Datenbank
 * und gibt eine Zusammenfassung in den Logs aus.
 * In einer echten Anwendung würde hier eine CSV/PDF-Datei oder ein
 * E-Mail-Report generiert werden.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class DailyReportJobConfig {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    public Job dailyReportJob(JobRepository jobRepository, Step reportStep) {
        return new JobBuilder("dailyReportJob", jobRepository)
                .start(reportStep)
                .build();
    }

    @Bean
    public Step reportStep(JobRepository jobRepository, PlatformTransactionManager txManager) {
        return new StepBuilder("reportStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    LocalDate today = LocalDate.now();
                    log.info("=== Tagesbericht für {} ===", today);

                    // Gesamtübersicht
                    Map<String, Object> summary = jdbcTemplate.queryForMap(
                            "SELECT COUNT(*) AS total, " +
                            "SUM(CASE WHEN status = 'ORDER_SHIPPED' THEN 1 ELSE 0 END) AS shipped, " +
                            "SUM(CASE WHEN status = 'ORDER_FAILED' THEN 1 ELSE 0 END) AS failed, " +
                            "COALESCE(SUM(CASE WHEN status = 'ORDER_SHIPPED' THEN total_amount ELSE 0 END), 0) AS revenue " +
                            "FROM orders WHERE DATE(created_at) = CURRENT_DATE"
                    );

                    log.info("Gesamte Bestellungen:    {}", summary.get("total"));
                    log.info("Erfolgreich versendet:   {}", summary.get("shipped"));
                    log.info("Fehlgeschlagen:          {}", summary.get("failed"));
                    log.info("Umsatz (€):              {}", summary.get("revenue"));
                    log.info("=== Ende Tagesbericht ===");

                    return RepeatStatus.FINISHED;
                }, txManager)
                .build();
    }
}

package com.example.batchservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDateTime;

@Configuration
public class ImportFlightsJobConfig {

    private static final Logger log = LoggerFactory.getLogger(ImportFlightsJobConfig.class);

    /**
     * One CSV line, as text. The processor converts and validates it.
     */
    record FlightRecord(String flightNumber, String origin, String destination,
                        String departureTime, String status) {
    }

    /**
     * What we store.
     */
    record ImportedFlight(String flightNumber, String origin, String destination,
                          LocalDateTime departureTime) {
    }

    // ---------- reader: CSV -> FlightRecord ----------
    @Bean
    FlatFileItemReader<FlightRecord> flightReader() {
        return new FlatFileItemReaderBuilder<FlightRecord>()
                .name("flightReader")                     // name = key for its position in the ExecutionContext (restart!)
                .resource(new ClassPathResource("flights.csv"))
                .linesToSkip(1)                           // header line
                .delimited()
                .names("flightNumber", "origin", "destination", "departureTime", "status")
                .targetType(FlightRecord.class)
                .build();
    }

    // ---------- processor: validate, convert, filter ----------
    @Bean
    ItemProcessor<FlightRecord, ImportedFlight> flightProcessor() {
        return record -> {
            if ("CANCELLED".equals(record.status())) {
                return null;                              // null = FILTERED: not written, counted as filter_count
            }
            return new ImportedFlight(
                    record.flightNumber(), record.origin(), record.destination(),
                    LocalDateTime.parse(record.departureTime()));
        };
    }

    // ---------- writer: batch insert, idempotent ----------
    @Bean
    JdbcBatchItemWriter<ImportedFlight> flightWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<ImportedFlight>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO imported_flights (flight_number, origin, destination, departure_time)
                        VALUES (:flightNumber, :origin, :destination, :departureTime)
                        ON CONFLICT (flight_number, departure_time)
                        DO UPDATE SET origin = EXCLUDED.origin, destination = EXCLUDED.destination, imported_at = now()
                        """)
                .itemSqlParameterSourceProvider(f -> new MapSqlParameterSource()
                        .addValue("flightNumber", f.flightNumber())
                        .addValue("origin", f.origin())
                        .addValue("destination", f.destination())
                        .addValue("departureTime", f.departureTime()))
                .build();
    }

    // ---------- step 1: chunk-oriented ----------
    @Bean
    Step importStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                    FlatFileItemReader<FlightRecord> reader,
                    ItemProcessor<FlightRecord, ImportedFlight> processor,
                    JdbcBatchItemWriter<ImportedFlight> writer) {
        return new StepBuilder("importStep", jobRepository)
                .<FlightRecord, ImportedFlight>chunk(5)   // 5 items per transaction
                .transactionManager(transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    // ---------- step 2: tasklet ----------
    @Bean
    Step reportStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                    JdbcTemplate jdbcTemplate) {
        return new StepBuilder("reportStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    Integer total = jdbcTemplate.queryForObject("select count(*) from imported_flights", Integer.class);
                    log.info("Report: imported_flights now holds {} flights", total);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    // ---------- the job ----------
    @Bean
    Job importFlightsJob(JobRepository jobRepository, Step importStep, Step reportStep) {
        return new JobBuilder("importFlightsJob", jobRepository)
                .start(importStep)
                .next(reportStep)
                .listener(new JobExecutionListener() {
                    @Override
                    public void afterJob(JobExecution jobExecution) {
                        jobExecution.getStepExecutions().forEach(s -> log.info(
                                "Step {}: status={} read={} filtered={} written={} skipped={} commits={}",
                                s.getStepName(), s.getStatus(), s.getReadCount(), s.getFilterCount(),
                                s.getWriteCount(), s.getSkipCount(), s.getCommitCount()));
                    }
                })
                .build();
    }

}

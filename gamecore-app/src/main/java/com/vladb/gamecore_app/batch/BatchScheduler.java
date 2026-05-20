package com.vladb.gamecore_app.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j
public class BatchScheduler {

    private final JobOperator jobOperator;
    private final Job deleteUsedKeysJob;

    @Scheduled(cron = "0 0 2 * * Sun")
    public void runDeleteUsedKeysJob() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();

            jobOperator.start(deleteUsedKeysJob, params);

            log.info("Delete used keys job started successfully");
        } catch (Exception e) {
            log.error("Delete used keys job failed: {}", e.getMessage(), e);
        }
    }
}
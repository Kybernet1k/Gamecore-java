package com.vladb.gamecore_app.batch;

import com.vladb.gamecore_app.entity.GameKey;
import com.vladb.gamecore_app.repository.GameKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DeleteUsedKeysJobConfig  {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final GameKeyRepository gameKeyRepository;

    @Bean
    public Job deleteUsedKeysJob() {
        return new JobBuilder("deleteUsedKeysJob", jobRepository)
                .start(deleteUsedKeysStep())
                .build();
    }

    @Bean
    public Step deleteUsedKeysStep() {
        return new StepBuilder("deleteUsedKeysStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    List<GameKey> usedKeys = gameKeyRepository.findByIsUsedTrue();
                    int count = usedKeys.size();
                    gameKeyRepository.deleteAll(usedKeys);
                    log.info("Deleted {} used keys", count);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
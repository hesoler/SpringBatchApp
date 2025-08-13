package com.example.batchapp;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@SpringBootApplication
public class BatchAppApplication {

    @Bean
    protected FlatFileItemReader<String> reader() {
        return new FlatFileItemReaderBuilder<String>()
                .resource(new ClassPathResource("data.csv"))
                .name("csv-reader")
                .lineMapper((line, lineNumber) -> line)
                .build();
    }

    @Bean
    protected FlatFileItemWriter<String> writer() {
        String fileLocation = "src/main/resources/masked-data.csv";
        return new FlatFileItemWriterBuilder<String>()
                .name("csv-writer")
                .resource(new FileSystemResource(fileLocation))
                .lineAggregator(item -> item)
                .build();
    }

    @Bean
    protected Step maskingStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               FlatFileItemReader<String> reader,
                               FlatFileItemWriter<String> writer) {
        return new StepBuilder("step1", jobRepository)
                .<String, String>chunk(2, transactionManager)
                .reader(reader)
                .processor(new TextItemProcessor())
                .writer(writer)
                .build();
    }

    @Bean
    protected Job maskingJob(JobRepository jobRepository,
                             Step maskingStep,
                             BatchJobCompletedListener batchJobCompletedListener) {
        return new JobBuilder("masking-job", jobRepository)
                .start(maskingStep)
                .listener(batchJobCompletedListener)
                .build();
    }

    public static void main(String[] args) {
        SpringApplication.run(BatchAppApplication.class, args);
    }

}

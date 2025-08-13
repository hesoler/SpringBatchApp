package com.example.batchapp;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Component
public class BatchJobCompletedListener implements JobExecutionListener {
    @Override
    public void beforeJob(JobExecution jobExecution) {
        // Logic to execute before the job starts
        System.out.println("Job is about to start: " + jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
            String filePath = "src/main/resources/masked-data.csv";
            try {
                Files.lines(Paths.get(filePath)).forEach(System.out::println);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

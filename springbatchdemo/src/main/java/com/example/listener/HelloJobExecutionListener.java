package com.example.listener;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class HelloJobExecutionListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job スタート　at:{}", jobExecution.getStartTime());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("Job 終了　at:{}", jobExecution.getEndTime());
    }
}
/*
public class HelloJobListener implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {

        String jobName = jobExecution.getJobInstance().getJobName();
        System.out.println("Start Job: " + jobName);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {

        System.out.println("Job Finished");
    }
}*/


package com.example.batchdemolatestversion;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.batchdemolatestversion.model.Employee;
import com.example.batchdemolatestversion.repository.EmployeeRepository;


@SpringBootTest
class BatchdemolatestversionApplicationTests {

    @Configuration
    static class BatchTestConfig {
        @Bean
        JobLauncherTestUtils jobLauncherTestUtils() {
            return new JobLauncherTestUtils();
        }

        @Bean
        JobRepositoryTestUtils jobRepositoryTestUtils() {
            return new JobRepositoryTestUtils();
        }
    }

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

	@Autowired
	private EmployeeRepository employeeRepository;
	
    @AfterEach
    void cleanUp() {
        jobRepositoryTestUtils.removeJobExecutions();
    }

    @Test
    void testEmployeeWithValidCsv() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("InputFile", "src/main/resources/employees.csv")
                .addLong("key", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        Assertions.assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        List<com.example.batchdemolatestversion.model.Employee> result = employeeRepository.findAll();
        Assertions.assertEquals(5, result.size());
        Assertions.assertEquals("Ravi", result.get(0).getName());
    }

    @Test
    void testEmployeeWithInvalidCsv() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("InputFile", "src/main/resources/invalid.csv")
                .addLong("key", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        Assertions.assertNotEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
    }
}

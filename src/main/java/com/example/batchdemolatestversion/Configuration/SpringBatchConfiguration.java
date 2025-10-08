package com.example.batchdemolatestversion.Configuration;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.batchdemolatestversion.model.Employee;
import com.example.batchdemolatestversion.repository.EmployeeRepository;

@Configuration
@EnableBatchProcessing
public class SpringBatchConfiguration {

    private final PlatformTransactionManager platformTransactionManager;
    private final JobRepository jobRepository;
    private final EmployeeRepository employeesRepository;

    public SpringBatchConfiguration(PlatformTransactionManager platformTransactionManager, 
                JobRepository jobRepository,
                EmployeeRepository employeesRepository) {
        this.platformTransactionManager = platformTransactionManager;
        this.jobRepository = jobRepository;
        this.employeesRepository = employeesRepository;
    }

    @Bean
    public FlatFileItemReader<Employee> reader(){

        FlatFileItemReader<Employee> itemReader = new FlatFileItemReader<>();
        itemReader.setResource(new FileSystemResource("src/main/resources/employees.csv"));
        itemReader.setName("csvReader");
        itemReader.setStrict(false);
        itemReader.setLinesToSkip(1);
        itemReader.setLineMapper(lineMapper());

        return itemReader;
    }

    public LineMapper<Employee> lineMapper(){
        DefaultLineMapper<Employee> lineMapper = new DefaultLineMapper<>();

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setStrict(false);
        tokenizer.setNames("id","name","department","salary","age");

        BeanWrapperFieldSetMapper<Employee> mapper = new BeanWrapperFieldSetMapper<>();
        mapper.setTargetType(Employee.class);

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(mapper);

        return lineMapper;
    }

    @Bean
    public EmployeeProcessor processor(){
        return new EmployeeProcessor();
    }

    @Bean
    public RepositoryItemWriter<Employee> writer(){
        RepositoryItemWriter<Employee> itemWriter = new RepositoryItemWriter<>();
        itemWriter.setRepository(employeesRepository);
        itemWriter.setMethodName("save");

        return itemWriter;
    }

    @Bean
    public Step stepbuilder(){
        return new StepBuilder("step1",jobRepository).<Employee,Employee>
                chunk(5, platformTransactionManager)
                          .reader(reader())
                          .processor(processor())
                          .writer(writer())
                          .build();
    }

    @Bean
    public Job runJob(){
        return new JobBuilder("Job",jobRepository).start(stepbuilder()).build();
    }
}

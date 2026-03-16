package com.example.configCsv;

import java.nio.charset.StandardCharsets;

import javax.sql.DataSource;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.chuckCsv.EmpItemProcessor;
import com.example.listener.HelloJobExecutionListener;
import com.example.model.Employee;
import com.example.tasklet.HelloTasklet1;
import com.example.tasklet.HelloTasklet2;
import com.example.validator.HelloJobParametersValidator;

@Configuration
public class SpringConfig {
    private final JobLauncher jobLauncher;
    private final JobRepository jobRepository;
    
    @Autowired
    //private final PlatformTransactionManager transactionManager;

//    @Bean
//    public PlatformTransactionManager transactionManager(DataSource dataSource) {
//        return new DataSourceTransactionManager(dataSource);
//    }
    
    @Value("${csv.path}")
    private Resource inputCSV;

    //@Autowired
    //private ItemProcessor<Employee, Employee> empItemProcessor;
    
//    @Autowired
//    private DataSource dataSource;
    
    @Bean
    DataSource dataSource(){
        //return new DriverManagerDataSource();
    	DriverManagerDataSource ds = new DriverManagerDataSource();
    	try {
       
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl("jdbc:mysql://localhost:3306/skytech");
        ds.setUsername("root");
        ds.setPassword("Passw0rd");
        }
        catch(Exception e)
        {
        	System.out.println("DataSource start error!");
        }
        return ds;
    }
    
    private static final String INSERT_EMP_SQL = "INSERT INTO employee (empNumber, empName, jobTitle, mgrNumber, hireDate) "
            +
            "VALUES (:empNumber, :empName, :jobTitle, :mgrNumber, :hireDate)";

    public SpringConfig(JobLauncher jobLauncher, JobRepository jobRepository)
    {
        this.jobLauncher = jobLauncher;
        this.jobRepository = jobRepository;
        //this.transactionManager = transactionManager;
		//this.transactionManager = transactionManager2;
    }

    @Bean
    public FlatFileItemReader<Employee> csvItemReader() {

        FlatFileItemReader<Employee> reader = new FlatFileItemReaderBuilder<Employee>()
        		.name("csvItemReader")
        		.linesToSkip(1)
        		.delimited()
                .names("empNumber", "empName", "jobTitle", "mgrNumber", "hireDate")
                .targetType(Employee.class)
        		.build();
        
        reader.setResource(inputCSV);//.setResouce(inputCSV);//new ClassPathResource(csv.path));

        reader.setLinesToSkip(1);
        reader.setEncoding(StandardCharsets.UTF_8.name());

        BeanWrapperFieldSetMapper<Employee> beanWrapperFieldSetMapper = new BeanWrapperFieldSetMapper<Employee>();
        beanWrapperFieldSetMapper.setTargetType(Employee.class);

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        String[] csvTitleArray = new String[] { "empNumber", "empName", "jobTitle", "mgrNumber", "hireDate" };
        tokenizer.setNames(csvTitleArray);

        DefaultLineMapper<Employee> lineMapper = new DefaultLineMapper<Employee>();
        lineMapper.setFieldSetMapper(beanWrapperFieldSetMapper);
        lineMapper.setLineTokenizer(tokenizer);

        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public JdbcBatchItemWriter<Employee> jdbcBatchItemWriter(DataSource dataSource) {
        BeanPropertyItemSqlParameterSourceProvider<Employee> provider = new BeanPropertyItemSqlParameterSourceProvider<Employee>();

        JdbcBatchItemWriter<Employee> writer = new JdbcBatchItemWriter<Employee>();
        writer.setDataSource(dataSource);
        writer.setItemSqlParameterSourceProvider(provider);
        writer.setSql(INSERT_EMP_SQL);
        return writer;
    }

    @Bean
    public Step chunkStep1(DataSourceTransactionManager transactionManager,
    		                EmpItemProcessor empItemProcessor,
    		                FlatFileItemReader<Employee> myreader,
    						JdbcBatchItemWriter<Employee> mywriter
    						) {
        return new StepBuilder("EmpImportStep1", jobRepository)
                .<Employee, Employee>chunk(3, transactionManager)
                .reader(myreader)
                .processor(empItemProcessor)
                .writer(mywriter)
                .build();
    }

//    @Bean
//    public Job chunkJob() {
//        return new JobBuilder("chunkJob", jobRepository)
//                .incrementer(new RunIdIncrementer())
//                .start(chunkStep1())
//                .build();
//    }
   
    @Bean
    public Job helloJob(JobRepository jobRepository, 
    		             Step helloStep,
    		             Step helloStep2,
    		             Step chunkStep1
    		             ) {

        return new JobBuilder("helloJob", jobRepository)
                .validator(new HelloJobParametersValidator())
                .listener(new HelloJobExecutionListener())
                .start(helloStep)
                .next(chunkStep1)
                .next(helloStep2)
                .build();
    }

    @Bean
    public Step helloStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          HelloTasklet1 helloTasklet1) {

        return new StepBuilder("EmpImportStep1", jobRepository)
                .tasklet(helloTasklet1, transactionManager)
                .build();
    }
  
    @Bean
    public Step helloStep2(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           HelloTasklet2 helloTasklet2) {

        return new StepBuilder("helloStep2", jobRepository)
                .tasklet(helloTasklet2, transactionManager)
                .build();
    }
    
    @Bean
    public Job job(JobRepository jobRepository, Step step1) {
        return new JobBuilder("importtestJob", jobRepository)
                .start(step1)
                .build();
    }
    
    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager) {
        return new StepBuilder("step1", jobRepository)
                .tasklet((c, cc) -> {
                    System.out.println("batch start");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}

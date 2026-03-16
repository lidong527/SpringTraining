package com.example.chuckCsv;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.example.model.Employee;

import lombok.extern.slf4j.Slf4j;

@Component
@StepScope
@Slf4j
public class EmpItemProcessor implements ItemProcessor<Employee, Employee> {

	//private static final Logger log = LoggerFactory.getLogger(EmpItemProcessor.class);
	
    @Override
    public Employee process(Employee item) throws Exception {
        log.info("Proceess...{}", item);
        //item.setEmpName(item.getEmpName().toUpperCase());
        return item;
    }
}

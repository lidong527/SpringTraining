package com.example.model;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class Employee {

    private Integer empNumber;
    private String empName;
    private String jobTitle;
    private Integer mgrNumber;
    
    @DateTimeFormat(pattern = "yyyy/MM/dd")
    private Date hireDate;
//	public String getEmpName() {
//		return empName;
//	}
//	public void setEmpName(String empName) {
//		this.empName = empName;
//	}
    
    
}


package com.example.batchdemolatestversion.Configuration;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import com.example.batchdemolatestversion.model.Employee;

public class EmployeeProcessor implements ItemProcessor<Employee, Employee>{

    @Override
    @Nullable
    public Employee process(@NonNull Employee employee) throws Exception {
        System.out.println("processing...");
        return employee;
    }
    
}

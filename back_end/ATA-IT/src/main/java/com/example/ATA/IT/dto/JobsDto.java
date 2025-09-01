package com.example.ATA.IT.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobsDto {
    private String jobTitle;
    private String salary;
    private String gender; // store enum name as string for simpler client output

    private String employer;
    private String location;
    private String yearsAtEmployer;
    private String yearsOfExperience;
    private String signingBonus;
    private String annualBonus;
    private String annualStockValueBonus;
    private String additionalComments;

    public JobsDto(){}
}

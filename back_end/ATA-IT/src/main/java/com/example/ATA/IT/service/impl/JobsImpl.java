package com.example.ATA.IT.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ATA.IT.dto.JobsDto;
import com.example.ATA.IT.repository.inf.SalarySurvey3JdbcRepository;
import com.example.ATA.IT.service.inf.JobsInf;

@Service
public class JobsImpl implements JobsInf {

    @Autowired
    private SalarySurvey3JdbcRepository salarySurvey3JdbcRepository;

    @Override()
    public List<JobsDto> getJobsData(Map<String, String> allParams) {
        List<JobsDto> resList = salarySurvey3JdbcRepository.quaryData(allParams);
        return resList;
    }


}

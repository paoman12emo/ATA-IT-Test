package com.example.ATA.IT.repository.inf;

import java.util.List;
import java.util.Map;

import com.example.ATA.IT.dto.JobsDto;

public interface SalarySurvey3JdbcRepository {

    List<JobsDto> quaryData(Map<String, String> allParams);
}

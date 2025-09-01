package com.example.ATA.IT.service.inf;

import java.util.List;
import java.util.Map;

import com.example.ATA.IT.dto.JobsDto;

public interface JobsInf {
  List<JobsDto> getJobsData( Map<String, String> allParams);
}

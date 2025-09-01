package com.example.ATA.IT.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.ATA.IT.dto.JobsDto;
import com.example.ATA.IT.service.inf.JobsInf;

@RestController
@RequestMapping("/api/job_data")
public class JobDataController {

    @Autowired
    private JobsInf jobsInf;

    @GetMapping("")
    public ResponseEntity<List<JobsDto>> getData(@RequestParam Map<String, String> allParams) {
        List<JobsDto> res = jobsInf.getJobsData(allParams);
        return new ResponseEntity<List<JobsDto>>(res,HttpStatus.OK);
    }
}

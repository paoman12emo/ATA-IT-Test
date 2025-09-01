package com.example.ATA.IT.repository.impl;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.ATA.IT.dto.JobsDto;
import com.example.ATA.IT.repository.helper.JobSqlHelper;
import com.example.ATA.IT.repository.inf.SalarySurvey3JdbcRepository;


@Repository
public class SalarySurvey3JdbcRepositoryImpl implements SalarySurvey3JdbcRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Override
    public List<JobsDto> quaryData(Map<String, String> allParams) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();

        if (allParams.containsKey("sort")) {
            // ---- SORT branch: select all columns, only ORDER BY ----
            sql.append(JobSqlHelper.selectAllClause())
                    .append(" FROM `salary_survey-3` ");
            String orderBy = JobSqlHelper.buildOrderBy(allParams.get("sort"), allParams.get("sort_type"));
            if (!orderBy.isEmpty()) {
                sql.append(" ORDER BY ").append(orderBy);
            }

        } else if (allParams.containsKey("fields")) {
            // ---- FIELDS branch: dynamic SELECT columns, no filters/sort ----
            Set<String> fields = JobSqlHelper.parseCsvLower(allParams.get("fields"));
            sql.append(JobSqlHelper.selectFieldsClause(fields))
                    .append(" FROM `salary_survey-3` ");

        } else if (!allParams.isEmpty()) {
            // ---- FILTERS branch: select all columns, WHERE only ----
            sql.append(JobSqlHelper.selectAllClause())
                    .append(" FROM `salary_survey-3` WHERE 1=1 ");

            // job_title substring
            String title = JobSqlHelper.firstNonBlank(allParams.get("job_title"), allParams.get("title"));
            if (JobSqlHelper.isNotBlank(title)) {
                sql.append(" AND LOWER(`Job Title`) LIKE ? ");
                args.add("%" + title.toLowerCase() + "%");
            }

            // gender exact (allow CSV: male,female)
            String gender = allParams.get("gender");
            if (JobSqlHelper.isNotBlank(gender)) {
                List<String> gs = new ArrayList<>(JobSqlHelper.parseCsvLower(gender));
                if (!gs.isEmpty()) {
                    sql.append(" AND LOWER(`Gender`) IN (")
                            .append(gs.stream().map(x -> "?").collect(Collectors.joining(", ")))
                            .append(") ");
                    args.addAll(gs);
                }
            }

            // salary[gte] / salary_gte
            BigDecimal min = JobSqlHelper.parseDecimal(JobSqlHelper.firstNonBlank(allParams.get("salary[gte]"), allParams.get("salary_gte")));
            if (min != null) {
                sql.append(" AND CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) >= ? ");
                args.add(min);
            }

            // salary[lte] / salary_lte
            BigDecimal max = JobSqlHelper.parseDecimal(JobSqlHelper.firstNonBlank(allParams.get("salary[lte]"), allParams.get("salary_lte")));
            if (max != null) {
                sql.append(" AND CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) <= ? ");
                args.add(max);
            }
        } else {
            // default: return everything (all columns)
            sql.append(JobSqlHelper.selectAllClause())
                    .append(" FROM `salary_survey-3` ");
        }

        return jdbcTemplate.query(sql.toString(), args.toArray(), (ResultSet rs) -> {
            List<JobsDto> list = new ArrayList<>();
            Set<String> cols = JobSqlHelper.columnLabels(rs); // available aliases in this SELECT

            while (rs.next()) {
                JobsDto d = new JobsDto();

                if (cols.contains("job_title"))
                    d.setJobTitle(rs.getString("job_title"));
                if (cols.contains("salary"))
                    d.setSalary(rs.getString("salary"));
                if (cols.contains("gender"))
                    d.setGender(rs.getString("gender"));
                if (cols.contains("employer"))
                    d.setEmployer(rs.getString("employer"));
                if (cols.contains("location"))
                    d.setLocation(rs.getString("location"));

                if (cols.contains("years_at_employer")) {
                    d.setYearsAtEmployer(rs.getString("years_at_employer"));
                }
                if (cols.contains("years_of_experience")) {
                    d.setYearsAtEmployer(rs.getString("years_of_experience"));
                }

                if (cols.contains("signing_bonus"))
                    d.setSigningBonus(rs.getString("signing_bonus"));
                if (cols.contains("annual_bonus"))
                    d.setAnnualBonus(rs.getString("annual_bonus"));
                if (cols.contains("annual_stock_value_bonus"))
                    d.setAnnualStockValueBonus(rs.getString("annual_stock_value_bonus"));
                if (cols.contains("additional_comments"))
                    d.setAdditionalComments(rs.getString("additional_comments"));

                list.add(d);
            }
            return list;
        });
    }

   
}

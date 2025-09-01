package com.example.ATA.IT.repository.helper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public final class JobSqlHelper {

    private JobSqlHelper() {}

    /** Quoted table name (hyphen) */
    public static final String TABLE = "`salary_survey-3`";

    /** SELECT list with safe aliases for all fields */
    public static String selectAllClause() {
        return ""
            + "SELECT "
            + "  `Job Title` AS job_title, "
            + "  CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) AS salary, "
            + "  `Gender` AS gender, "
            + "  `Employer` AS employer, "
            + "  `Location` AS location, "
            + "  CAST(NULLIF(`Years at Employer`,'') AS SIGNED) AS years_at_employer, "
            + "  CAST(NULLIF(`Years of Experience`,'') AS SIGNED) AS years_of_experience, "
            + "  CAST(REPLACE(NULLIF(`Signing Bonus`,''), ',', '') AS DECIMAL(15,2)) AS signing_bonus, "
            + "  CAST(REPLACE(NULLIF(`Annual Bonus`,''), ',', '') AS DECIMAL(15,2)) AS annual_bonus, "
            + "  CAST(REPLACE(NULLIF(`Annual Stock Value/Bonus`,''), ',', '') AS DECIMAL(15,2)) AS annual_stock_value_bonus, "
            + "  `Additional Comments` AS additional_comments ";
    }

    /** Build SELECT list for sparse fields */
    public static String selectFieldsClause(Set<String> fields) {
        if (fields == null || fields.isEmpty()) return selectAllClause();
        List<String> exprs = new ArrayList<>();
        for (String f : fields) {
            switch (f.toLowerCase()) {
                case "job_title" -> exprs.add("`Job Title` AS job_title");
                case "salary" -> exprs.add("CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) AS salary");
                case "gender" -> exprs.add("`Gender` AS gender");
                case "employer" -> exprs.add("`Employer` AS employer");
                case "location" -> exprs.add("`Location` AS location");
                case "years_at_employer" -> exprs.add("CAST(NULLIF(`Years at Employer`,'') AS SIGNED) AS years_at_employer");
                case "years_of_experience" -> exprs.add("CAST(NULLIF(`Years of Experience`,'') AS SIGNED) AS years_of_experience");
                case "signing_bonus" -> exprs.add("CAST(REPLACE(NULLIF(`Signing Bonus`,''), ',', '') AS DECIMAL(15,2)) AS signing_bonus");
                case "annual_bonus" -> exprs.add("CAST(REPLACE(NULLIF(`Annual Bonus`,''), ',', '') AS DECIMAL(15,2)) AS annual_bonus");
                case "annual_stock_value_bonus" -> exprs.add("CAST(REPLACE(NULLIF(`Annual Stock Value/Bonus`,''), ',', '') AS DECIMAL(15,2)) AS annual_stock_value_bonus");
                case "additional_comments" -> exprs.add("`Additional Comments` AS additional_comments");
                default -> { /* ignore unknown */ }
            }
        }
        if (exprs.isEmpty()) return selectAllClause();
        return "SELECT " + String.join(", ", exprs);
    }

    /** Map sort=job_title,-salary or sort+sort_type into a safe ORDER BY */
    public static String buildOrderBy(String rawSort, String sortType) {
        if (rawSort == null || rawSort.isBlank()) return "";
        List<String> pieces = new ArrayList<>();
        String[] toks = rawSort.split(",");
        for (String tok : toks) {
            String t = tok.trim();
            if (t.isEmpty()) continue;
            boolean desc = t.startsWith("-");
            String field = desc ? t.substring(1) : t;

            if (!desc && sortType != null && !sortType.isBlank() && toks.length == 1) {
                desc = "DESC".equalsIgnoreCase(sortType);
            }

            String colExpr = switch (field) {
                case "job_title", "title", "jobTitle" -> "LOWER(`Job Title`)";
                case "salary" -> "CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2))";
                case "gender" -> "LOWER(`Gender`)";
                case "employer" -> "LOWER(`Employer`)";
                case "location" -> "LOWER(`Location`)";
                case "years_at_employer" -> "CAST(NULLIF(`Years at Employer`,'') AS SIGNED)";
                case "years_of_experience" -> "CAST(NULLIF(`Years of Experience`,'') AS SIGNED)";
                default -> "LOWER(`Job Title`)";
            };
            pieces.add(colExpr + (desc ? " DESC" : " ASC"));
        }
        return String.join(", ", pieces);
    }

    /** Append WHERE predicates for filters; add JDBC args in order */
    public static void appendFilters(StringBuilder sql, List<Object> args, Map<String,String> p) {
        // title
        String title = firstNonBlank(p.get("job_title"), p.get("title"));
        if (isNotBlank(title)) {
            sql.append(" AND LOWER(`Job Title`) LIKE ? ");
            args.add("%" + title.toLowerCase() + "%");
        }

        // gender CSV
        String gender = p.get("gender");
        if (isNotBlank(gender)) {
            List<String> gs = new ArrayList<>(parseCsvLower(gender));
            if (!gs.isEmpty()) {
                sql.append(" AND LOWER(`Gender`) IN (")
                   .append(gs.stream().map(x -> "?").collect(Collectors.joining(", ")))
                   .append(") ");
                args.addAll(gs);
            }
        }

        // salary range
        BigDecimal min = parseDecimal(firstNonBlank(p.get("salary[gte]"), p.get("salary_gte")));
        if (min != null) {
            sql.append(" AND CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) >= ? ");
            args.add(min);
        }
        BigDecimal max = parseDecimal(firstNonBlank(p.get("salary[lte]"), p.get("salary_lte")));
        if (max != null) {
            sql.append(" AND CAST(REPLACE(`Salary`, ',', '') AS DECIMAL(15,2)) <= ? ");
            args.add(max);
        }
    }

    /** ResultSet column labels present in this SELECT */
    public static Set<String> columnLabels(ResultSet rs) throws SQLException {
        var md = rs.getMetaData();
        Set<String> s = new HashSet<>();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            s.add(md.getColumnLabel(i).toLowerCase());
        }
        return s;
    }

    // ---------- small utils ----------
    public static Set<String> parseCsvLower(String csv) {
        if (csv == null || csv.isBlank()) return new LinkedHashSet<>();
        return Arrays.stream(csv.split(","))
            .map(String::trim).filter(s -> !s.isEmpty())
            .map(String::toLowerCase)
            .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static String firstNonBlank(String... vals) {
        if (vals == null) return null;
        for (String v : vals) if (v != null && !v.isBlank()) return v.trim();
        return null;
    }

    public static boolean isNotBlank(String s) { return s != null && !s.isBlank(); }

    public static BigDecimal parseDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.replace(",", "").trim()); }
        catch (NumberFormatException e) { return null; }
    }
}

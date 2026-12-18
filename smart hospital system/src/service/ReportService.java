package service;

import common.Result;
import service.dto.ReportType;
import java.time.LocalDate;

public interface ReportService {


    Result generate(ReportType type, LocalDate from, LocalDate to);

    default Result generateSummary() {
        return generate(ReportType.FINANCIAL_SUMMARY, null, null);
    }
}

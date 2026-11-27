package com.financetracker.service;

import com.financetracker.exception.ApiException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import org.springframework.http.HttpStatus;

final class MonthUtils {

    private MonthUtils() {
    }

    static YearMonth parseOrDefault(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        return parseStrict(month);
    }

    static YearMonth parseOptional(String month) {
        if (month == null || month.isBlank()) {
            return null;
        }
        return parseStrict(month);
    }

    private static YearMonth parseStrict(String month) {
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid month format. Expected YYYY-MM");
        }
    }
}

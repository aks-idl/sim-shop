package model;

import java.time.LocalDate;

/**
 * Одна запись журнала оформлений SIM-карт.
 */
public record SimSale(
        LocalDate date,
        String fullName,
        String passportSeries,
        String passportNumber,
        String departmentCode,
        String phone,
        String tariff,
        int price
) {
}

package org.example.exceptions;

import java.time.LocalDate;

public class RateNotFoundException extends RuntimeException {
    public RateNotFoundException(String tableType, String currencyCode, LocalDate date) {
        super(String.format("Currency %s for %s not found for date %s", currencyCode, tableType.equals("C") ? "SELL" : "MID", date));
    }
}

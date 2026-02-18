package org.example.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateResponse(String currencyCode, LocalDate date, BigDecimal rate) {
}

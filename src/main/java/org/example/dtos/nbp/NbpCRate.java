package org.example.dtos.nbp;

import java.math.BigDecimal;

public record NbpCRate(String no, String effectiveDate, BigDecimal bid, BigDecimal ask) {
}

package org.example.dtos.nbp;

import java.math.BigDecimal;

public record NbpARate(String no, String effectiveDate, BigDecimal mid) {
}

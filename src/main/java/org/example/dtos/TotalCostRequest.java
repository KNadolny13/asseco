package org.example.dtos;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record TotalCostRequest(@NotNull LocalDate date, @NotEmpty Map<String, BigDecimal> currencies) {}
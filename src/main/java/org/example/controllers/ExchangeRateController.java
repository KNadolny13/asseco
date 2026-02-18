package org.example.controllers;

import org.example.dtos.ExchangeRateResponse;
import org.example.dtos.TotalCostRequest;
import org.example.dtos.TotalCostResponse;
import org.example.services.ExchangeRateService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/exchange-rates")
public class ExchangeRateController {

    private final ExchangeRateService service;

    public ExchangeRateController(ExchangeRateService service) {
        this.service = service;
    }

    @GetMapping("/{currencyCode}/{date}")
    public ResponseEntity<ExchangeRateResponse> getSellRate(@PathVariable String currencyCode,
                                                            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        ExchangeRateResponse rate = service.getSellRate(currencyCode, date);
        return ResponseEntity.ok(rate);
    }

    @PostMapping("/total-cost")
    public ResponseEntity<TotalCostResponse> calculateTotalCost(@Valid @RequestBody TotalCostRequest request) {
        TotalCostResponse response = service.calculateTotalCost(request);
        return ResponseEntity.ok(response);
    }
}

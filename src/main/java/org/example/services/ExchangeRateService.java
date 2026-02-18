package org.example.services;

import org.example.dtos.ExchangeRateResponse;
import org.example.dtos.TotalCostRequest;
import org.example.dtos.TotalCostResponse;
import org.example.dtos.nbp.NbpTableAResponse;
import org.example.dtos.nbp.NbpTableCResponse;
import org.example.enitities.CurrencyExchangeRate;
import org.example.exceptions.FutureDateException;
import org.example.exceptions.RateNotFoundException;
import org.example.repositories.CurrencyExchangeRateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);


    private final CurrencyExchangeRateRepository repository;

    private final RestTemplate restTemplate;

    public ExchangeRateService(CurrencyExchangeRateRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    public ExchangeRateResponse getSellRate(String currencyCode, LocalDate date) {
        validateFutureDate(date);
        return repository.findByCurrencyCodeAndDateOfPublication(currencyCode, date)
                .map(rate -> mapToResponse(currencyCode, date, rate.getSellRate()))
                .orElseGet(() -> fetchAndCacheSellRate(currencyCode, date));
    }

    public TotalCostResponse calculateTotalCost(TotalCostRequest request) {
        if (request.currencies() == null || request.currencies().isEmpty()) {
            return new TotalCostResponse(BigDecimal.ZERO);
        }
        if (request.date() == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        validateFutureDate(request.date());

        BigDecimal total = request.currencies().entrySet().stream()
                .map(entry -> {
                    String currencyCode = entry.getKey().toUpperCase();
                    BigDecimal amount = entry.getValue();
                    BigDecimal midRate = getOrFetchMidRate(currencyCode, request.date());
                    return midRate.multiply(amount);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TotalCostResponse(total);
    }

    private BigDecimal getOrFetchMidRate(String currencyCode, LocalDate date) {
        return repository.findByCurrencyCodeAndDateOfPublication(currencyCode, date)
                .map(CurrencyExchangeRate::getMidRate)
                .orElseGet(() -> fetchAndCacheMidRate(currencyCode, date));
    }

    private BigDecimal fetchAndCacheMidRate(String currencyCode, LocalDate date) {
        log.info("Mid rate not found in cache for {} at {}", currencyCode, date);

        CurrencyExchangeRate currencyExchangeRate = fetchDataFromAPI(currencyCode, date);

        return currencyExchangeRate.getMidRate();
    }

    private ExchangeRateResponse fetchAndCacheSellRate(String currencyCode, LocalDate date) {
        log.info("Cache not found for {} in {}", currencyCode, date);
        CurrencyExchangeRate currencyExchangeRate = fetchDataFromAPI(currencyCode, date);

        return mapToResponse(currencyCode, date, currencyExchangeRate.getSellRate());
    }

    private CurrencyExchangeRate fetchDataFromAPI(String currencyCode, LocalDate date) {
        String tableCUrl = String.format(
                "https://api.nbp.pl/api/exchangerates/rates/c/%s/%s/?format=json",
                currencyCode.toLowerCase(), date);

        String tableAUrl = String.format(
                "https://api.nbp.pl/api/exchangerates/rates/a/%s/%s/?format=json",
                currencyCode.toLowerCase(), date);

        NbpTableCResponse tableC = restTemplate.getForObject(tableCUrl, NbpTableCResponse.class);

        if (tableC == null || tableC.rates().isEmpty()) {
            throw new RateNotFoundException("C", currencyCode, date);
        }
        BigDecimal askRate = tableC.rates().get(0).ask();

        NbpTableAResponse tableA = restTemplate.getForObject(tableAUrl, NbpTableAResponse.class);
        BigDecimal midRate = null;
        if (tableA != null && !tableA.rates().isEmpty()) {
            midRate = tableA.rates().get(0).mid();
        }

        CurrencyExchangeRate entity = new CurrencyExchangeRate();
        entity.setCurrencyCode(currencyCode);
        entity.setDateOfPublication(date);
        entity.setSellRate(askRate);
        entity.setMidRate(midRate);
        repository.save(entity);

        return entity;
    }

    private void validateFutureDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new FutureDateException(date);
        }
    }

    private ExchangeRateResponse mapToResponse(String code, LocalDate date, BigDecimal rate) {
        return new ExchangeRateResponse(code, date, rate);
    }
}

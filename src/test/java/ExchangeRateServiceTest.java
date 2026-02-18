import org.example.dtos.ExchangeRateResponse;
import org.example.dtos.TotalCostRequest;
import org.example.dtos.TotalCostResponse;
import org.example.dtos.nbp.NbpARate;
import org.example.dtos.nbp.NbpCRate;
import org.example.enitities.CurrencyExchangeRate;
import org.example.exceptions.FutureDateException;
import org.example.repositories.CurrencyExchangeRateRepository;
import org.example.services.ExchangeRateService;
import org.example.dtos.nbp.NbpTableAResponse;
import org.example.dtos.nbp.NbpTableCResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private CurrencyExchangeRateRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExchangeRateService service;

    private final LocalDate date = LocalDate.of(2016, 4, 4);

    @Test
    void shouldReturnSellRateFromCache_whenExists() {
        CurrencyExchangeRate cached = new CurrencyExchangeRate();
        cached.setCurrencyCode("USD");
        cached.setDateOfPublication(date);
        cached.setSellRate(BigDecimal.TEN);

        when(repository.findByCurrencyCodeAndDateOfPublication("USD", date))
                .thenReturn(Optional.of(cached));
        ExchangeRateResponse response = service.getSellRate("USD", date);

        assertThat(response.rate()).isNotNull();
        assertThat(response.currencyCode()).isEqualTo("USD");
        verify(repository).findByCurrencyCodeAndDateOfPublication("USD", date);
        verifyNoInteractions(restTemplate);
    }

    @Test
    void shouldFetchFromNbpAndCache_whenCacheMiss() {
        when(repository.findByCurrencyCodeAndDateOfPublication("USD", date))
                .thenReturn(Optional.empty());

        NbpTableCResponse nbpC = new NbpTableCResponse(
                List.of(new NbpCRate("no", "date", BigDecimal.ONE, BigDecimal.TEN)));
        NbpTableAResponse nbpA = new NbpTableAResponse(
                List.of(new NbpARate("no", "date", BigDecimal.ONE)));

        when(restTemplate.getForObject(anyString(), eq(NbpTableCResponse.class))).thenReturn(nbpC);
        when(restTemplate.getForObject(anyString(), eq(NbpTableAResponse.class))).thenReturn(nbpA);

        ExchangeRateResponse response = service.getSellRate("USD", date);

        assertThat(response.rate()).isNotNull().isPositive();
        verify(repository).save(any(CurrencyExchangeRate.class));
        verify(restTemplate, times(2)).getForObject(anyString(), any());
    }

    @Test
    void shouldSumMultipleCurrencies_totalCost() {
        setupCachedMidRate("USD", date, BigDecimal.valueOf(4));
        setupCachedMidRate("EUR", date, BigDecimal.valueOf(5));

        TotalCostRequest request = new TotalCostRequest(date,
                Map.of("USD", BigDecimal.valueOf(10), "EUR", BigDecimal.valueOf(20)));

        TotalCostResponse response = service.calculateTotalCost(request);

        assertThat(response.totalCost()).isPositive();
        verify(repository, times(2)).findByCurrencyCodeAndDateOfPublication(anyString(), eq(date));
    }

    @Test
    void shouldHandleEmptyCurrencies() {
        TotalCostRequest emptyRequest = new TotalCostRequest(date, Map.of());
        TotalCostResponse response = service.calculateTotalCost(emptyRequest);

        assertThat(response.totalCost()).isZero();
        verifyNoInteractions(repository, restTemplate);
    }

    @Test
    void shouldRejectFutureDates() {
        LocalDate future = LocalDate.now().plusDays(1);

        assertThatThrownBy(() -> service.getSellRate("USD", future))
                .isInstanceOf(FutureDateException.class);
    }

    private void setupCachedMidRate(String code, LocalDate date, BigDecimal midRate) {
        CurrencyExchangeRate entity = new CurrencyExchangeRate();
        entity.setCurrencyCode(code);
        entity.setDateOfPublication(date);
        entity.setMidRate(midRate);
        when(repository.findByCurrencyCodeAndDateOfPublication(code, date))
                .thenReturn(Optional.of(entity));
    }
}

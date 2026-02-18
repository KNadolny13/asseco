package org.example.repositories;

import org.example.enitities.CurrencyExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface CurrencyExchangeRateRepository extends JpaRepository<CurrencyExchangeRate, Long> {

    Optional<CurrencyExchangeRate> findByCurrencyCodeAndDateOfPublication(String currencyCode, LocalDate date);
}

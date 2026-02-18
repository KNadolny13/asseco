package org.example.enitities;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "currency_exchange_rate",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_currency_date",
                        columnNames = {"currency_code", "date_of_publication"}
                )
        }
)
@Getter
@Setter
public class CurrencyExchangeRate extends BaseEntity {

    @Column(name = "date_of_publication", nullable = false)
    private LocalDate dateOfPublication;

    @Column(name = "currency_code", length = 3, nullable = false)
    private String currencyCode;

    @Column(name = "mid_rate", precision = 12, scale = 4)
    private BigDecimal midRate;

    @Column(name = "sell_rate", precision = 12, scale = 4)
    private BigDecimal sellRate;

    @Override
    protected void onCreate() {
        super.onCreate();
        normalize();
    }

    @PreUpdate
    private void normalize() {
        if (currencyCode != null) {
            currencyCode = currencyCode.toUpperCase();
        }
    }
}

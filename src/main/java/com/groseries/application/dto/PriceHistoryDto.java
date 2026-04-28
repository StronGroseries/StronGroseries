package com.groseries.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceHistoryDto {
    private Long id;
    private Long productId;
    private BigDecimal price;
    private LocalDate effectiveDate;

    public PriceHistoryDto() {}

    public PriceHistoryDto(Long id, Long productId, BigDecimal price, LocalDate effectiveDate) {
        this.id = id;
        this.productId = productId;
        this.price = price;
        this.effectiveDate = effectiveDate;
    }

    public Long id() { return id; }
    public Long productId() { return productId; }
    public BigDecimal price() { return price; }
    public LocalDate effectiveDate() { return effectiveDate; }
}
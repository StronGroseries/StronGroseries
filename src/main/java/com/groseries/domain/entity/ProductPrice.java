package com.groseries.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductPrice extends BaseEntity {
    private Long productId;
    private BigDecimal price;
    private LocalDate effectiveDate;

    public ProductPrice() {}

    public ProductPrice(Long id, Long productId, BigDecimal price, LocalDate effectiveDate) {
        super(id);
        this.productId = productId;
        this.price = price;
        this.effectiveDate = effectiveDate;
    }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; markUpdated(); }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; markUpdated(); }

    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; markUpdated(); }
}
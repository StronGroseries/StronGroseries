package com.groseries.domain.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class ProductPriceTest {

    @Test
    void shouldCreateProductPriceWithCorrectValues() {
        ProductPrice price = new ProductPrice(1L, 100L, BigDecimal.valueOf(25.50), LocalDate.of(2026, 4, 24));

        assertThat(price.getId())
            .as("ID should be 1")
            .isEqualTo(1L);
        assertThat(price.getProductId())
            .as("Product ID should be 100")
            .isEqualTo(100L);
        assertThat(price.getPrice())
            .as("Price should be 25.50")
            .isEqualByComparingTo(BigDecimal.valueOf(25.50));
        assertThat(price.getEffectiveDate())
            .as("Effective date should be 24/04/2026")
            .isEqualTo(LocalDate.of(2026, 4, 24));
    }

    @Test
    void shouldUpdatePrice() {
        ProductPrice price = new ProductPrice();
        price.setPrice(BigDecimal.valueOf(30.00));

        assertThat(price.getPrice())
            .as("Price should be updated to 30.00")
            .isEqualByComparingTo(BigDecimal.valueOf(30.00));
    }

    @Test
    void shouldHandleNullPrice() {
        ProductPrice price = new ProductPrice();
        price.setPrice(null);

        assertThat(price.getPrice())
            .as("Price should be null")
            .isNull();
    }

    @Test
    void shouldComparePricesCorrectly() {
        ProductPrice p1 = new ProductPrice(1L, 100L, BigDecimal.valueOf(10.00), LocalDate.now());
        ProductPrice p2 = new ProductPrice(2L, 100L, BigDecimal.valueOf(20.00), LocalDate.now());

        assertThat(p1.getPrice())
            .as("First price should be less than second price")
            .isLessThan(p2.getPrice());
        assertThat(p2.getPrice())
            .as("Second price should be greater than first price")
            .isGreaterThan(p1.getPrice());
    }

    @Test
    void shouldTrackEffectiveDate() {
        LocalDate today = LocalDate.now();
        ProductPrice price = new ProductPrice(1L, 1L, BigDecimal.valueOf(15.00), today);

        assertThat(price.getEffectiveDate())
            .as("Effective date should be today")
            .isBetween(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
    }

    @Test
    void shouldHandleDifferentPriceRanges() {
        ProductPrice cheap = new ProductPrice(1L, 1L, BigDecimal.valueOf(5.99), LocalDate.now());
        ProductPrice expensive = new ProductPrice(2L, 1L, BigDecimal.valueOf(199.99), LocalDate.now());

        assertThat(cheap.getPrice())
            .isLessThan(BigDecimal.TEN);
        assertThat(expensive.getPrice())
            .isGreaterThan(BigDecimal.valueOf(100));
    }

    @Test
    void shouldPreservePriceDataOnCopy() {
        ProductPrice original = new ProductPrice(42L, 99L, BigDecimal.valueOf(55.55), LocalDate.of(2026, 1, 15));
        ProductPrice copy = new ProductPrice();
        copy.setId(original.getId());
        copy.setProductId(original.getProductId());
        copy.setPrice(original.getPrice());
        copy.setEffectiveDate(original.getEffectiveDate());

        assertThat(copy.getId()).isEqualTo(original.getId());
        assertThat(copy.getProductId()).isEqualTo(original.getProductId());
        assertThat(copy.getPrice()).isEqualByComparingTo(original.getPrice());
        assertThat(copy.getEffectiveDate()).isEqualTo(original.getEffectiveDate());
    }
}
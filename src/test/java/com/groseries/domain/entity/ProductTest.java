package com.groseries.domain.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ProductTest {

    @Test
    void shouldCreateProductWithAllFields() {
        Product product = new Product(
            1L, 100L, "Leche", "7501234567890",
            "Litro", "Recurrente", "Lacteos"
        );

        assertThat(product.getId()).isEqualTo(1L);
        assertThat(product.getStoreId()).isEqualTo(100L);
        assertThat(product.getName())
            .as("Product name should be Leche")
            .isEqualTo("Leche")
            .isNotEmpty();
        assertThat(product.getBarcode())
            .as("Barcode should be 13 digits")
            .hasSize(13);
        assertThat(product.getUnit())
            .as("Unit should be Litro")
            .isEqualTo("Litro");
        assertThat(product.getProductType())
            .as("Product type should be Recurrente")
            .isEqualTo("Recurrente");
        assertThat(product.getCategory())
            .as("Category should be Lacteos")
            .isEqualTo("Lacteos");
    }

    @Test
    void shouldUpdateProductFields() {
        Product product = new Product();

        product.setName("Yogur");
        product.setBarcode("7509876543210");
        product.setUnit("Kilogramo");
        product.setProductType("Fijo");
        product.setCategory("Lacteos");

        assertThat(product.getName()).isEqualTo("Yogur");
        assertThat(product.getBarcode()).isEqualTo("7509876543210");
        assertThat(product.getUnit()).isEqualTo("Kilogramo");
        assertThat(product.getProductType()).isEqualTo("Fijo");
        assertThat(product.getCategory()).isEqualTo("Lacteos");
    }

    @Test
    void shouldSupportAllUnitTypes() {
        String[] units = {"Pieza", "Paquete", "Blister", "Caja", "Tarima", "Kilogramo", "Gramo", "Litro", "Mililitro"};

        for (String unit : units) {
            Product product = new Product();
            product.setUnit(unit);

            assertThat(product.getUnit())
                .as("Unit should be %s", unit)
                .isEqualTo(unit);
        }
    }

    @Test
    void shouldSupportAllProductTypes() {
        String[] types = {"Recurrente", "Fijo"};

        for (String type : types) {
            Product product = new Product();
            product.setProductType(type);

            assertThat(product.getProductType())
                .as("Product type should be %s", type)
                .isEqualTo(type);
        }
    }

    @Test
    void shouldIdentifyRecurrentVsFixedProducts() {
        Product recurrentProduct = new Product();
        recurrentProduct.setProductType("Recurrente");
        recurrentProduct.setName("Pan");

        Product fixedProduct = new Product();
        fixedProduct.setProductType("Fijo");
        fixedProduct.setName("Arroz");

        assertThat(recurrentProduct.getProductType())
            .as("Pan should be recurrente")
            .isEqualTo("Recurrente");
        assertThat(fixedProduct.getProductType())
            .as("Arroz should be fijo")
            .isEqualTo("Fijo");
        assertThat(recurrentProduct.getProductType())
            .as("Recurrent and fixed should be different")
            .isNotEqualTo(fixedProduct.getProductType());
    }

    @Test
    void shouldHandleNullBarcode() {
        Product product = new Product();
        product.setBarcode(null);

        assertThat(product.getBarcode())
            .as("Barcode should be null")
            .isNull();
    }

    @Test
    void shouldHandleNullCategory() {
        Product product = new Product();
        product.setCategory(null);

        assertThat(product.getCategory())
            .as("Category should be null")
            .isNull();
    }

    @Test
    void shouldGenerateUniqueIds() {
        Product p1 = new Product(1L, 1L, "Prod1", null, "Pieza", "Recurrente", null);
        Product p2 = new Product(2L, 1L, "Prod2", null, "Paquete", "Fijo", null);
        Product p3 = new Product(3L, 1L, "Prod3", null, "Kilogramo", "Recurrente", null);

        assertThat(p1.getId()).isEqualTo(1L);
        assertThat(p2.getId()).isEqualTo(2L);
        assertThat(p3.getId()).isEqualTo(3L);

        assertThat(p1.getId())
            .as("Products should have different IDs")
            .isNotEqualTo(p2.getId())
            .isNotEqualTo(p3.getId());
    }
}
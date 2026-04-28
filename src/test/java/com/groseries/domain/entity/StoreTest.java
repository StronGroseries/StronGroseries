package com.groseries.domain.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class StoreTest {

    @Test
    void shouldCreateStoreWithNameAndColor() {
        Store store = new Store(1L, "Walmart", "#FF0000");

        assertThat(store.getId()).isEqualTo(1L);
        assertThat(store.getName()).isEqualTo("Walmart");
        assertThat(store.getColor()).isEqualTo("#FF0000");
    }

    @Test
    void shouldUpdateStoreFields() {
        Store store = new Store();
        store.setName("Nuevo Super");
        store.setColor("#00FF00");

        assertThat(store.getName()).isEqualTo("Nuevo Super");
        assertThat(store.getColor()).isEqualTo("#00FF00");
    }

    @Test
    void shouldHandleNullColor() {
        Store store = new Store();
        store.setName("Test");
        store.setColor(null);

        assertThat(store.getName()).isEqualTo("Test");
        assertThat(store.getColor()).isNull();
    }

    @Test
    void shouldGenerateUniqueIds() {
        Store store1 = new Store(1L, "Store 1", "#FF0000");
        Store store2 = new Store(2L, "Store 2", "#00FF00");
        Store store3 = new Store(3L, "Store 3", "#0000FF");

        assertThat(store1.getId()).isEqualTo(1L);
        assertThat(store2.getId()).isEqualTo(2L);
        assertThat(store3.getId()).isEqualTo(3L);
        assertThat(store1.getId()).isNotEqualTo(store2.getId());
    }

    @Test
    void shouldDifferentiateStoresByName() {
        Store walmart = new Store(1L, "Walmart", "#FF0000");
        Store costco = new Store(2L, "Costco", "#00FF00");

        assertThat(walmart.getName()).isNotEqualTo(costco.getName());
        assertThat(walmart.getName()).isIn("Walmart", "Target", "Kroger");
        assertThat(costco.getName()).isIn("Costco", "Sam's Club", "BJ's");
    }
}
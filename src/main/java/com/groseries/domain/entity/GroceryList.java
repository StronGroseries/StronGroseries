package com.groseries.domain.entity;

import java.time.YearMonth;

public class GroceryList extends BaseEntity {
    private Long storeId;
    private String name;
    private YearMonth month;
    private boolean completed;

    public GroceryList() {}

    public GroceryList(Long id, Long storeId, String name, YearMonth month, boolean completed) {
        super(id);
        this.storeId = storeId;
        this.name = name;
        this.month = month;
        this.completed = completed;
    }

    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; markUpdated(); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; markUpdated(); }

    public YearMonth getMonth() { return month; }
    public void setMonth(YearMonth month) { this.month = month; markUpdated(); }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; markUpdated(); }
}
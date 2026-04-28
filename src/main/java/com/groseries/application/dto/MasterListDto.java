package com.groseries.application.dto;

import java.time.YearMonth;
import java.util.List;

public class MasterListDto {
    private YearMonth month;
    private List<GroceryListDto> storeLists;
    private java.math.BigDecimal totalEstimated;

    public MasterListDto() {}

    public MasterListDto(YearMonth month, List<GroceryListDto> storeLists, java.math.BigDecimal totalEstimated) {
        this.month = month;
        this.storeLists = storeLists;
        this.totalEstimated = totalEstimated;
    }

    public YearMonth month() { return month; }
    public List<GroceryListDto> storeLists() { return storeLists; }
    public java.math.BigDecimal totalEstimated() { return totalEstimated; }
}
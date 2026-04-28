package com.groseries.application.dto;

import java.math.BigDecimal;

public class MasterListSummaryDto {
    private Long id;
    private String month;
    private String storeNames;
    private BigDecimal total;

    public MasterListSummaryDto() {}

    public MasterListSummaryDto(Long id, String month, String storeNames, BigDecimal total) {
        this.id = id;
        this.month = month;
        this.storeNames = storeNames;
        this.total = total;
    }

    public Long id() { return id; }
    public String month() { return month; }
    public String storeNames() { return storeNames; }
    public BigDecimal total() { return total; }
}
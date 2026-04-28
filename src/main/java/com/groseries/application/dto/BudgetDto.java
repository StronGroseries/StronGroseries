package com.groseries.application.dto;

import java.math.BigDecimal;

public class BudgetDto {
    private String period;
    private int year;
    private int month;
    private BigDecimal estimatedBudget;
    private BigDecimal actualSpent;
    private BigDecimal difference;

    public BudgetDto() {}

    public BudgetDto(String period, int year, int month, BigDecimal estimatedBudget, BigDecimal actualSpent) {
        this.period = period;
        this.year = year;
        this.month = month;
        this.estimatedBudget = estimatedBudget;
        this.actualSpent = actualSpent;
        this.difference = estimatedBudget.subtract(actualSpent);
    }

    public String period() { return period; }
    public int year() { return year; }
    public int month() { return month; }
    public BigDecimal estimatedBudget() { return estimatedBudget; }
    public BigDecimal actualSpent() { return actualSpent; }
    public BigDecimal difference() { return difference; }
}
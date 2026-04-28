package com.groseries.domain.entity;

import java.math.BigDecimal;
import java.time.YearMonth;

public class Budget extends BaseEntity {
    private YearMonth period;
    private BigDecimal estimatedBudget;
    private BigDecimal actualSpent;

    public Budget() {}

    public Budget(Long id, YearMonth period, BigDecimal estimatedBudget, BigDecimal actualSpent) {
        super(id);
        this.period = period;
        this.estimatedBudget = estimatedBudget;
        this.actualSpent = actualSpent;
    }

    public YearMonth getPeriod() { return period; }
    public void setPeriod(YearMonth period) { this.period = period; markUpdated(); }

    public BigDecimal getEstimatedBudget() { return estimatedBudget; }
    public void setEstimatedBudget(BigDecimal estimatedBudget) { this.estimatedBudget = estimatedBudget; markUpdated(); }

    public BigDecimal getActualSpent() { return actualSpent; }
    public void setActualSpent(BigDecimal actualSpent) { this.actualSpent = actualSpent; markUpdated(); }
}
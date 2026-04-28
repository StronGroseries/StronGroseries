package com.groseries.presentation.controller;

import com.groseries.application.dto.BudgetDto;
import com.groseries.application.service.BudgetService;

import java.math.BigDecimal;
import java.util.List;

public class BudgetController {
    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    public List<BudgetDto> getMonthlyBudgets(int year) { return service.getMonthlyBudgets(year); }
    public List<BudgetDto> getYearlyBudgets() { return service.getYearlyBudgets(); }
    public BudgetDto getMonthlyBudget(int year, int month) { return service.getMonthlyBudget(year, month); }
    public BudgetDto reconcileBudget(BudgetDto budget, BigDecimal actualSpent) { return service.reconcileBudget(budget, actualSpent); }
    public BigDecimal getSuggestedRollover(int year, int month, Long masterListId) { return service.calculateSuggestedRollover(year, month, masterListId); }
}
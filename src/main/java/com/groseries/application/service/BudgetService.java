package com.groseries.application.service;

import com.groseries.application.dto.BudgetDto;
import com.groseries.domain.entity.Budget;
import com.groseries.domain.repository.BudgetRepository;
import com.groseries.domain.repository.GroceryItemRepository;
import com.groseries.domain.repository.GroceryListRepository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BudgetService {
    private final GroceryListRepository listRepository;
    private final GroceryItemRepository itemRepository;
    private final BudgetRepository budgetRepository;

    public BudgetService(GroceryListRepository listRepository, GroceryItemRepository itemRepository, BudgetRepository budgetRepository) {
        this.listRepository = listRepository;
        this.itemRepository = itemRepository;
        this.budgetRepository = budgetRepository;
    }

    public List<BudgetDto> getMonthlyBudgets(int year) {
        List<BudgetDto> budgets = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            YearMonth ym = YearMonth.of(year, month);
            BigDecimal estimated = calculateEstimatedForMonth(ym);
            Budget saved = budgetRepository.findByPeriod(ym).orElse(null);
            BigDecimal actualSpent = saved != null ? saved.getActualSpent() : BigDecimal.ZERO;
            budgets.add(new BudgetDto(getSpanishMonth(ym.getMonth()) + " " + year, year, month, estimated, actualSpent));
        }
        return budgets;
    }

    public List<BudgetDto> getYearlyBudgets() {
        Map<Integer, List<com.groseries.domain.entity.GroceryList>> byYear = listRepository.findAll().stream()
            .collect(Collectors.groupingBy(l -> l.getMonth().getYear()));

        return byYear.entrySet().stream()
            .map(entry -> {
                int year = entry.getKey();
                List<com.groseries.domain.entity.GroceryList> lists = entry.getValue();
                BigDecimal estimated = lists.stream()
                    .flatMap(l -> itemRepository.findByGroceryListId(l.getId()).stream())
                    .map(i -> {
                        BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                        return price.multiply(BigDecimal.valueOf(i.getQuantity()));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal actualSpent = BigDecimal.ZERO;
                for (int month = 1; month <= 12; month++) {
                    YearMonth ym = YearMonth.of(year, month);
                    Budget budget = budgetRepository.findByPeriod(ym).orElse(null);
                    if (budget != null && budget.getActualSpent() != null) {
                        actualSpent = actualSpent.add(budget.getActualSpent());
                    }
                }

                return new BudgetDto(String.valueOf(year), year, 0, estimated, actualSpent);
            })
            .collect(Collectors.toList());
    }

    public BudgetDto getMonthlyBudget(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        BigDecimal estimated = calculateEstimatedForMonth(ym);
        Budget saved = budgetRepository.findByPeriod(ym).orElse(null);
        BigDecimal actualSpent = saved != null ? saved.getActualSpent() : BigDecimal.ZERO;
        return new BudgetDto(getSpanishMonth(ym.getMonth()) + " " + year, year, month, estimated, actualSpent);
    }

    private BigDecimal calculateEstimatedForMonth(YearMonth ym) {
        return listRepository.findAll().stream()
            .filter(l -> l.getMonth().equals(ym))
            .flatMap(l -> itemRepository.findByGroceryListId(l.getId()).stream())
            .map(i -> {
                BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                return price.multiply(BigDecimal.valueOf(i.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BudgetDto reconcileBudget(BudgetDto budget, BigDecimal actualSpent) {
        YearMonth ym = YearMonth.of(budget.year(), budget.month());
        Budget entity = budgetRepository.findByPeriod(ym).orElse(null);
        if (entity == null) {
            entity = new Budget(null, ym, budget.estimatedBudget(), actualSpent);
        } else {
            entity.setEstimatedBudget(budget.estimatedBudget());
            entity.setActualSpent(actualSpent);
        }
        budgetRepository.save(entity);

        listRepository.findAll().stream()
            .filter(l -> l.getMonth().equals(ym))
            .forEach(l -> {
                l.setCompleted(true);
                listRepository.save(l);
            });

        return new BudgetDto(budget.period(), budget.year(), budget.month(),
            budget.estimatedBudget(), actualSpent);
    }

    public BigDecimal calculateSuggestedRollover(int currentYear, int currentMonth, Long masterListId) {
        YearMonth currentYm = YearMonth.of(currentYear, currentMonth);
        Budget currentBudget = budgetRepository.findByPeriod(currentYm).orElse(null);
        if (currentBudget == null) return BigDecimal.ZERO;

        BigDecimal estimatedBudget = currentBudget.getEstimatedBudget();
        BigDecimal actualSpent;

        if (masterListId != null) {
            actualSpent = calculateActualSpentForMasterList(masterListId);
        } else {
            actualSpent = currentBudget.getActualSpent();
        }

        BigDecimal unused = estimatedBudget.subtract(actualSpent);
        if (unused.compareTo(BigDecimal.ZERO) < 0) return BigDecimal.ZERO;

        BigDecimal avgMonthlySpend = calculateAverageMonthlySpend(currentYear, masterListId);
        if (avgMonthlySpend.compareTo(BigDecimal.ZERO) == 0) return unused;

        BigDecimal suggestedExtra = avgMonthlySpend.multiply(new BigDecimal("0.1"));
        return unused.compareTo(suggestedExtra) > 0 ? suggestedExtra : unused;
    }

    private BigDecimal calculateActualSpentForMasterList(Long masterListId) {
        return itemRepository.findByGroceryListId(masterListId).stream()
            .map(i -> {
                BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                return price.multiply(BigDecimal.valueOf(i.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateAverageMonthlySpend(int year, Long masterListId) {
        List<YearMonth> last6Months = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            last6Months.add(now.minusMonths(i));
        }

        BigDecimal totalSpent = BigDecimal.ZERO;
        int monthsWithData = 0;

        for (YearMonth ym : last6Months) {
            List<com.groseries.domain.entity.GroceryList> lists = listRepository.findAll().stream()
                .filter(l -> l.getMonth().equals(ym))
                .collect(Collectors.toList());

            if (masterListId != null) {
                lists = lists.stream()
                    .filter(l -> l.getId().equals(masterListId))
                    .collect(Collectors.toList());
            }

            BigDecimal monthSpent = lists.stream()
                .flatMap(l -> itemRepository.findByGroceryListId(l.getId()).stream())
                .map(i -> {
                    BigDecimal price = i.getPriceAtPurchase() != null ? i.getPriceAtPurchase() : BigDecimal.ZERO;
                    return price.multiply(BigDecimal.valueOf(i.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (monthSpent.compareTo(BigDecimal.ZERO) > 0) {
                totalSpent = totalSpent.add(monthSpent);
                monthsWithData++;
            }
        }

        return monthsWithData > 0 ? totalSpent.divide(BigDecimal.valueOf(monthsWithData), 2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    private String getSpanishMonth(java.time.Month month) {
        switch (month) {
            case JANUARY: return "Enero";
            case FEBRUARY: return "Febrero";
            case MARCH: return "Marzo";
            case APRIL: return "Abril";
            case MAY: return "Mayo";
            case JUNE: return "Junio";
            case JULY: return "Julio";
            case AUGUST: return "Agosto";
            case SEPTEMBER: return "Septiembre";
            case OCTOBER: return "Octubre";
            case NOVEMBER: return "Noviembre";
            case DECEMBER: return "Diciembre";
            default: return month.toString();
        }
    }
}
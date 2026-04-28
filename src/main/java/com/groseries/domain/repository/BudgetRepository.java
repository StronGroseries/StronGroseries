package com.groseries.domain.repository;

import com.groseries.domain.entity.Budget;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository {
    List<Budget> findAll();
    Optional<Budget> findByPeriod(YearMonth period);
    Budget save(Budget budget);
    void deleteById(Long id);
}
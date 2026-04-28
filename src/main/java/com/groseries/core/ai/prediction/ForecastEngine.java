package com.groseries.core.ai.prediction;

import com.groseries.core.model.BudgetForecast;
import com.groseries.core.model.UserContext;

import java.util.List;

public interface ForecastEngine {
    BudgetForecast forecast(UserContext context);
    double predictNextMonthSpending(UserContext context);
    List<Double> getTrend(UserContext context);
    boolean isAvailable();
}
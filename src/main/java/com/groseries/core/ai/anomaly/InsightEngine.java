package com.groseries.core.ai.anomaly;

import com.groseries.core.model.Insight;
import com.groseries.core.model.UserContext;
import java.util.List;

public interface InsightEngine {
    List<Insight> detectAnomalies(UserContext context);
    List<Insight> detectPriceAnomalies(UserContext context);
    List<Insight> detectSpendingAnomalies(UserContext context);
    List<Insight> detectDuplicatePurchases(UserContext context);
    List<Insight> detectHabitChanges(UserContext context);
    boolean isAvailable();
}
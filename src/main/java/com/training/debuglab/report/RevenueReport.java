package com.training.debuglab.report;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Revenue across all PLACED (not cancelled) orders: what customers actually paid.
 */
public record RevenueReport(int placedOrders, BigDecimal totalRevenue, Map<String, Integer> unitsSoldByProduct) {
}

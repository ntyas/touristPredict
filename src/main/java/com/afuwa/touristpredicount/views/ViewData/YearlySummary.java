package com.afuwa.touristpredicount.views.ViewData;

import java.util.Map;

public class YearlySummary {
    private int year;
    private Map<Integer, Integer> monthlyVisitors;

    public YearlySummary(int year, Map<Integer, Integer> monthlyVisitors) {
        this.year = year;
        this.monthlyVisitors = monthlyVisitors;
    }

    public int getYear() { return year; }

    public int getVisitorForMonth(int month) {
        return monthlyVisitors.getOrDefault(month, 0);
    }
}

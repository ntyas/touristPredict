package com.afuwa.touristpredicount.bean;

import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Nullable
public class DataHistories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int statisticId;

    private int numVisitor;
    private int monthData;
    private int yearData;

    public DataHistories(){

    }

    public DataHistories(int numVisitor, int monthData, int yearData){
        this.numVisitor = numVisitor;
        this.monthData = monthData;
        this.yearData = yearData;
    }

    public int getStatisticId() {
        return statisticId;
    }

    public void setStatisticId(int statisticId) {
        this.statisticId = statisticId;
    }

    public int getNumVisitor() {
        return numVisitor;
    }

    public void setNumVisitor(int numVisitor) {
        this.numVisitor = numVisitor;
    }

    public int getMonthData() {
        return monthData;
    }

    public void setMonthData(int monthData) {
        this.monthData = monthData;
    }

    public int getYearData() {
        return yearData;
    }

    public void setYearData(int yearData) {
        this.yearData = yearData;
    }
}

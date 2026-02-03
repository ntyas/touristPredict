package com.afuwa.touristpredicount;

import org.apache.commons.math3.stat.regression.SimpleRegression;

public class LinearRegressionCalculator {
    private SimpleRegression regression;

    public LinearRegressionCalculator() {
        regression = new SimpleRegression();
    }

    public void addData(double x, double y) {
        regression.addData(x, y);
    }

    public double getSlope() {
        return regression.getSlope();
    }

    public double getIntercept() {
        return regression.getIntercept();
    }

    public double predict(double x) {
        return regression.predict(x);
    }
}

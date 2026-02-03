package com.afuwa.touristpredicount.views;

import com.afuwa.touristpredicount.LinearRegressionCalculator;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ChartGenerator {
    public byte[] ChartGenerator(double[][] data, double a, double b) throws IOException {
        // Validasi data di awal agar tidak error di tengah jalan
        if (data == null || data.length == 0) {
            return new byte[0];
        }

        XYSeries scatterSeries = new XYSeries("Data Aktual");
        for (double[] point : data) {
            scatterSeries.add(point[0], point[1]);
        }

        XYSeries lineSeries = new XYSeries("Garis Regresi");
        double minX = data[0][0];
        double maxX = data[data.length - 1][0];
        lineSeries.add(minX, a + (b * minX));
        lineSeries.add(maxX, a + (b * maxX));

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(scatterSeries);
        dataset.addSeries(lineSeries);

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Tren Kunjungan", "Bulan ke-", "Jumlah",
                dataset, PlotOrientation.VERTICAL, true, false, false
        );

        // Styling Renderer
        XYPlot plot = (XYPlot) chart.getPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, false); // Titik saja
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesLinesVisible(1, true);  // Garis saja
        renderer.setSeriesShapesVisible(1, false);
        plot.setRenderer(renderer);

        // Menggunakan try-with-resources agar memori langsung dibebaskan
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ChartUtils.writeChartAsPNG(baos, chart, 500, 300); // Ukuran lebih kecil agar ringan
            return baos.toByteArray();
        }
    }
}

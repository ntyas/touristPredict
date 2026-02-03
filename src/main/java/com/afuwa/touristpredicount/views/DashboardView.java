package com.afuwa.touristpredicount.views;

import com.afuwa.touristpredicount.DataService;
import com.afuwa.touristpredicount.bean.DataHistories;
import com.afuwa.touristpredicount.views.ViewData.YearlySummary;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.vaadin.flow.component.grid.ColumnTextAlign.CENTER;

@Route(value="dashboard", layout = HomeView.class)
@CssImport("./styles/styles.css")
@Transactional(readOnly = true)
public class DashboardView extends VerticalLayout {

    @Autowired
    private DataService dataService;

    // Objek penampung hasil kalkulasi
    public static class CalculationResult {
        double a, b, mape;
        int predictionValue;
    }

    public DashboardView() {
        setSpacing(true);
        setPadding(true);
        setWidthFull();
    }

    @PostConstruct
    public void init() {
        List<DataHistories> allData = dataService.getDataHostories();
        if (allData == null || allData.isEmpty()) {
            add(new H3("Data historis kosong."));
            return;
        }

        add(new H3("Analisis Tren & Prediksi Kunjungan Wisatawan"));

        HorizontalLayout chartLayout = new HorizontalLayout();
        chartLayout.setWidthFull();
        chartLayout.setSpacing(true);

        // Render 3 Kriteria
        chartLayout.add(createChartSection(allData, 18, "Tren 18 Bulan"));
        chartLayout.add(createChartSection(allData, 12, "Tren 12 Bulan"));
        chartLayout.add(createChartSection(allData, 6, "Tren 6 Bulan"));

        add(chartLayout);
        add(createMapeDisclaimer());
        renderSummaryTable(allData);
    }

    // =========================================================
    // 1. LOGIKA PERHITUNGAN (SEPARATED LOGIC)
    // =========================================================

    /**
     * Menghitung nilai a dan b dari list data yang diberikan
     */
    private double[] calculateCoefficients(List<DataHistories> data) {
        int n = data.size();
        double sumX = 0, sumY = 0, sumX2 = 0, sumXY = 0;

        for (int i = 0; i < n; i++) {
            double x = i + 1; // Urutan 1, 2, 3...
            double y = data.get(i).getNumVisitor();
            sumX += x;
            sumY += y;
            sumX2 += x * x;
            sumXY += x * y;
        }
        System.out.println(" => "+ sumX+"|"+sumY+"|"+sumX2+"|"+sumXY);

        double denominator = (n * sumX2 - (sumX * sumX));
        double b = (denominator == 0) ? 0 : (n * sumXY - (sumX * sumY)) / denominator;
        double a = (sumY - (b * sumX)) / n;

        return new double[]{a, b};
    }

    /**
     * Menghitung MAPE secara spesifik:
     */
    private double calculateMAPE(List<DataHistories> trainingData, DataHistories actualData) {
        double[] coeffs = calculateCoefficients(trainingData);
        double a = coeffs[0];
        double b = coeffs[1];

        // Prediksi untuk titik selanjutnya (X = n + 1)
        double xNext = trainingData.size() + 1;
        double yPredicted = a + (b * xNext);
        double yActual = actualData.getNumVisitor();

        // Rumus MAPE: (ABS(Aktual - Prediksi) / Aktual) * 100
        return (Math.abs(yActual - yPredicted) / yActual) * 100;
    }

    /**
     * Menghitung Prediksi Masa Depan berdasarkan data yang tampil di Chart
     */
    private CalculationResult calculateDashboardAnalysis(List<DataHistories> chartData, List<DataHistories> fullList, int criteriaN) {
        CalculationResult result = new CalculationResult();

        // A. HITUNG GARIS UNTUK CHART & PREDIKSI MASA DEPAN
        double[] chartCoeffs = calculateCoefficients(chartData);
        result.a = chartCoeffs[0];
        result.b = chartCoeffs[1];
        // Prediksi bulan depan (titik setelah data terakhir di chart)
        result.predictionValue = (int) Math.round(result.a + (result.b * (chartData.size() + 1)));

        // B. HITUNG MAPE
        int totalSize = fullList.size();
        int startMape = Math.max(0, totalSize - (criteriaN + 1));
        List<DataHistories> mapeContext = fullList.subList(startMape, totalSize);

        List<DataHistories> trainForMape = mapeContext.subList(0, criteriaN);
        DataHistories testForMape = mapeContext.get(criteriaN);
        result.mape = calculateMAPE(trainForMape, testForMape);

        return result;
    }

    // =========================================================
    // 2. LOGIKA TAMPILAN (UI RENDER)
    // =========================================================

    private Div createChartSection(List<DataHistories> allData, int n, String title) {
        // Data untuk chart (Agustus 22 - Jan 24)
        int start = Math.max(0, allData.size() - n);
        List<DataHistories> chartList = new ArrayList<>(allData.subList(start, allData.size()));

        // Lakukan kalkulasi terpisah
        CalculationResult res = calculateDashboardAnalysis(chartList, allData, n);

        Div container = new Div();
        container.getStyle().set("border", "1px solid #ddd").set("padding", "15px").set("flex", "1").set("background", "white");

        try {
            // Persiapan data koordinat Chart
            double[][] points = new double[chartList.size()][2];
            for (int i = 0; i < chartList.size(); i++) {
                points[i][0] = i + 1;
                points[i][1] = chartList.get(i).getNumVisitor();
            }

            ChartGenerator gen = new ChartGenerator();
            byte[] img = gen.ChartGenerator(points, res.a, res.b);
            Image chartImg = new Image("data:image/png;base64," + Base64.getEncoder().encodeToString(img), title);
            chartImg.setWidthFull();

            // Info Teks
            DataHistories last = chartList.get(chartList.size() - 1);
            String nextMonth = getNextMonthLabel(last);

            container.add(new H3(title));
            container.add(chartImg);
            container.add(new Div(new Span("Prediksi " + nextMonth + ": "), new Span(String.valueOf(res.predictionValue))));

            Span mapeSpan = new Span(String.format("MAPE : %.2f%%", res.mape));
            mapeSpan.getStyle().set("color", "#27ae60").set("font-weight", "bold");
            container.add(new Div(mapeSpan));

        } catch (Exception e) {
            container.add(new Span("Error: " + e.getMessage()));
        }

        return container;
    }

    private String getNextMonthLabel(DataHistories last) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, last.getMonthData()); // Bulan di Java 0-11, database 1-12
        int year = (last.getMonthData() == 12) ? last.getYearData() + 1 : last.getYearData();
        String monthName = new SimpleDateFormat("MMMM", new Locale("id")).format(cal.getTime());
        return monthName + " " + year;
    }

    private void renderSummaryTable(List<DataHistories> histories) {
        Map<Integer, Map<Integer, Integer>> yearlyData = new HashMap<>();
        for (DataHistories h : histories) {
            yearlyData.computeIfAbsent(h.getYearData(), k -> new HashMap<>()).put(h.getMonthData(), h.getNumVisitor());
        }
        List<YearlySummary> summaryList = yearlyData.entrySet().stream()
                .map(entry -> new YearlySummary(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(YearlySummary::getYear).reversed()).collect(Collectors.toList());

        Grid<YearlySummary> grid = new Grid<>(YearlySummary.class, false);

        // Header Tahun
        grid.addColumn(YearlySummary::getYear)
                .setHeader("TAHUN")
                .setFrozen(true)
                .setWidth("100px")
                .setTextAlign(CENTER);

        // Array nama bulan untuk Header
        String[] namaBulan = {
                "JANUARI", "FEBRUARI", "MARET", "APRIL", "MEI", "JUNI",
                "JULI", "AGUSTUS", "SEPTEMBER", "OKTOBER", "NOVEMBER", "DESEMBER"
        };

        // Buat kolom untuk setiap bulan (1-12)
        for (int m = 1; m <= 12; m++) {
            final int mIdx = m;
            grid.addColumn(s -> {
                        Integer visitor = s.getVisitorForMonth(mIdx);
                        return (visitor == 0) ? "-" : visitor; // Tampilkan strip jika data 0/kosong
                    })
                    .setHeader(namaBulan[m - 1]) // Mengambil dari array (0-11)
                    .setTextAlign(CENTER)
                    .setAutoWidth(true);
        }

        grid.setItems(summaryList);
        grid.setAllRowsVisible(true); // Agar grid menyesuaikan tinggi konten

        add(new H3("Data Historis"), grid);
    }
    
    private Div createMapeDisclaimer() {
        Div box = new Div();
        box.getStyle()
                .set("background-color", "#e8f4fd") // Warna biru muda informatif
                .set("border-left", "5px solid #2196f3")
                .set("padding", "15px")
                .set("margin", "20px 0")
                .set("border-radius", "4px")
                .set("font-size", "14px")
                .set("color", "#0d47a1");

        box.add(new Span("ℹ️ "));

        box.add(new Span("**Disclaimer Metodologi Akurasi:** Nilai MAPE di atas merupakan hasil pengujian model " +
                "terhadap data Bulan Sebelumnya. Perhitungan dilakukan dengan membandingkan" +
                "Nilai Prediksi didasarkan pada data latih bulan-bulan sebelumnya dengan Nilai Aktual bulan terakhir." +
                "Hal ini digunakan sebagai acuan tingkat kepercayaan (akurasi) model sebelum memprediksi bulan mendatang."));

        return box;
    }
}
package com.afuwa.touristpredicount.views.DataManagement;

import com.afuwa.touristpredicount.bean.DataHistories;
import com.afuwa.touristpredicount.DataService;
import com.afuwa.touristpredicount.views.HomeView;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Route(value="data-management", layout = HomeView.class)
@PageTitle("Data Management | TouristPredicount")
public class DataManagement extends VerticalLayout implements BeforeEnterObserver {

    @Autowired
    private DataService dataService;

    private boolean isInitialized = false;
    private Grid<DataHistories> dataGrid;
    private List<DataHistories> dataHistoriesList;
    private NumberField visitorCountText = new NumberField("Jumlah Wisatawan");
    private Integer currentStatisticId = null;

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!isInitialized) {
            var params = event.getLocation().getQueryParameters().getParameters();
            String userIdLogin = params.containsKey("userIdLogin") ? params.get("userIdLogin").get(0) : "0";
            initView(userIdLogin);
            isInitialized = true;
        }
    }

    private void initView(String userIdLogin) {
        this.dataHistoriesList = dataService.getDataHostories();

        // --- 1. Filter Tahun ---
        Set<Integer> availableYears = dataHistoriesList.stream()
                .map(DataHistories::getYearData)
                .collect(Collectors.toCollection(TreeSet::new));

        int maxYear = availableYears.stream().max(Integer::compare).orElse(Calendar.getInstance().get(Calendar.YEAR));
        for (int i = 0; i <= 5; i++) availableYears.add(maxYear + i);

        Select<Integer> yearSelect = new Select<>();
        yearSelect.setLabel("Tahun Data");
        yearSelect.setItems(availableYears);
        yearSelect.setValue(maxYear);

        // --- 2. Setup Grid ---
        dataGrid = new Grid<>();
        dataGrid.addColumn(h -> getMonthName(h.getMonthData())).setHeader("Bulan").setComparator(DataHistories::getMonthData);
        dataGrid.addColumn(DataHistories::getNumVisitor).setHeader("Jumlah Kunjungan");

        // KOLOM AKSI (HAPUS)
        dataGrid.addComponentColumn(history -> {
            Button btnDelete = new Button("Hapus");
            btnDelete.getStyle().set("color", "white").set("background-color", "#e74c3c").set("cursor", "pointer");
            btnDelete.addClickListener(e -> {
                // Cek apakah ini data paling terakhir di database
                DataHistories absoluteLast = dataHistoriesList.get(dataHistoriesList.size() - 1);
                if (history.getStatisticId()==(absoluteLast.getStatisticId())) {
                    showConfirmDelete(history, userIdLogin);
                } else {
                    Notification n = Notification.show("Hanya data terbaru yang boleh dihapus demi integritas regresi.", 3000, Notification.Position.MIDDLE);
                    n.addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            });
            return btnDelete;
        }).setHeader("Aksi");

        dataGrid.setHeight("350px");
        updateDataGrid(maxYear, this.dataHistoriesList);

        // --- 3. Form Input/Update ---
        H3 formHeader = new H3("Tambah / Ubah Data");

        Map<Integer, String> monthNames = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) monthNames.put(i, getMonthName(i));

        Select<Integer> monthSelect = new Select<>();
        monthSelect.setLabel("Bulan");
        monthSelect.setItems(monthNames.keySet());
        monthSelect.setItemLabelGenerator(monthNames::get);

        monthSelect.addValueChangeListener(e -> updateVisitorCountField(e.getValue()));
        yearSelect.addValueChangeListener(e -> updateDataGrid(e.getValue().intValue(), this.dataHistoriesList));

        Button btnSave = new Button("Simpan Data");
        btnSave.getStyle().set("background-color", "#2ecc71").set("color", "white");

        FormLayout formLayout = new FormLayout(monthSelect, visitorCountText);

        btnSave.addClickListener(event -> {
            if(monthSelect.getValue() == null || visitorCountText.getValue() == null) {
                Notification.show("Lengkapi data terlebih dahulu!");
                return;
            }
            saveData(visitorCountText.getValue().intValue(), monthSelect.getValue(), yearSelect.getValue().intValue(), Integer.parseInt(userIdLogin), currentStatisticId);
        });

        // Susun Layout
        HorizontalLayout filterRow = new HorizontalLayout(yearSelect);
        filterRow.setWidthFull();
        filterRow.setJustifyContentMode(FlexComponent.JustifyContentMode.START);

        VerticalLayout formContainer = new VerticalLayout(formHeader, formLayout, btnSave);
        formContainer.setAlignItems(Alignment.CENTER);
        formContainer.setPadding(false);

        add(filterRow, dataGrid, formContainer);
    }

    private void saveData(Integer num, Integer month, Integer year, Integer uId, Integer sId) {
        int action = (sId == null) ? 1 : 2; // 1: Insert, 2: Update
        String result = dataService.executeStatisticProcedure(num, month, year, uId, sId, action);
        showStatusDialog(result.contains("Berhasil") ? "Sukses" : "Informasi", result, result.contains("Berhasil"));
    }

    private void showConfirmDelete(DataHistories item, String userIdLogin) {
        Dialog confirm = new Dialog();
        Button btnYes = new Button("Ya, Hapus", e -> {
            String res = dataService.executeStatisticProcedure(0, 0, 0, Integer.parseInt(userIdLogin), item.getStatisticId(), 3); // 3: Delete
            confirm.close();
            showStatusDialog("Terhapus", res, true);
        });
        btnYes.getStyle().set("background-color", "#e74c3c").set("color", "white");

        confirm.add(new VerticalLayout(
                new H3("Konfirmasi Hapus"),
                new Text("Hapus data " + getMonthName(item.getMonthData()) + " " + item.getYearData() + "?"),
                new HorizontalLayout(btnYes, new Button("Batal", e -> confirm.close()))
        ));
        confirm.open();
    }

    private void updateDataGrid(Integer year, List<DataHistories> all) {
        if (year == null || all == null) return;
        dataGrid.setItems(all.stream().filter(d -> d.getYearData() == (year)).toList());
    }

    private void updateVisitorCountField(Integer month) {
        this.currentStatisticId = null;
        if (month == null) {
            visitorCountText.setValue(0.0);
            return;
        }

        Optional<DataHistories> match = dataGrid.getGenericDataView().getItems()
                .filter(d -> d.getMonthData() == (month)).findFirst();

        if (match.isPresent()) {
            this.currentStatisticId = match.get().getStatisticId();
            visitorCountText.setValue((double) match.get().getNumVisitor());
        } else {
            visitorCountText.setValue(0.0);
        }
    }

    private String getMonthName(int m) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, m - 1);
        return new SimpleDateFormat("MMMM", new Locale("id", "ID")).format(cal.getTime());
    }

    private void showStatusDialog(String title, String msg, boolean success) {
        Dialog d = new Dialog();
        Button btnOk = new Button("OK", e -> {
            d.close();
            if (success) UI.getCurrent().getPage().reload();
        });
        VerticalLayout vl = new VerticalLayout(new H3(title), new Text(msg), btnOk);
        vl.setAlignItems(Alignment.CENTER);
        d.add(vl);
        d.open();
    }
}
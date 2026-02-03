package com.afuwa.touristpredicount.views;

import com.afuwa.touristpredicount.views.DataManagement.DataManagement;
import com.afuwa.touristpredicount.views.Login.LoginView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.VaadinSession;

public class HomeView extends AppLayout {

    public HomeView() {
        // Konfigurasi Header
        configureHeader();

        // Konfigurasi Drawer (Sidebar)
        configureDrawer();
    }

    private void configureHeader() {
        // Tombol Toggle Drawer (sudah disediakan AppLayout)
        DrawerToggle toggle = new DrawerToggle();

        // Judul Aplikasi
        H1 title = new H1("Tourist Tracker");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        // Set konten utama Header: Tombol toggle dan Judul
        addToNavbar(true, toggle, title); // 'true' menempatkan komponen di bagian atas header
    }

    private void configureDrawer() {
        // Buat konten untuk Sidebar (Drawer)
        VerticalLayout drawerContent = new VerticalLayout();

        // item navigasi di drawer
        if (isUserLoggedIn()) {
            drawerContent.add(
                    new RouterLink("Data Management", DataManagement.class)
            );
             drawerContent.add(new Button("Logout", e -> logout()));
        } else {
            drawerContent.add(
                    new RouterLink("Dashboard", DashboardView.class)
            );
            drawerContent.add(
                    new RouterLink("Login", LoginView.class) // Link ke rute "login"
            );
        }

        // Set konten drawer
        addToDrawer(drawerContent);

        // 💡 Kunci yang membuat Drawer TERTUTUP secara default:
        setDrawerOpened(false);
    }

    private void logout() {
        VaadinSession.getCurrent().setAttribute("isLoggedIn", false);
        UI.getCurrent().getPage().setLocation("dashboard");
    }

    private boolean isUserLoggedIn() {
        Boolean loggedIn = (Boolean) VaadinSession.getCurrent().getAttribute("isLoggedIn");
        return loggedIn != null && loggedIn;
    }
}

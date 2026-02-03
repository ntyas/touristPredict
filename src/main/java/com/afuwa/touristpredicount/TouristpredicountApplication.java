package com.afuwa.touristpredicount;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.component.page.AppShellConfigurator;

@SpringBootApplication
@Theme("my-theme")
public class TouristpredicountApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(TouristpredicountApplication.class, args);
    }
}

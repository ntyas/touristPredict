package com.afuwa.touristpredicount.views.Login;

import com.afuwa.touristpredicount.DataService;
import com.afuwa.touristpredicount.bean.Users;
import com.afuwa.touristpredicount.views.HomeView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "login", layout = HomeView.class)
@PageTitle("Login | TouristPredicount")
public class LoginView extends HorizontalLayout{
    @Autowired
    private DataService dataService;

    public LoginView() {
        LoginForm loginForm = new LoginForm();
        loginForm.getElement().getThemeList().add("small dark");
        loginForm.setForgotPasswordButtonVisible(false);
        loginForm.addLoginListener(loginEvent -> {
            loginProcess(loginEvent.getUsername(), loginEvent.getPassword());
        });

        add(loginForm);
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getElement().getStyle().set("background-color", "#B0DFE5");
        setHeight("100vh");
    }

    private void loginProcess(String email, String password) {
        try{
            Users dataLogin = dataService.getDataUser(email,DigestUtils.sha256Hex(password));
            VaadinSession.getCurrent().setAttribute("isLoggedIn", true);
            getUI().ifPresent(ui -> ui.getPage().setLocation("data-management?userIdLogin="+dataLogin.getUserId()));
        }catch (Exception e){
            Notification.show("Invalid username or password", 10000, Notification.Position.MIDDLE);
            UI.getCurrent().getPage().reload();
        }
    }
}

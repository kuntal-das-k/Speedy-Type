package com.speedytype;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Push
@Theme("speedytype")
public class SpeedyTypeApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(SpeedyTypeApplication.class, args);
    }
}

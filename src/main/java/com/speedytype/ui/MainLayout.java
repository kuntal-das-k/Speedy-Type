package com.speedytype.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;

import com.speedytype.ui.views.AnalyticsView;
import com.speedytype.ui.views.LeaderboardView;
import com.speedytype.ui.views.TypingTestView;

@CssImport("./styles/styles.css")
public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
    }

    private void createHeader() {
        // Logo & Title
        H1 logo = new H1("⚡ SPEEDY-TYPE");
        logo.addClassName("logo-text");
        logo.getStyle()
                .set("margin", "0")
                .set("font-size", "1.75rem")
                .set("cursor", "pointer");

        Span subtitle = new Span("Full-Stack Java Typing Platform");
        subtitle.getStyle()
                .set("color", "#94a3b8")
                .set("font-size", "0.85rem")
                .set("margin-left", "0.5rem");

        HorizontalLayout branding = new HorizontalLayout(logo, subtitle);
        branding.setAlignItems(FlexComponent.Alignment.BASELINE);

        // Navigation Tabs in Pure Java
        Tabs navTabs = new Tabs();
        navTabs.add(
                createTab(VaadinIcon.KEYBOARD, "Typing Test", TypingTestView.class),
                createTab(VaadinIcon.TROPHY, "Leaderboard", LeaderboardView.class),
                createTab(VaadinIcon.CHART, "Analytics", AnalyticsView.class)
        );
        navTabs.getStyle().set("margin-left", "auto");

        HorizontalLayout headerContainer = new HorizontalLayout(branding, navTabs);
        headerContainer.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        headerContainer.setWidthFull();
        headerContainer.addClassName("app-header");
        headerContainer.getStyle()
                .set("max-width", "1200px")
                .set("margin", "0 auto")
                .set("padding", "1rem 1.5rem");

        Header header = new Header(headerContainer);
        header.setWidthFull();
        header.getStyle().set("background", "rgba(15, 23, 42, 0.95)");

        addToNavbar(header);
    }

    private Tab createTab(VaadinIcon icon, String text, Class<? extends com.vaadin.flow.component.Component> navigationTarget) {
        Tab tab = new Tab();
        RouterLink link = new RouterLink(navigationTarget);
        
        HorizontalLayout layout = new HorizontalLayout(icon.create(), new Span(text));
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        
        link.add(layout);
        link.getStyle()
                .set("color", "#cbd5e1")
                .set("text-decoration", "none")
                .set("font-weight", "500");
                
        tab.add(link);
        return tab;
    }
}

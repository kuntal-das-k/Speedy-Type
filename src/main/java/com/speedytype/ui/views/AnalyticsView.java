package com.speedytype.ui.views;

import com.speedytype.model.TestResult;
import com.speedytype.service.LeaderboardService;
import com.speedytype.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "analytics", layout = MainLayout.class)
@PageTitle("Analytics | Speedy-Type")
public class AnalyticsView extends VerticalLayout {

    private final LeaderboardService leaderboardService;

    public AnalyticsView(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;

        addClassName("speedy-app-layout");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setPadding(true);
        setSpacing(true);

        initUI();
    }

    private void initUI() {
        VerticalLayout container = new VerticalLayout();
        container.setMaxWidth("1000px");
        container.setWidthFull();

        H2 title = new H2("📊 Typing Performance Analytics");
        title.getStyle().set("color", "#38bdf8").set("margin-bottom", "0.5rem");

        Span subtitle = new Span("Recent typing sessions and error metrics breakdown");
        subtitle.getStyle().set("color", "#94a3b8").set("margin-bottom", "1.5rem");

        // Tips Card
        VerticalLayout tipsCard = new VerticalLayout();
        tipsCard.addClassName("metric-card");
        tipsCard.getStyle().set("text-align", "left").set("margin-bottom", "1.5rem");

        H3 tipsTitle = new H3("💡 Speed & Accuracy Tips");
        tipsTitle.getStyle().set("color", "#38bdf8").set("margin", "0 0 0.5rem 0");

        Paragraph tipText = new Paragraph(
                "1. Maintain proper home-row finger placement (ASDF JKL;).\n" +
                "2. Focus on 100% accuracy first; speed naturally follows precision.\n" +
                "3. Practice Code Snippets to boost syntax typing speed for Java and JavaScript."
        );
        tipText.getStyle().set("color", "#cbd5e1").set("white-space", "pre-line");

        tipsCard.add(tipsTitle, tipText);

        // Recent Tests Grid
        H3 historyTitle = new H3("🕒 Recent Test Activity");
        historyTitle.getStyle().set("color", "#f8fafc").set("margin-top", "1rem");

        Grid<TestResult> grid = new Grid<>(TestResult.class, false);
        grid.getStyle()
                .set("background", "rgba(30, 41, 59, 0.8)")
                .set("border-radius", "1rem")
                .set("border", "1px solid rgba(255,255,255,0.08)");

        grid.addColumn(TestResult::getUsername).setHeader("User");
        grid.addColumn(TestResult::getWpm).setHeader("Net WPM").setSortable(true);
        grid.addColumn(TestResult::getRawWpm).setHeader("Raw WPM").setSortable(true);
        grid.addColumn(r -> r.getAccuracy() + "%").setHeader("Accuracy").setSortable(true);
        grid.addColumn(TestResult::getCategory).setHeader("Mode");
        grid.addColumn(r -> r.getCorrectChars() + " / " + r.getIncorrectChars()).setHeader("Correct / Errors");
        grid.addColumn(r -> r.getTimestamp() != null ? 
                r.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "N/A")
                .setHeader("Time");

        List<TestResult> recent = leaderboardService.getRecentResults();
        grid.setItems(recent);

        container.add(title, subtitle, tipsCard, historyTitle, grid);
        add(container);
    }
}

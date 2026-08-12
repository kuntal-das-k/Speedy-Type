package com.speedytype.ui.views;

import com.speedytype.model.TestResult;
import com.speedytype.service.LeaderboardService;
import com.speedytype.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "leaderboard", layout = MainLayout.class)
@PageTitle("Leaderboard | Speedy-Type")
public class LeaderboardView extends VerticalLayout {

    private final LeaderboardService leaderboardService;

    public LeaderboardView(LeaderboardService leaderboardService) {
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

        H2 title = new H2("🏆 Speed Typing Leaderboard");
        title.getStyle().set("color", "#38bdf8").set("margin-bottom", "0.5rem");

        Span subtitle = new Span("Top typing performances recorded on Speedy-Type");
        subtitle.getStyle().set("color", "#94a3b8").set("margin-bottom", "1.5rem");

        // Summary Stats Cards
        HorizontalLayout statsBar = createStatsCards();

        // High Scores Grid
        Grid<TestResult> grid = new Grid<>(TestResult.class, false);
        grid.getStyle()
                .set("background", "rgba(30, 41, 59, 0.8)")
                .set("border-radius", "1rem")
                .set("border", "1px solid rgba(255,255,255,0.08)");

        grid.addColumn(TestResult::getUsername).setHeader("Typer Name").setSortable(true);
        grid.addColumn(TestResult::getWpm).setHeader("WPM").setSortable(true);
        grid.addColumn(TestResult::getRawWpm).setHeader("Raw WPM").setSortable(true);
        grid.addColumn(result -> result.getAccuracy() + "%").setHeader("Accuracy").setSortable(true);
        grid.addColumn(TestResult::getDurationSeconds).setHeader("Time (s)").setSortable(true);
        grid.addColumn(TestResult::getCategory).setHeader("Category").setSortable(true);
        grid.addColumn(TestResult::getSpeedTier).setHeader("Badge").setSortable(true);
        grid.addColumn(result -> result.getTimestamp() != null ? 
                result.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "N/A")
                .setHeader("Date");

        List<TestResult> topScores = leaderboardService.getTopLeaderboard();
        grid.setItems(topScores);

        container.add(title, subtitle, statsBar, grid);
        add(container);
    }

    private HorizontalLayout createStatsCards() {
        VerticalLayout bestCard = createCard("BEST WPM", String.valueOf(leaderboardService.getMaxWpm()), "#06b6d4");
        VerticalLayout avgCard = createCard("AVG WPM", String.valueOf(leaderboardService.getAverageWpm()), "#38bdf8");
        VerticalLayout accCard = createCard("AVG ACCURACY", leaderboardService.getAverageAccuracy() + "%", "#10b981");
        VerticalLayout totalCard = createCard("TOTAL TESTS", String.valueOf(leaderboardService.getTotalTestsTaken()), "#f59e0b");

        HorizontalLayout layout = new HorizontalLayout(bestCard, avgCard, accCard, totalCard);
        layout.setWidthFull();
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.EVENLY);
        layout.getStyle().set("margin-bottom", "1.5rem");
        return layout;
    }

    private VerticalLayout createCard(String label, String value, String color) {
        Span valSpan = new Span(value);
        valSpan.getStyle().set("font-size", "2rem").set("font-weight", "700").set("color", color);

        Span lblSpan = new Span(label);
        lblSpan.getStyle().set("font-size", "0.8rem").set("color", "#94a3b8").set("font-weight", "600");

        VerticalLayout card = new VerticalLayout(valSpan, lblSpan);
        card.addClassName("metric-card");
        card.setPadding(false);
        return card;
    }
}

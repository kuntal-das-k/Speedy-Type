package com.speedytype.ui.views;

import com.speedytype.model.TestResult;
import com.speedytype.service.LeaderboardService;
import com.speedytype.service.ParagraphService;
import com.speedytype.service.TypingEngine;
import com.speedytype.ui.MainLayout;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "test", layout = MainLayout.class)
@PageTitle("Speedy-Type | Java Typing Test")
public class TypingTestView extends VerticalLayout {

    private final ParagraphService paragraphService;
    private final TypingEngine typingEngine;
    private final LeaderboardService leaderboardService;

    // Controls
    private RadioButtonGroup<Integer> durationSelect;
    private RadioButtonGroup<String> categorySelect;
    private TextField usernameField;

    // Live Display Metrics
    private Span liveWpmSpan;
    private Span liveAccuracySpan;
    private Span timerSpan;
    private ProgressBar timerProgressBar;

    // Text Display
    private Div typingTextContainer;
    private TextArea inputArea;
    private Button restartButton;

    // State Variables
    private String targetText = "";
    private int selectedDuration = 30; // seconds
    private String selectedCategory = "WORDS";
    private int remainingSeconds = 30;
    private boolean testActive = false;
    private boolean testFinished = false;

    // Timer Thread
    private ScheduledExecutorService timerScheduler;
    private ScheduledFuture<?> timerTask;

    public TypingTestView(ParagraphService paragraphService,
                          TypingEngine typingEngine,
                          LeaderboardService leaderboardService) {
        this.paragraphService = paragraphService;
        this.typingEngine = typingEngine;
        this.leaderboardService = leaderboardService;

        addClassName("speedy-app-layout");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setPadding(true);
        setSpacing(true);
        setWidthFull();

        initUI();
        resetTest();
    }

    private void initUI() {
        VerticalLayout contentContainer = new VerticalLayout();
        contentContainer.setMaxWidth("1000px");
        contentContainer.setWidthFull();
        contentContainer.setSpacing(true);

        // 1. Controls Bar
        HorizontalLayout controlsBar = createControlsBar();

        // 2. Metrics Dashboard Bar
        HorizontalLayout metricsBar = createMetricsBar();

        // 3. Typing Area Container
        typingTextContainer = new Div();
        typingTextContainer.addClassName("typing-box");
        typingTextContainer.setWidthFull();

        inputArea = new TextArea();
        inputArea.setPlaceholder("Start typing here to begin the test...");
        inputArea.setWidthFull();
        inputArea.setMinHeight("100px");
        inputArea.setValueChangeMode(ValueChangeMode.EAGER);
        inputArea.getStyle()
                .set("font-family", "'Fira Code', monospace")
                .set("font-size", "1.1rem")
                .set("background", "rgba(30, 41, 59, 0.9)")
                .set("color", "#f8fafc")
                .set("border-radius", "0.75rem");

        inputArea.addValueChangeListener(e -> onTypedValueChange(e.getValue()));

        // 4. Action Bar
        restartButton = new Button("Restart Test", VaadinIcon.REFRESH.create(), e -> resetTest());
        restartButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);
        restartButton.getStyle()
                .set("background", "linear-gradient(135deg, #06b6d4 0%, #3b82f6 100%)")
                .set("font-weight", "600")
                .set("border-radius", "9999px")
                .set("cursor", "pointer");

        HorizontalLayout actionBar = new HorizontalLayout(restartButton);
        actionBar.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        actionBar.setWidthFull();
        actionBar.getStyle().set("margin-top", "1rem");

        contentContainer.add(controlsBar, metricsBar, typingTextContainer, inputArea, actionBar);
        add(contentContainer);
    }

    private HorizontalLayout createControlsBar() {
        durationSelect = new RadioButtonGroup<>();
        durationSelect.setItems(15, 30, 60, 120);
        durationSelect.setValue(30);
        durationSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                this.selectedDuration = e.getValue();
                resetTest();
            }
        });

        categorySelect = new RadioButtonGroup<>();
        categorySelect.setItems("WORDS", "CODE", "QUOTES");
        categorySelect.setValue("WORDS");
        categorySelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                this.selectedCategory = e.getValue();
                resetTest();
            }
        });

        usernameField = new TextField();
        usernameField.setPlaceholder("Your Name");
        usernameField.setValue("Java Typer");
        usernameField.getStyle().set("width", "160px");

        HorizontalLayout group = new HorizontalLayout(
                new Span("Duration (s):"), durationSelect,
                new Span("Category:"), categorySelect,
                usernameField
        );
        group.setAlignItems(FlexComponent.Alignment.CENTER);
        group.setSpacing(true);
        group.addClassName("mode-chip-group");
        group.getStyle().set("margin-bottom", "1rem");

        return group;
    }

    private HorizontalLayout createMetricsBar() {
        liveWpmSpan = new Span("0");
        liveWpmSpan.addClassName("metric-value");
        VerticalLayout wpmCard = new VerticalLayout(liveWpmSpan, new Span("WPM"));
        wpmCard.addClassName("metric-card");
        wpmCard.setPadding(false);

        liveAccuracySpan = new Span("100%");
        liveAccuracySpan.addClassName("metric-value");
        liveAccuracySpan.getStyle().set("color", "#10b981");
        VerticalLayout accCard = new VerticalLayout(liveAccuracySpan, new Span("ACCURACY"));
        accCard.addClassName("metric-card");
        accCard.setPadding(false);

        timerSpan = new Span("30s");
        timerSpan.addClassName("metric-value");
        timerSpan.getStyle().set("color", "#f59e0b");
        VerticalLayout timeCard = new VerticalLayout(timerSpan, new Span("TIME REMAINING"));
        timeCard.addClassName("metric-card");
        timeCard.setPadding(false);

        timerProgressBar = new ProgressBar();
        timerProgressBar.setValue(1.0);
        timerProgressBar.setWidthFull();

        HorizontalLayout metricsLayout = new HorizontalLayout(wpmCard, accCard, timeCard);
        metricsLayout.setWidthFull();
        metricsLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.EVENLY);

        return metricsLayout;
    }

    private void resetTest() {
        stopTimer();
        testActive = false;
        testFinished = false;
        remainingSeconds = selectedDuration;

        timerSpan.setText(remainingSeconds + "s");
        liveWpmSpan.setText("0");
        liveAccuracySpan.setText("100%");
        timerProgressBar.setValue(1.0);

        targetText = paragraphService.getRandomParagraph(selectedCategory);
        inputArea.clear();
        inputArea.setReadOnly(false);
        inputArea.focus();

        renderTypingText("");
    }

    private void startTimer() {
        testActive = true;
        timerScheduler = Executors.newSingleThreadScheduledExecutor();
        UI ui = UI.getCurrent();

        timerTask = timerScheduler.scheduleAtFixedRate(() -> {
            if (ui != null && ui.isAttached()) {
                ui.access(() -> {
                    remainingSeconds--;
                    timerSpan.setText(remainingSeconds + "s");
                    timerProgressBar.setValue((double) remainingSeconds / selectedDuration);

                    // Update live metrics
                    updateLiveMetrics();

                    if (remainingSeconds <= 0) {
                        finishTest();
                    }
                });
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    private void stopTimer() {
        if (timerTask != null && !timerTask.isDone()) {
            timerTask.cancel(true);
        }
        if (timerScheduler != null && !timerScheduler.isShutdown()) {
            timerScheduler.shutdownNow();
        }
    }

    private void onTypedValueChange(String typedValue) {
        if (testFinished) return;

        if (!testActive && typedValue != null && !typedValue.isEmpty()) {
            startTimer();
        }

        renderTypingText(typedValue != null ? typedValue : "");
        updateLiveMetrics();

        // Check if finished entire text
        if (typedValue != null && typedValue.length() >= targetText.length()) {
            finishTest();
        }
    }

    private void updateLiveMetrics() {
        String typed = inputArea.getValue() != null ? inputArea.getValue() : "";
        int elapsed = selectedDuration - remainingSeconds;
        if (elapsed <= 0) elapsed = 1;

        TypingEngine.Metrics metrics = typingEngine.calculateMetrics(targetText, typed, elapsed);
        liveWpmSpan.setText(String.valueOf(metrics.getNetWpm()));
        liveAccuracySpan.setText(metrics.getAccuracy() + "%");
    }

    private void renderTypingText(String typed) {
        typingTextContainer.removeAll();

        StringBuilder htmlBuilder = new StringBuilder();
        int targetLen = targetText.length();
        int typedLen = typed.length();

        for (int i = 0; i < targetLen; i++) {
            char targetChar = targetText.charAt(i);
            String charStr = escapeHtml(String.valueOf(targetChar));
            if (targetChar == ' ') {
                charStr = "&nbsp;";
            }

            if (i < typedLen) {
                char typedChar = typed.charAt(i);
                if (typedChar == targetChar) {
                    htmlBuilder.append("<span class='char-correct'>").append(charStr).append("</span>");
                } else {
                    htmlBuilder.append("<span class='char-incorrect'>").append(charStr).append("</span>");
                }
            } else if (i == typedLen) {
                htmlBuilder.append("<span class='char-current'>").append(charStr).append("</span>");
            } else {
                htmlBuilder.append("<span class='char-upcoming'>").append(charStr).append("</span>");
            }
        }

        Html formattedHtml = new Html("<div>" + htmlBuilder.toString() + "</div>");
        typingTextContainer.add(formattedHtml);
    }

    private String escapeHtml(String input) {
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void finishTest() {
        stopTimer();
        testActive = false;
        testFinished = true;
        inputArea.setReadOnly(true);

        int elapsed = selectedDuration - remainingSeconds;
        if (elapsed <= 0) elapsed = 1;

        String typed = inputArea.getValue() != null ? inputArea.getValue() : "";
        TypingEngine.Metrics finalMetrics = typingEngine.calculateMetrics(targetText, typed, elapsed);

        // Save Result to H2 Database via LeaderboardService
        TestResult saved = TestResult.builder()
                .username(usernameField.getValue())
                .wpm(finalMetrics.getNetWpm())
                .rawWpm(finalMetrics.getRawWpm())
                .accuracy(finalMetrics.getAccuracy())
                .durationSeconds(selectedDuration)
                .category(selectedCategory)
                .correctChars(finalMetrics.getCorrectChars())
                .incorrectChars(finalMetrics.getIncorrectChars())
                .totalTypedChars(finalMetrics.getTotalTypedChars())
                .speedTier(finalMetrics.getSpeedTier())
                .build();

        leaderboardService.saveResult(saved);

        showResultModal(finalMetrics);
    }

    private void showResultModal(TypingEngine.Metrics metrics) {
        Dialog dialog = new Dialog();
        dialog.addClassName("result-dialog");
        dialog.setCloseOnOutsideClick(false);
        dialog.setWidth("500px");

        H2 title = new H2("🎉 Test Completed!");
        title.getStyle().set("color", "#38bdf8").set("margin-top", "0");

        Span speedBadge = new Span(metrics.getSpeedTier());
        speedBadge.addClassName("speed-badge");

        // Stats summary layout
        H3 wpmDisplay = new H3(metrics.getNetWpm() + " WPM");
        wpmDisplay.getStyle().set("font-size", "3rem").set("color", "#38bdf8").set("margin", "0.5rem 0");

        Paragraph details = new Paragraph(
                String.format("Accuracy: %.1f%% | Raw WPM: %d | Correct: %d | Errors: %d",
                        metrics.getAccuracy(), metrics.getRawWpm(), metrics.getCorrectChars(), metrics.getIncorrectChars())
        );
        details.getStyle().set("color", "#94a3b8");

        Button tryAgainBtn = new Button("Try Again", VaadinIcon.REFRESH.create(), e -> {
            dialog.close();
            resetTest();
        });
        tryAgainBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        tryAgainBtn.getStyle().set("background", "#06b6d4");

        Button leaderboardBtn = new Button("View Leaderboard", VaadinIcon.TROPHY.create(), e -> {
            dialog.close();
            UI.getCurrent().navigate(LeaderboardView.class);
        });
        leaderboardBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout dialogActions = new HorizontalLayout(tryAgainBtn, leaderboardBtn);
        dialogActions.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        dialogActions.setWidthFull();

        VerticalLayout dialogBody = new VerticalLayout(title, speedBadge, wpmDisplay, details, dialogActions);
        dialogBody.setAlignItems(FlexComponent.Alignment.CENTER);
        dialog.add(dialogBody);

        dialog.open();
    }
}

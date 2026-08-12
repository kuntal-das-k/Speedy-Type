package com.speedytype.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private int wpm;
    private int rawWpm;
    private double accuracy;
    private int durationSeconds;
    private String category; // WORDS, CODE, QUOTES, CUSTOM
    private int correctChars;
    private int incorrectChars;
    private int totalTypedChars;
    private String speedTier; // Speed Demon, Pro Typer, Master, Intermediate, Beginner
    
    private LocalDateTime timestamp;

    public TestResult() {
    }

    public TestResult(Long id, String username, int wpm, int rawWpm, double accuracy, int durationSeconds, String category, int correctChars, int incorrectChars, int totalTypedChars, String speedTier, LocalDateTime timestamp) {
        this.id = id;
        this.username = username;
        this.wpm = wpm;
        this.rawWpm = rawWpm;
        this.accuracy = accuracy;
        this.durationSeconds = durationSeconds;
        this.category = category;
        this.correctChars = correctChars;
        this.incorrectChars = incorrectChars;
        this.totalTypedChars = totalTypedChars;
        this.speedTier = speedTier;
        this.timestamp = timestamp;
    }

    @PrePersist
    public void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
        if (username == null || username.trim().isEmpty()) {
            username = "Anonymous Typer";
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getWpm() { return wpm; }
    public void setWpm(int wpm) { this.wpm = wpm; }

    public int getRawWpm() { return rawWpm; }
    public void setRawWpm(int rawWpm) { this.rawWpm = rawWpm; }

    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getCorrectChars() { return correctChars; }
    public void setCorrectChars(int correctChars) { this.correctChars = correctChars; }

    public int getIncorrectChars() { return incorrectChars; }
    public void setIncorrectChars(int incorrectChars) { this.incorrectChars = incorrectChars; }

    public int getTotalTypedChars() { return totalTypedChars; }
    public void setTotalTypedChars(int totalTypedChars) { this.totalTypedChars = totalTypedChars; }

    public String getSpeedTier() { return speedTier; }
    public void setSpeedTier(String speedTier) { this.speedTier = speedTier; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String username;
        private int wpm;
        private int rawWpm;
        private double accuracy;
        private int durationSeconds;
        private String category;
        private int correctChars;
        private int incorrectChars;
        private int totalTypedChars;
        private String speedTier;
        private LocalDateTime timestamp;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder wpm(int wpm) { this.wpm = wpm; return this; }
        public Builder rawWpm(int rawWpm) { this.rawWpm = rawWpm; return this; }
        public Builder accuracy(double accuracy) { this.accuracy = accuracy; return this; }
        public Builder durationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder correctChars(int correctChars) { this.correctChars = correctChars; return this; }
        public Builder incorrectChars(int incorrectChars) { this.incorrectChars = incorrectChars; return this; }
        public Builder totalTypedChars(int totalTypedChars) { this.totalTypedChars = totalTypedChars; return this; }
        public Builder speedTier(String speedTier) { this.speedTier = speedTier; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public TestResult build() {
            return new TestResult(id, username, wpm, rawWpm, accuracy, durationSeconds, category, correctChars, incorrectChars, totalTypedChars, speedTier, timestamp);
        }
    }
}

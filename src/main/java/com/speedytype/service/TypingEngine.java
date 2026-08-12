package com.speedytype.service;

import org.springframework.stereotype.Service;

@Service
public class TypingEngine {

    public static class Metrics {
        private int netWpm;
        private int rawWpm;
        private double accuracy;
        private int correctChars;
        private int incorrectChars;
        private int totalTypedChars;
        private int elapsedSeconds;
        private String speedTier;

        public Metrics() {
        }

        public Metrics(int netWpm, int rawWpm, double accuracy, int correctChars, int incorrectChars, int totalTypedChars, int elapsedSeconds, String speedTier) {
            this.netWpm = netWpm;
            this.rawWpm = rawWpm;
            this.accuracy = accuracy;
            this.correctChars = correctChars;
            this.incorrectChars = incorrectChars;
            this.totalTypedChars = totalTypedChars;
            this.elapsedSeconds = elapsedSeconds;
            this.speedTier = speedTier;
        }

        public int getNetWpm() { return netWpm; }
        public void setNetWpm(int netWpm) { this.netWpm = netWpm; }

        public int getRawWpm() { return rawWpm; }
        public void setRawWpm(int rawWpm) { this.rawWpm = rawWpm; }

        public double getAccuracy() { return accuracy; }
        public void setAccuracy(double accuracy) { this.accuracy = accuracy; }

        public int getCorrectChars() { return correctChars; }
        public void setCorrectChars(int correctChars) { this.correctChars = correctChars; }

        public int getIncorrectChars() { return incorrectChars; }
        public void setIncorrectChars(int incorrectChars) { this.incorrectChars = incorrectChars; }

        public int getTotalTypedChars() { return totalTypedChars; }
        public void setTotalTypedChars(int totalTypedChars) { this.totalTypedChars = totalTypedChars; }

        public int getElapsedSeconds() { return elapsedSeconds; }
        public void setElapsedSeconds(int elapsedSeconds) { this.elapsedSeconds = elapsedSeconds; }

        public String getSpeedTier() { return speedTier; }
        public void setSpeedTier(String speedTier) { this.speedTier = speedTier; }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private int netWpm;
            private int rawWpm;
            private double accuracy;
            private int correctChars;
            private int incorrectChars;
            private int totalTypedChars;
            private int elapsedSeconds;
            private String speedTier;

            public Builder netWpm(int netWpm) { this.netWpm = netWpm; return this; }
            public Builder rawWpm(int rawWpm) { this.rawWpm = rawWpm; return this; }
            public Builder accuracy(double accuracy) { this.accuracy = accuracy; return this; }
            public Builder correctChars(int correctChars) { this.correctChars = correctChars; return this; }
            public Builder incorrectChars(int incorrectChars) { this.incorrectChars = incorrectChars; return this; }
            public Builder totalTypedChars(int totalTypedChars) { this.totalTypedChars = totalTypedChars; return this; }
            public Builder elapsedSeconds(int elapsedSeconds) { this.elapsedSeconds = elapsedSeconds; return this; }
            public Builder speedTier(String speedTier) { this.speedTier = speedTier; return this; }

            public Metrics build() {
                return new Metrics(netWpm, rawWpm, accuracy, correctChars, incorrectChars, totalTypedChars, elapsedSeconds, speedTier);
            }
        }
    }

    /**
     * Calculates typing metrics based on target text, typed text, and duration elapsed.
     */
    public Metrics calculateMetrics(String targetText, String typedText, int elapsedSeconds) {
        if (elapsedSeconds <= 0) {
            elapsedSeconds = 1;
        }

        int correctChars = 0;
        int incorrectChars = 0;
        int totalTypedChars = typedText.length();

        int compareLen = Math.min(targetText.length(), typedText.length());
        for (int i = 0; i < compareLen; i++) {
            if (targetText.charAt(i) == typedText.charAt(i)) {
                correctChars++;
            } else {
                incorrectChars++;
            }
        }

        // Extra characters typed beyond target length are counted as incorrect
        if (typedText.length() > targetText.length()) {
            incorrectChars += (typedText.length() - targetText.length());
        }

        double timeInMinutes = elapsedSeconds / 60.0;

        // Standard WPM formula: (Characters / 5) / TimeInMinutes
        int rawWpm = (int) Math.round((totalTypedChars / 5.0) / timeInMinutes);

        // Net WPM subtracts uncorrected errors per minute
        int uncorrectedErrors = incorrectChars;
        int netWpm = (int) Math.round(((totalTypedChars / 5.0) - uncorrectedErrors) / timeInMinutes);
        if (netWpm < 0) {
            netWpm = 0;
        }

        double accuracy = totalTypedChars == 0 ? 100.0 : ((double) correctChars / totalTypedChars) * 100.0;
        accuracy = Math.round(accuracy * 10.0) / 10.0; // 1 decimal place

        String speedTier = determineSpeedTier(netWpm);

        return Metrics.builder()
                .netWpm(netWpm)
                .rawWpm(rawWpm)
                .accuracy(accuracy)
                .correctChars(correctChars)
                .incorrectChars(incorrectChars)
                .totalTypedChars(totalTypedChars)
                .elapsedSeconds(elapsedSeconds)
                .speedTier(speedTier)
                .build();
    }

    public String determineSpeedTier(int wpm) {
        if (wpm >= 100) return "⚡ Speed Demon";
        if (wpm >= 80) return "🔥 Pro Typer";
        if (wpm >= 60) return "🚀 Master Typer";
        if (wpm >= 40) return "💻 Intermediate";
        return "🌱 Novice Typer";
    }
}

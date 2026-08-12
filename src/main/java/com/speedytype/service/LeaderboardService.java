package com.speedytype.service;

import com.speedytype.model.TestResult;
import com.speedytype.repository.TestResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaderboardService {

    private final TestResultRepository repository;

    public LeaderboardService(TestResultRepository repository) {
        this.repository = repository;
    }

    public TestResult saveResult(TestResult result) {
        return repository.save(result);
    }

    public List<TestResult> getTopLeaderboard() {
        return repository.findTop10ByOrderByWpmDescAccuracyDesc();
    }

    public List<TestResult> getRecentResults() {
        return repository.findTop20ByOrderByTimestampDesc();
    }

    public double getAverageWpm() {
        Double avg = repository.getAverageWpm();
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public int getMaxWpm() {
        Integer max = repository.getMaxWpm();
        return max != null ? max : 0;
    }

    public double getAverageAccuracy() {
        Double avg = repository.getAverageAccuracy();
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public long getTotalTestsTaken() {
        return repository.count();
    }
}

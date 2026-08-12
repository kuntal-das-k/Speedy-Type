package com.speedytype.repository;

import com.speedytype.model.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    List<TestResult> findTop10ByOrderByWpmDescAccuracyDesc();

    List<TestResult> findTop10ByDurationSecondsOrderByWpmDescAccuracyDesc(int durationSeconds);

    List<TestResult> findTop20ByOrderByTimestampDesc();

    @Query("SELECT AVG(t.wpm) FROM TestResult t")
    Double getAverageWpm();

    @Query("SELECT MAX(t.wpm) FROM TestResult t")
    Integer getMaxWpm();

    @Query("SELECT AVG(t.accuracy) FROM TestResult t")
    Double getAverageAccuracy();
}

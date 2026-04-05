package com.codejudge.repository;

import com.codejudge.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT s.user.name, SUM(s.score) as totalScore " +
           "FROM Submission s " +
           "GROUP BY s.user.id " +
           "ORDER BY totalScore DESC")
    List<Object[]> getLeaderboard();
}

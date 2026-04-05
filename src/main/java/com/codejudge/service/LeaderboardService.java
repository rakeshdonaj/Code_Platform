package com.codejudge.service;

import com.codejudge.repository.SubmissionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LeaderboardService {

    private final SubmissionRepository submissionRepository;

    public LeaderboardService(SubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    public List<Map<String, Object>> getLeaderboard() {
        List<Object[]> results = submissionRepository.getLeaderboard();
        List<Map<String, Object>> leaderboard = new ArrayList<>();
        
        int rank = 1;
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("rank", rank++);
            map.put("name", row[0]);
            map.put("score", row[1]);
            leaderboard.add(map);
        }
        return leaderboard;
    }
}

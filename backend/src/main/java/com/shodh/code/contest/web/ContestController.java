package com.shodh.code.contest.web;

import com.shodh.code.contest.service.ContestService;
import com.shodh.code.contest.web.dto.ContestResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contests")
public class ContestController {

    private final ContestService contestService;

    public ContestController(ContestService contestService) {
        this.contestService = contestService;
    }

    @GetMapping("/{contestId}")
    public ResponseEntity<ContestResponse> getContest(@PathVariable String contestId) {
        return ResponseEntity.ok(contestService.getContest(contestId));
    }
}

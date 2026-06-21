package com.codereview.controller;

import com.codereview.model.ReviewRequest;
import com.codereview.model.ReviewTask;
import com.codereview.service.ReviewOrchestrator;
import com.codereview.store.ReviewStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin
public class ReviewController {

    private final ReviewOrchestrator orchestrator;
    private final ReviewStore store;

    public ReviewController(ReviewOrchestrator orchestrator, ReviewStore store) {
        this.orchestrator = orchestrator;
        this.store = store;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(@RequestBody ReviewRequest req) {
        if (req.getRepoUrl() == null || req.getRepoUrl().isBlank()
                || req.getBaseBranch() == null || req.getTargetBranch() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "repoUrl, baseBranch, targetBranch required"));
        }
        String reviewId = "rv_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        ReviewTask task = new ReviewTask(reviewId, req);
        store.put(task);
        orchestrator.run(task);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("reviewId", reviewId, "status", "queued"));
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<?> poll(@PathVariable String reviewId) {
        ReviewTask task = store.get(reviewId);
        if (task == null) return ResponseEntity.notFound().build();
        var m = new java.util.LinkedHashMap<String, Object>();
        m.put("reviewId",     task.getReviewId());
        m.put("status",       task.getStatus().name().toLowerCase());
        m.put("repoUrl",      task.getRepoUrl());
        m.put("baseBranch",   task.getBaseBranch());
        m.put("targetBranch", task.getTargetBranch());
        m.put("localPath",    task.getLocalPath());
        m.put("mergeBase",    task.getMergeBase());
        m.put("changedFiles", task.getChangedFiles());
        m.put("summary",      task.getSummary());
        m.put("findings",     task.getFindings());
        m.put("costUsd",      task.getCostUsd());
        m.put("durationMs",   task.getDurationMs());
        m.put("sessionId",    task.getSessionId());
        m.put("errorMessage", task.getErrorMessage());
        return ResponseEntity.ok(m);
    }
}

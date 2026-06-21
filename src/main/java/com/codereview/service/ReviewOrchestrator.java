package com.codereview.service;

import com.codereview.model.ChangedFile;
import com.codereview.model.ReviewTask;
import com.codereview.store.ReviewStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Async pipeline: QUEUED -> CLONING -> DIFFING -> REVIEWING -> DONE | FAILED
 */
@Service
public class ReviewOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(ReviewOrchestrator.class);

    @Value("${review.work-dir:/tmp/code-review}")
    private String workDirRoot;

    private final GitService git;
    private final ClaudeRunner claude;
    private final ResultParser parser;
    private final ReviewStore store;

    public ReviewOrchestrator(GitService git, ClaudeRunner claude, ResultParser parser, ReviewStore store) {
        this.git = git; this.claude = claude; this.parser = parser; this.store = store;
    }

    @Async
    public void run(ReviewTask task) {
        String workDir = workDirRoot + "/review-" + task.getReviewId() + "/work";
        try {
            task.setStatus(ReviewTask.Status.CLONING);
            task.setLocalPath(workDir);
            store.put(task);

            git.cloneRepo(task.getRepoUrl(), task.getTargetBranch(), workDir);
            git.fetchBase(workDir, task.getBaseBranch());
            task.setMergeBase(git.mergeBase(workDir, task.getBaseBranch(), task.getTargetBranch()));
            store.put(task);

            task.setStatus(ReviewTask.Status.DIFFING);
            store.put(task);
            List<ChangedFile> files = git.changedFiles(workDir, task.getBaseBranch(), task.getTargetBranch());
            task.setChangedFiles(files);
            store.put(task);

            task.setStatus(ReviewTask.Status.REVIEWING);
            store.put(task);
            String envelope = claude.run(workDir, task.getBaseBranch(), task.getTargetBranch(), task.getModel());
            ResultParser.ParsedResult result = parser.parse(envelope);

            task.setSummary(result.summary());
            task.setFindings(result.findings());
            task.setCostUsd(result.costUsd());
            task.setDurationMs(result.durationMs());
            task.setSessionId(result.sessionId());
            task.setStatus(ReviewTask.Status.DONE);
            store.put(task);

        } catch (Exception e) {
            log.error("Review {} failed: {}", task.getReviewId(), e.getMessage(), e);
            task.setErrorMessage(e.getMessage());
            task.setStatus(ReviewTask.Status.FAILED);
            store.put(task);
        } finally {
            deleteDir(Path.of(workDir).getParent().toFile());
        }
    }

    private void deleteDir(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            Files.walk(dir.toPath()).sorted(java.util.Comparator.reverseOrder())
                 .map(Path::toFile).forEach(File::delete);
        } catch (Exception e) {
            log.warn("Cleanup failed for {}: {}", dir, e.getMessage());
        }
    }
}

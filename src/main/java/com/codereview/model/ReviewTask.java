package com.codereview.model;

import java.util.List;

public class ReviewTask {

    public enum Status { QUEUED, CLONING, DIFFING, REVIEWING, DONE, FAILED }

    private String reviewId;
    private Status status = Status.QUEUED;
    private String repoUrl;
    private String baseBranch;
    private String targetBranch;
    private String scope;
    private String model;

    private String localPath;
    private String mergeBase;
    private List<ChangedFile> changedFiles;

    private String summary;
    private List<Finding> findings;
    private double costUsd;
    private long durationMs;
    private String sessionId;
    private String errorMessage;

    public ReviewTask(String reviewId, ReviewRequest req) {
        this.reviewId = reviewId;
        this.repoUrl = req.getRepoUrl();
        this.baseBranch = req.getBaseBranch();
        this.targetBranch = req.getTargetBranch();
        this.scope = req.getScope();
        this.model = req.getModel();
    }

    public String getReviewId() { return reviewId; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getRepoUrl() { return repoUrl; }
    public String getBaseBranch() { return baseBranch; }
    public String getTargetBranch() { return targetBranch; }
    public String getScope() { return scope; }
    public String getModel() { return model; }
    public String getLocalPath() { return localPath; }
    public void setLocalPath(String localPath) { this.localPath = localPath; }
    public String getMergeBase() { return mergeBase; }
    public void setMergeBase(String mergeBase) { this.mergeBase = mergeBase; }
    public List<ChangedFile> getChangedFiles() { return changedFiles; }
    public void setChangedFiles(List<ChangedFile> changedFiles) { this.changedFiles = changedFiles; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<Finding> getFindings() { return findings; }
    public void setFindings(List<Finding> findings) { this.findings = findings; }
    public double getCostUsd() { return costUsd; }
    public void setCostUsd(double costUsd) { this.costUsd = costUsd; }
    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}

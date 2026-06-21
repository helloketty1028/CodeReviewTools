package com.codereview.model;

public class ReviewRequest {
    private String repoUrl;
    private String baseBranch;
    private String targetBranch;
    private String scope = "diff";
    private String model;

    public String getRepoUrl() { return repoUrl; }
    public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }
    public String getBaseBranch() { return baseBranch; }
    public void setBaseBranch(String baseBranch) { this.baseBranch = baseBranch; }
    public String getTargetBranch() { return targetBranch; }
    public void setTargetBranch(String targetBranch) { this.targetBranch = targetBranch; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}

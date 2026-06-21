package com.codereview.model;

public class ChangedFile {
    private String status;
    private String name;
    private int additions;
    private int deletions;

    public ChangedFile() {}
    public ChangedFile(String status, String name, int additions, int deletions) {
        this.status = status;
        this.name = name;
        this.additions = additions;
        this.deletions = deletions;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAdditions() { return additions; }
    public void setAdditions(int additions) { this.additions = additions; }
    public int getDeletions() { return deletions; }
    public void setDeletions(int deletions) { this.deletions = deletions; }
}

package com.codereview.model;

public class Finding {
    private String file;
    private int line;
    private String severity;
    private String category;
    private String issue;
    private String suggestion;

    public String getFile() { return file; }
    public void setFile(String file) { this.file = file; }
    public int getLine() { return line; }
    public void setLine(int line) { this.line = line; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}

package com.codereview.service;

import com.codereview.model.ChangedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class GitService {

    private static final Logger log = LoggerFactory.getLogger(GitService.class);

    @Value("${review.github-token:}")
    private String githubToken;

    public String cloneRepo(String repoUrl, String targetBranch, String workDir) throws Exception {
        File dir = new File(workDir);
        dir.mkdirs();
        String cloneUrl = injectToken(repoUrl);
        run(null, "git", "clone", "--no-checkout", "--filter=blob:none",
            "--branch", targetBranch, cloneUrl, workDir);
        log.info("Cloned {} branch {} to {}", repoUrl, targetBranch, workDir);
        return workDir;
    }

    public void fetchBase(String workDir, String baseBranch) throws Exception {
        run(new File(workDir), "git", "fetch", "origin", baseBranch);
        run(new File(workDir), "git", "checkout", "HEAD");
    }

    public String mergeBase(String workDir, String baseBranch, String targetBranch) throws Exception {
        return run(new File(workDir),
            "git", "merge-base", "origin/" + baseBranch, targetBranch).trim();
    }

    public List<ChangedFile> changedFiles(String workDir, String baseBranch, String targetBranch) throws Exception {
        String nameStatus = run(new File(workDir),
            "git", "diff", "--name-status",
            "origin/" + baseBranch + "..." + targetBranch);
        String numStat = run(new File(workDir),
            "git", "diff", "--numstat",
            "origin/" + baseBranch + "..." + targetBranch);
        return mergeFileStats(nameStatus, numStat);
    }

    private String injectToken(String repoUrl) {
        if (githubToken == null || githubToken.isBlank()) return repoUrl;
        if (repoUrl.startsWith("https://github.com/")) {
            return repoUrl.replace("https://", "https://x-access-token:" + githubToken + "@");
        }
        return repoUrl;
    }

    private List<ChangedFile> mergeFileStats(String nameStatus, String numStat) {
        java.util.Map<String, int[]> stats = new java.util.LinkedHashMap<>();
        for (String line : numStat.split("\n")) {
            if (line.isBlank()) continue;
            String[] parts = line.split("\t");
            if (parts.length >= 3) {
                stats.put(parts[2].trim(), new int[]{parseNum(parts[0]), parseNum(parts[1])});
            }
        }
        List<ChangedFile> files = new ArrayList<>();
        for (String line : nameStatus.split("\n")) {
            if (line.isBlank()) continue;
            String[] parts = line.split("\t");
            if (parts.length < 2) continue;
            String name = parts[parts.length - 1].trim();
            int[] s = stats.getOrDefault(name, new int[]{0, 0});
            files.add(new ChangedFile(parts[0].trim(), name, s[0], s[1]));
        }
        return files;
    }

    private int parseNum(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }

    String run(File dir, String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        if (dir != null) pb.directory(dir);
        Process p = pb.start();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
        }
        int code = p.waitFor();
        if (code != 0) throw new RuntimeException("git failed (exit " + code + "): " + String.join(" ", cmd) + "\n" + sb);
        return sb.toString();
    }
}

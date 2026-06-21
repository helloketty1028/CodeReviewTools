package com.codereview.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

/**
 * Spawns headless Claude Code (claude -p) in the cloned working directory.
 * Returns raw stdout -- the outer JSON envelope from --output-format json.
 */
@Service
public class ClaudeRunner {

    private static final Logger log = LoggerFactory.getLogger(ClaudeRunner.class);

    @Value("${review.default-model:claude-sonnet-4-6}")
    private String defaultModel;

    private static final String REVIEW_PROMPT_TEMPLATE =
        "You are a senior engineer performing a structured code review.\n" +
        "The repository has already been cloned to your current working directory.\n\n" +
        "Steps:\n" +
        "1. Run: git diff origin/%s...%s  to see all changes introduced by the target branch.\n" +
        "2. For each changed file, read surrounding context as needed.\n" +
        "3. Review across four dimensions: security, performance, correctness, maintainability.\n\n" +
        "Output ONLY strict JSON -- no surrounding text, no markdown fences:\n" +
        "{\"summary\":\"one-sentence verdict\",\"findings\":[\n" +
        "  {\"file\":\"repo-relative path\",\"line\":0,\n" +
        "   \"severity\":\"critical|high|medium|low\",\n" +
        "   \"category\":\"security|performance|correctness|maintainability\",\n" +
        "   \"issue\":\"description of the problem\",\n" +
        "   \"suggestion\":\"how to fix it\"}\n" +
        "]}";

    public String run(String workDir, String baseBranch, String targetBranch, String model) throws Exception {
        String prompt = String.format(REVIEW_PROMPT_TEMPLATE, baseBranch, targetBranch);
        String resolvedModel = (model != null && !model.isBlank()) ? model : defaultModel;

        ProcessBuilder pb = new ProcessBuilder(
            "claude", "-p", prompt,
            "--output-format", "json",
            "--allowedTools", "Read,Grep,Glob,Bash",
            "--model", resolvedModel,
            "--bare"
        );
        pb.directory(new File(workDir));
        pb.redirectErrorStream(false);

        log.info("Spawning claude in {} with model {}", workDir, resolvedModel);
        Process process = pb.start();

        String stdout;
        String stderr;
        try (BufferedReader out = new BufferedReader(new InputStreamReader(process.getInputStream()));
             BufferedReader err = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
            stdout = out.lines().collect(Collectors.joining("\n"));
            stderr = err.lines().collect(Collectors.joining("\n"));
        }

        int exitCode = process.waitFor();
        if (!stderr.isBlank()) log.warn("claude stderr: {}", stderr);
        if (exitCode != 0) throw new RuntimeException("claude exited with code " + exitCode + ": " + stderr);
        log.info("claude finished, output length={}", stdout.length());
        return stdout;
    }
}

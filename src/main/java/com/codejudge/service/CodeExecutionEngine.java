package com.codejudge.service;

import com.codejudge.controller.dto.SubmitRequest;
import com.codejudge.model.Problem;
import com.codejudge.model.Submission;
import com.codejudge.model.TestCase;
import com.codejudge.model.User;
import com.codejudge.repository.SubmissionRepository;
import com.codejudge.repository.TestCaseRepository;
import com.codejudge.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutionEngine {

    private final TestCaseRepository testCaseRepository;
    private final SubmissionRepository submissionRepository;
    private final ProblemService problemService;
    private final UserRepository userRepository;

    public CodeExecutionEngine(TestCaseRepository testCaseRepository, SubmissionRepository submissionRepository,
                               ProblemService problemService, UserRepository userRepository) {
        this.testCaseRepository = testCaseRepository;
        this.submissionRepository = submissionRepository;
        this.problemService = problemService;
        this.userRepository = userRepository;
    }

    public Submission submitCode(String userEmail, SubmitRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        Problem problem = problemService.getProblemById(request.getProblemId());
        
        Submission submission = new Submission();
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setCode(request.getCode());
        submission.setLanguage(request.getLanguage());
        submission.setScore(0);
        
        if (!"java".equalsIgnoreCase(request.getLanguage())) {
            submission.setStatus("Error");
            submission.setFeedback("Only Java is supported at this time.");
            return submissionRepository.save(submission);
        }

        try {
            executeJavaCode(submission);
        } catch (Exception e) {
            submission.setStatus("System Error");
            submission.setFeedback("Internal execution engine error: " + e.getMessage());
        }

        return submissionRepository.save(submission);
    }

    private void executeJavaCode(Submission submission) throws IOException, InterruptedException {
        // Create temp directory
        Path tempDir = Files.createTempDirectory("codejudge-" + UUID.randomUUID().toString());
        File sourceFile = new File(tempDir.toFile(), "Main.java");
        Files.writeString(sourceFile.toPath(), submission.getCode());

        // Compile Code
        Process compileProcess = new ProcessBuilder("javac", "Main.java")
                .directory(tempDir.toFile())
                .redirectErrorStream(true)
                .start();

        if (!compileProcess.waitFor(10, TimeUnit.SECONDS)) {
            compileProcess.destroy();
            submission.setStatus("Compilation Error");
            submission.setFeedback("Compilation took too long.");
            return;
        }

        if (compileProcess.exitValue() != 0) {
            String errors = new String(compileProcess.getInputStream().readAllBytes());
            submission.setStatus("Compilation Error");
            submission.setOutput(errors);
            submission.setFeedback(analyzeCompilationError(errors));
            return;
        }

        List<TestCase> testCases = testCaseRepository.findByProblemId(submission.getProblem().getId());
        if (testCases.isEmpty()) {
            submission.setStatus("Passed");
            submission.setScore(100);
            submission.setFeedback("No test cases found. Assuming correct.");
            return;
        }

        int passedCount = 0;
        StringBuilder finalOutput = new StringBuilder();

        for (int i = 0; i < testCases.size(); i++) {
            TestCase tc = testCases.get(i);
            Process runProcess = new ProcessBuilder("java", "Main")
                    .directory(tempDir.toFile())
                    .start();

            // Feed input
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(runProcess.getOutputStream()))) {
                writer.write(tc.getInput());
                writer.flush();
            }

            boolean finished = runProcess.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                runProcess.destroy();
                submission.setStatus("Time Limit Exceeded");
                submission.setFeedback("Your code took too long to execute. Suggestion: optimize your algorithm.");
                return;
            }

            String output = new String(runProcess.getInputStream().readAllBytes()).trim();
            String errorOutput = new String(runProcess.getErrorStream().readAllBytes()).trim();

            if (!errorOutput.isEmpty()) {
                submission.setStatus("Runtime Error");
                submission.setOutput(errorOutput);
                submission.setFeedback(analyzeRuntimeError(errorOutput));
                return;
            }

            if (output.equals(tc.getExpectedOutput().trim())) {
                passedCount++;
                finalOutput.append("Test Case ").append(i + 1).append(" Passed.\n");
            } else {
                finalOutput.append("Test Case ").append(i + 1).append(" Failed.\n");
                finalOutput.append("Expected: ").append(tc.getExpectedOutput()).append("\nGot: ").append(output).append("\n");
            }
        }

        int score = (passedCount * 100) / testCases.size();
        submission.setScore(score);
        submission.setOutput(finalOutput.toString());

        if (score == 100) {
            submission.setStatus("Accepted");
            submission.setFeedback("Excellent! All test cases passed.");
        } else {
            submission.setStatus("Wrong Answer");
            submission.setFeedback("Output mismatch. Suggestion: please check your logic and handle edge cases carefully.");
        }
    }

    private String analyzeCompilationError(String error) {
        if (error.contains("expected")) {
            return "Syntax error: Check for missing semicolons (;) or brackets.";
        } else if (error.contains("cannot find symbol")) {
            return "Syntax error: You are using an undefined variable or method. Check spelling and imports.";
        }
        return "Compilation error occurred. Please review your syntax.";
    }

    private String analyzeRuntimeError(String error) {
        if (error.contains("NullPointerException")) {
            return "Runtime error: NullPointerException. Suggestion: check for null objects before accessing their methods or fields.";
        } else if (error.contains("ArrayIndexOutOfBoundsException")) {
            return "Runtime error: Array Bounds. Suggestion: check your loop conditions and array size.";
        } else if (error.contains("ArithmeticException")) {
            return "Runtime error: Suggestion: check if you are dividing by zero.";
        }
        return "Runtime error occurred during execution.";
    }
}

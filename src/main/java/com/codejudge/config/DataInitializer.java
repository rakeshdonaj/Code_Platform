package com.codejudge.config;

import com.codejudge.model.Problem;
import com.codejudge.model.TestCase;
import com.codejudge.repository.ProblemRepository;
import com.codejudge.repository.TestCaseRepository;
import com.codejudge.repository.SubmissionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final SubmissionRepository submissionRepository;

    public DataInitializer(ProblemRepository problemRepository, TestCaseRepository testCaseRepository, SubmissionRepository submissionRepository) {
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
        this.submissionRepository = submissionRepository;
    }

    @Override
    public void run(String... args) {
        if (problemRepository.count() < 100) {
            submissionRepository.deleteAll();
            testCaseRepository.deleteAll();
            problemRepository.deleteAll();
            
            generateCategoryProblems("Numbers", 20, "Add two numbers: %d and %d", "A single line with the sum of two integers.", "%d %d", "%d");
            generateCategoryProblems("Strings", 20, "Reverse the given string: %s", "A single string word.", "%s", "%s");
            generateCategoryProblems("Arrays", 20, "Find the maximum number in an array: %s", "A space-separated list of numbers.", "%s", "%d");
            generateCategoryProblems("Stacks", 20, "Determine if the parenthesis sequence %s is valid. Output 'true' or 'false'.", "A string of parentheses.", "%s", "%s");
            generateCategoryProblems("Sorting", 20, "Sort the numbers in ascending order: %s", "A space-separated list of numbers.", "%s", "%s");
        }
    }

    private void generateCategoryProblems(String category, int count, String descTemplate, String formatRule, String inTemplate, String outTemplate) {
        for (int i = 1; i <= count; i++) {
            Problem p = new Problem();
            p.setTitle(category + " Challenge #" + i);
            p.setCategory(category);
            p.setInputFormat(formatRule);

            String in1 = "", out1 = "", in2 = "", out2 = "";

            if (category.equals("Numbers")) {
                p.setDescription(String.format(descTemplate, i * 5, i * 10));
                p.setOutputFormat("The numerical sum.");
                p.setSampleInput((i*5) + " " + (i*10));
                p.setSampleOutput(String.valueOf((i*5) + (i*10)));
                in1 = (i*2) + " " + (i*3); out1 = String.valueOf((i*2) + (i*3));
                in2 = (i*7) + " -10"; out2 = String.valueOf((i*7) - 10);
            } else if (category.equals("Strings")) {
                String word = "hello" + i;
                p.setDescription(String.format(descTemplate, word));
                p.setOutputFormat("The reversed string.");
                p.setSampleInput(word);
                p.setSampleOutput(new StringBuilder(word).reverse().toString());
                
                in1 = "test" + i; out1 = new StringBuilder(in1).reverse().toString();
                in2 = "algo" + i; out2 = new StringBuilder(in2).reverse().toString();
            } else if (category.equals("Arrays")) {
                String arr = i + " " + (i+5) + " " + (i+2);
                p.setDescription(String.format(descTemplate, arr));
                p.setOutputFormat("The maximum value.");
                p.setSampleInput(arr);
                p.setSampleOutput(String.valueOf(i+5));

                in1 = "-5 0 " + i; out1 = String.valueOf(Math.max(0, i));
                in2 = i + " " + (i*2) + " " + (i-1); out2 = String.valueOf(i*2);
            } else if (category.equals("Stacks")) {
                String seq = (i % 2 == 0) ? "()()" : "()(";
                String res = (i % 2 == 0) ? "true" : "false";
                p.setDescription(String.format(descTemplate, seq));
                p.setOutputFormat("'true' or 'false'.");
                p.setSampleInput(seq);
                p.setSampleOutput(res);

                in1 = "(())()"; out1 = "true";
                in2 = "((())"; out2 = "false";
            } else if (category.equals("Sorting")) {
                String arr = (i+5) + " " + i + " " + (i+2);
                String sorted = i + " " + (i+2) + " " + (i+5);
                p.setDescription(String.format(descTemplate, arr));
                p.setOutputFormat("Sorted numbers separated by a space.");
                p.setSampleInput(arr);
                p.setSampleOutput(sorted);

                in1 = "10 5 8"; out1 = "5 8 10";
                in2 = "100 1 50"; out2 = "1 50 100";
            }

            problemRepository.save(p);

            TestCase t1 = new TestCase();
            t1.setProblem(p);
            t1.setInput(p.getSampleInput());
            t1.setExpectedOutput(p.getSampleOutput());
            testCaseRepository.save(t1);

            TestCase t2 = new TestCase();
            t2.setProblem(p);
            t2.setInput(in1);
            t2.setExpectedOutput(out1);
            testCaseRepository.save(t2);

            TestCase t3 = new TestCase();
            t3.setProblem(p);
            t3.setInput(in2);
            t3.setExpectedOutput(out2);
            testCaseRepository.save(t3);
        }
    }
}

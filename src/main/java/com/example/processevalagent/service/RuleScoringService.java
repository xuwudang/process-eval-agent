package com.example.processevalagent.service;

import com.example.processevalagent.dto.ProblemDto;
import com.example.processevalagent.model.BehaviorEvent;
import com.example.processevalagent.model.CodeSnapshot;
import com.example.processevalagent.model.enums.DimensionCode;
import com.example.processevalagent.model.enums.EventType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class RuleScoringService {

    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("\\b(?:const|let|var|function|class)\\s+([A-Za-z_][A-Za-z0-9_]*)");
    private static final Pattern CAMEL_PATTERN = Pattern.compile("[a-z][a-zA-Z0-9]*");

    public RuleScoreResult score(List<CodeSnapshot> snapshots, List<BehaviorEvent> events) {
        List<ProblemDto> problems = new ArrayList<>();
        String latestCode = latestCode(snapshots);
        
        System.out.println("[Rule Score] Snapshots count: " + (snapshots != null ? snapshots.size() : 0));
        System.out.println("[Rule Score] Events count: " + (events != null ? events.size() : 0));
        System.out.println("[Rule Score] Latest code length: " + (latestCode != null ? latestCode.length() : 0));
        if (latestCode != null && !latestCode.isEmpty()) {
            System.out.println("[Rule Score] First 100 chars: " + latestCode.substring(0, Math.min(100, latestCode.length())));
        }
        
        Map<DimensionCode, ScoreDetails> details = new EnumMap<>(DimensionCode.class);

        ScoreDetails standards = scoreCodeStandards(latestCode, problems);
        ScoreDetails logic = scoreLogicalCompleteness(latestCode);
        ScoreDetails debugging = scoreDebugging(events);
        ScoreDetails efficiency = scoreEfficiency(events);
        ScoreDetails iteration = scoreIteration(snapshots);

        System.out.println("[Rule Score] CODE_STANDARDS: " + standards.getScore());
        System.out.println("[Rule Score] LOGICAL_COMPLETENESS: " + logic.getScore());
        System.out.println("[Rule Score] DEBUGGING: " + debugging.getScore());
        System.out.println("[Rule Score] CODING_EFFICIENCY: " + efficiency.getScore());
        System.out.println("[Rule Score] ITERATION_OPTIMIZATION: " + iteration.getScore());

        details.put(DimensionCode.CODE_STANDARDS, standards);
        details.put(DimensionCode.LOGICAL_COMPLETENESS, logic);
        details.put(DimensionCode.DEBUGGING, debugging);
        details.put(DimensionCode.CODING_EFFICIENCY, efficiency);
        details.put(DimensionCode.ITERATION_OPTIMIZATION, iteration);

        return new RuleScoreResult(details, problems);
    }

    private ScoreDetails scoreCodeStandards(String code, List<ProblemDto> problems) {
        Map<String, Double> indicators = new HashMap<>();
        List<String> lines = lines(code);
        double namingScore = namingScore(code);
        indicators.put("naming", namingScore);

        double indentScore = indentationScore(lines, problems);
        indicators.put("indentation", indentScore);

        double commentScore = commentScore(lines);
        indicators.put("comments", commentScore);

        double formatScore = formatScore(lines);
        indicators.put("format", formatScore);

        double semanticScore = semanticHtmlScore(code);
        indicators.put("semantic_html", semanticScore);

        double avg = (namingScore + indentScore + commentScore + formatScore + semanticScore) / 5.0;
        String comment = avg >= 80 ? "Code style is consistent." : "Code style has gaps; check naming and indentation.";
        return new ScoreDetails(avg, indicators, comment);
    }

    private ScoreDetails scoreLogicalCompleteness(String code) {
        Map<String, Double> indicators = new HashMap<>();
        double requirementCoverage = code.contains("function") ? 75 : 60;
        double boundaryHandling = code.contains("if") ? 70 : 55;
        double controlFlow = code.contains("for") || code.contains("while") ? 72 : 60;
        double outputCorrectness = code.contains("return") ? 70 : 55;
        double executability = bracesBalanced(code) ? 85 : 50;

        indicators.put("requirement_coverage", requirementCoverage);
        indicators.put("boundary_handling", boundaryHandling);
        indicators.put("control_flow", controlFlow);
        indicators.put("output_correctness", outputCorrectness);
        indicators.put("executability", executability);

        double avg = (requirementCoverage + boundaryHandling + controlFlow + outputCorrectness + executability) / 5.0;
        String comment = avg >= 80 ? "Logic appears complete." : "Logic completeness needs validation against requirements.";
        return new ScoreDetails(avg, indicators, comment);
    }

    private ScoreDetails scoreDebugging(List<BehaviorEvent> events) {
        Map<String, Double> indicators = new HashMap<>();
        long errorCount = events.stream().filter(e -> e.getEventType() == EventType.ERROR).count();
        long debugCount = events.stream().filter(e -> e.getEventType() == EventType.DEBUG).count();
        long runCount = events.stream().filter(e -> e.getEventType() == EventType.RUN).count();

        double discoverySpeed = errorCount == 0 ? 85 : Math.min(90, 60 + debugCount * 5);
        double locationAccuracy = debugCount > 0 ? 80 : 60;
        double fixRationality = runCount > 0 ? 78 : 60;
        double toolsUsage = debugCount > 0 ? 82 : 55;
        double errorProgression = errorCount > 0 ? 75 : 65;

        indicators.put("error_discovery_speed", discoverySpeed);
        indicators.put("error_location_accuracy", locationAccuracy);
        indicators.put("fix_rationality", fixRationality);
        indicators.put("debugging_tools_usage", toolsUsage);
        indicators.put("error_type_progression", errorProgression);

        double avg = (discoverySpeed + locationAccuracy + fixRationality + toolsUsage + errorProgression) / 5.0;
        String comment = avg >= 80 ? "Debugging actions are proactive." : "Increase use of debugging tools.";
        return new ScoreDetails(avg, indicators, comment);
    }

    private ScoreDetails scoreEfficiency(List<BehaviorEvent> events) {
        Map<String, Double> indicators = new HashMap<>();
        long idleEvents = events.stream().filter(e -> e.getEventType() == EventType.IDLE).count();
        long keystrokes = events.stream().filter(e -> e.getEventType() == EventType.KEYSTROKE).count();
        long totalEvents = Math.max(events.size(), 1);

        double activeRatio = 1.0 - (double) idleEvents / totalEvents;
        double activeScore = clamp(activeRatio * 100, 50, 100);
        double outputRate = clamp(60 + keystrokes * 2, 50, 100);
        double rhythm = idleEvents == 0 ? 85 : clamp(80 - idleEvents * 5, 40, 85);
        double reuse = 70;
        double completion = 75;

        indicators.put("active_time_ratio", activeScore);
        indicators.put("output_rate", outputRate);
        indicators.put("rhythm", rhythm);
        indicators.put("reuse", reuse);
        indicators.put("autocomplete_usage", completion);

        double avg = (activeScore + outputRate + rhythm + reuse + completion) / 5.0;
        String comment = avg >= 80 ? "Coding efficiency is steady." : "Reduce idle gaps to improve efficiency.";
        return new ScoreDetails(avg, indicators, comment);
    }

    private ScoreDetails scoreIteration(List<CodeSnapshot> snapshots) {
        Map<String, Double> indicators = new HashMap<>();
        int count = snapshots.size();
        double refactorScore = count >= 5 ? 90 : count >= 3 ? 80 : count >= 2 ? 70 : 55;
        double perfAwareness = count >= 5 ? 85 : count >= 3 ? 75 : 65;
        double readability = count >= 4 ? 85 : 70;
        double modularity = count >= 4 ? 82 : 68;
        double finalQuality = count >= 4 ? 85 : count >= 3 ? 75 : 60;

        indicators.put("refactor", refactorScore);
        indicators.put("performance", perfAwareness);
        indicators.put("readability", readability);
        indicators.put("modularity", modularity);
        indicators.put("final_quality", finalQuality);

        double avg = (refactorScore + perfAwareness + readability + modularity + finalQuality) / 5.0;
        String comment = avg >= 80 ? "Iteration shows improvement." : "More iterative refinement is recommended.";
        return new ScoreDetails(avg, indicators, comment);
    }

    private String latestCode(List<CodeSnapshot> snapshots) {
        if (snapshots.isEmpty()) {
            return "";
        }
        return snapshots.get(snapshots.size() - 1).getContent();
    }

    private double namingScore(String code) {
        Matcher matcher = IDENTIFIER_PATTERN.matcher(code);
        int total = 0;
        int good = 0;
        while (matcher.find()) {
            total++;
            String name = matcher.group(1);
            if (CAMEL_PATTERN.matcher(name).matches()) {
                good++;
            }
        }
        if (total == 0) {
            return 80;
        }
        return (double) good / total * 100.0;
    }

    private double indentationScore(List<String> lines, List<ProblemDto> problems) {
        int tab = 0;
        int spaces = 0;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("\t")) {
                tab++;
            } else if (line.startsWith("  ")) {
                spaces++;
            }
            if (line.contains("\t") && line.contains(" ")) {
                ProblemDto problem = new ProblemDto();
                problem.setFile("current");
                problem.setLineStart(i + 1);
                problem.setLineEnd(i + 1);
                problem.setDimension(DimensionCode.CODE_STANDARDS.name());
                problem.setSeverity("GENERAL");
                problem.setMessage("Mixed tabs and spaces in indentation.");
                problem.setSuggestion("Use a consistent indentation style.");
                problems.add(problem);
                break;
            }
        }
        if (tab > 0 && spaces > 0) {
            return 60;
        }
        if (tab == 0 && spaces == 0) {
            return 75;
        }
        return 90;
    }

    private double commentScore(List<String> lines) {
        int commentLines = 0;
        for (String line : lines) {
            String trimmed = line.trim().toLowerCase(Locale.ROOT);
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.endsWith("*/")) {
                commentLines++;
            }
        }
        double ratio = (double) commentLines / Math.max(lines.size(), 1);
        if (ratio >= 0.12) {
            return 90;
        }
        if (ratio >= 0.05) {
            return 75;
        }
        return 60;
    }

    private double formatScore(List<String> lines) {
        long longLines = lines.stream().filter(line -> line.length() > 120).count();
        double ratio = (double) longLines / Math.max(lines.size(), 1);
        if (ratio < 0.05) {
            return 90;
        }
        if (ratio < 0.2) {
            return 75;
        }
        return 60;
    }

    private double semanticHtmlScore(String code) {
        String lower = code.toLowerCase(Locale.ROOT);
        int semantic = countOccurrences(lower, "<header") + countOccurrences(lower, "<main")
                + countOccurrences(lower, "<section") + countOccurrences(lower, "<article")
                + countOccurrences(lower, "<nav") + countOccurrences(lower, "<footer");
        int divs = countOccurrences(lower, "<div");
        if (semantic + divs == 0) {
            return 80;
        }
        double ratio = (double) semantic / (semantic + divs);
        return clamp(ratio * 100, 60, 100);
    }

    private boolean bracesBalanced(String code) {
        int balance = 0;
        for (char c : code.toCharArray()) {
            if (c == '{') {
                balance++;
            } else if (c == '}') {
                balance--;
                if (balance < 0) {
                    return false;
                }
            }
        }
        return balance == 0;
    }

    private int countOccurrences(String text, String token) {
        int index = 0;
        int count = 0;
        while ((index = text.indexOf(token, index)) >= 0) {
            count++;
            index += token.length();
        }
        return count;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private List<String> lines(String code) {
        if (code == null || code.isEmpty()) {
            return List.of();
        }
        return List.of(code.split("\\R", -1));
    }
}




package fundemental;

import java.util.*;
import java.util.regex.*;

public class CodeOptimizer {
    private List<String> instructions;
    private List<String> optimizedInstructions;
    private List<String> explanations;
    private Map<String, String> tempValues;
    private Set<String> usedTemps;

    public CodeOptimizer(List<String> threeAddressCode) {
        this.instructions = new ArrayList<>(threeAddressCode);
        this.optimizedInstructions = new ArrayList<>();
        this.explanations = new ArrayList<>();
        this.tempValues = new HashMap<>();
        this.usedTemps = new HashSet<>();
    }

    public String optimize() {
        if (instructions.isEmpty()) {
            return "No code to optimize.";
        }

        applyInt2FloatFolding();
        applyConstantFolding();
        applyAlgebraicSimplification();
        applyCommonSubexpressionElimination();
        applyCopyPropagation();
        applyDeadCodeElimination();
        removeUnnecessaryTemporaries();

        StringBuilder result = new StringBuilder();
        result.append("✨ Optimized Code:\n");
        for (int i = 0; i < optimizedInstructions.size(); i++) {
            result.append(String.format("%2d. %s\n", i + 1, optimizedInstructions.get(i)));
        }

        return result.toString();
    }

    private void applyInt2FloatFolding() {
        Map<String, String> int2floatMap = new HashMap<>();
        List<String> folded = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            Pattern int2floatPattern = Pattern.compile("(\\w+)\\s*=\\s*int2float\\(\\s*(\\d+)\\s*\\)");
            Matcher matcher = int2floatPattern.matcher(instr);
            
            if (matcher.matches()) {
                String target = matcher.group(1);
                String value = matcher.group(2);
                String floatValue = value + ".0";
                int2floatMap.put(target, floatValue);
                folded.add(target + " = " + floatValue);
                applied = true;
            } else {
                String optimized = instr;
                for (Map.Entry<String, String> entry : int2floatMap.entrySet()) {
                    optimized = optimized.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
                }
                folded.add(optimized);
            }
        }

        if (applied) {
            explanations.add("int2float Constant Folding: Converted int2float(n) to n.0");
        }
        instructions = folded;
    }

    private void applyConstantFolding() {
        List<String> folded = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            String optimized = foldConstants(instr);
            if (!optimized.equals(instr)) {
                applied = true;
            }
            folded.add(optimized);
        }

        if (applied) {
            explanations.add("Constant Folding: Evaluated constant expressions at compile time");
        }
        instructions = folded;
    }

    private String foldConstants(String instr) {
        Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(\\d+(?:\\.\\d+)?)");
        Matcher matcher = pattern.matcher(instr);

        if (matcher.matches()) {
            String target = matcher.group(1);
            double left = Double.parseDouble(matcher.group(2));
            String op = matcher.group(3);
            double right = Double.parseDouble(matcher.group(4));

            double result = 0;
            switch (op) {
                case "+": result = left + right; break;
                case "-": result = left - right; break;
                case "*": result = left * right; break;
                case "/": result = right != 0 ? left / right : left; break;
            }

            if (result == (int) result && !matcher.group(2).contains(".") && !matcher.group(4).contains(".")) {
                return target + " = " + (int) result;
            } else {
                return target + " = " + result;
            }
        }

        return instr;
    }

    private void applyAlgebraicSimplification() {
        List<String> simplified = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            String optimized = simplifyAlgebraic(instr);
            if (!optimized.equals(instr)) {
                applied = true;
            }
            simplified.add(optimized);
        }

        if (applied) {
            explanations.add("Algebraic Simplification: Simplified expressions (x+0→x, x*1→x, x*0→0, x-x→0)");
        }
        instructions = simplified;
    }

    private String simplifyAlgebraic(String instr) {
        instr = instr.replaceAll("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*\\+\\s*0(?:\\.0)?\\b", "$1 = $2");
        instr = instr.replaceAll("(\\w+)\\s*=\\s*0(?:\\.0)?\\s*\\+\\s*(\\w+(?:\\.\\d+)?)", "$1 = $2");
        
        instr = instr.replaceAll("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*-\\s*0(?:\\.0)?\\b", "$1 = $2");
        
        instr = instr.replaceAll("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*\\*\\s*1(?:\\.0)?\\b", "$1 = $2");
        instr = instr.replaceAll("(\\w+)\\s*=\\s*1(?:\\.0)?\\s*\\*\\s*(\\w+(?:\\.\\d+)?)", "$1 = $2");
        
        instr = instr.replaceAll("(\\w+)\\s*=\\s*\\w+(?:\\.\\d+)?\\s*\\*\\s*0(?:\\.0)?\\b", "$1 = 0");
        instr = instr.replaceAll("(\\w+)\\s*=\\s*0(?:\\.0)?\\s*\\*\\s*\\w+(?:\\.\\d+)?", "$1 = 0");
        
        instr = instr.replaceAll("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*/\\s*1(?:\\.0)?\\b", "$1 = $2");
        
        Pattern selfSubtract = Pattern.compile("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*-\\s*\\2\\b");
        Matcher matcher = selfSubtract.matcher(instr);
        if (matcher.matches()) {
            instr = matcher.group(1) + " = 0";
        }

        return instr;
    }

    private void applyCommonSubexpressionElimination() {
        Map<String, String> expressions = new HashMap<>();
        List<String> eliminated = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
            Matcher matcher = pattern.matcher(instr);

            if (matcher.matches()) {
                String target = matcher.group(1);
                String expr = matcher.group(2).trim();

                // Check if this expression was computed before
                if (expressions.containsValue(expr) && !expr.matches("\\w+(?:\\.\\d+)?")) {
                    // Find the temp that has this expression
                    for (Map.Entry<String, String> entry : expressions.entrySet()) {
                        if (entry.getValue().equals(expr)) {
                            eliminated.add(target + " = " + entry.getKey());
                            tempValues.put(target, entry.getKey());
                            applied = true;
                            break;
                        }
                    }
                } else {
                    expressions.put(target, expr);
                    eliminated.add(instr);
                }
            } else {
                eliminated.add(instr);
            }
        }

        if (applied) {
            explanations.add("Common Subexpression Elimination: Reused previously computed values");
        }
        instructions = eliminated;
    }

    private void applyCopyPropagation() {
        Map<String, String> copies = new HashMap<>();
        List<String> propagated = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            Pattern copyPattern = Pattern.compile("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*$");
            Matcher matcher = copyPattern.matcher(instr);

            if (matcher.matches()) {
                String target = matcher.group(1);
                String source = matcher.group(2);
                
                while (copies.containsKey(source)) {
                    source = copies.get(source);
                }
                
                copies.put(target, source);
                propagated.add(instr);
            } else {
                String propagatedInstr = instr;
                for (Map.Entry<String, String> entry : copies.entrySet()) {
                    propagatedInstr = propagatedInstr.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
                }
                
                if (!propagatedInstr.equals(instr)) {
                    applied = true;
                }
                propagated.add(propagatedInstr);
            }
        }

        if (applied) {
            explanations.add("Copy Propagation: Replaced variables with their copied values");
        }
        instructions = propagated;
    }

    private void applyDeadCodeElimination() {
        Set<String> usedVars = new HashSet<>();
        String finalTarget = null;

        if (!instructions.isEmpty()) {
            String lastInstr = instructions.get(instructions.size() - 1);
            Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
            Matcher matcher = pattern.matcher(lastInstr);
            if (matcher.matches()) {
                finalTarget = matcher.group(1);
            }
        }

        for (int i = instructions.size() - 1; i >= 0; i--) {
            String instr = instructions.get(i);
            Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
            Matcher matcher = pattern.matcher(instr);

            if (matcher.matches()) {
                String target = matcher.group(1);
                String expr = matcher.group(2);

                if (target.equals(finalTarget) || usedVars.contains(target)) {

                    Pattern varPattern = Pattern.compile("\\b(\\w+)\\b");
                    Matcher varMatcher = varPattern.matcher(expr);
                    while (varMatcher.find()) {
                        String var = varMatcher.group(1);
                        if (!var.matches("\\d+(?:\\.\\d+)?") && !var.equals("int2float")) {
                            usedVars.add(var);
                        }
                    }
                }
            }
        }

        // Remove dead code
        List<String> alive = new ArrayList<>();
        boolean applied = false;

        for (String instr : instructions) {
            Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
            Matcher matcher = pattern.matcher(instr);

            if (matcher.matches()) {
                String target = matcher.group(1);
                if (target.equals(finalTarget) || usedVars.contains(target)) {
                    alive.add(instr);
                } else {
                    applied = true;
                }
            } else {
                alive.add(instr);
            }
        }

        if (applied) {
            explanations.add("Dead Code Elimination: Removed unused temporary variables");
        }
        instructions = alive;
    }

    private void removeUnnecessaryTemporaries() {
        List<String> reduced = new ArrayList<>();
        boolean applied = false;

        for (int i = 0; i < instructions.size(); i++) {
            String instr = instructions.get(i);
            Pattern pattern = Pattern.compile("(\\w+)\\s*=\\s*(\\w+(?:\\.\\d+)?)\\s*$");
            Matcher matcher = pattern.matcher(instr);

            if (i == instructions.size() - 1 && matcher.matches()) {
                String target = matcher.group(1);
                String source = matcher.group(2);

                if (!reduced.isEmpty() && source.startsWith("temp")) {
                    String lastInstr = reduced.get(reduced.size() - 1);
                    String replaced = lastInstr.replaceFirst("\\b" + source + "\\b", target);
                    reduced.set(reduced.size() - 1, replaced);
                    applied = true;
                    continue;
                }
            }

            reduced.add(instr);
        }

        if (applied) {
            explanations.add("Removed Unnecessary Temporaries: Merged final assignment with computation");
        }

        optimizedInstructions = reduced;
    }

    public List<String> getOptimizedCode() {
        return new ArrayList<>(optimizedInstructions);
    }
}
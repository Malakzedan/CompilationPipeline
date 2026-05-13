package fundemental;

import java.util.*;
import java.util.regex.*;

public class CodeGenerator {
    private final List<String> optimizedCode;
    private final List<String> assemblyInstructions;
    private final Map<String, String> typeMap;
    private final Map<String, String> idToNameMap;
    private final Map<String, String> tempRegisterMap;

    public CodeGenerator(List<String> optimizedCode, Map<String, String> typeMap, Map<String, String> idToNameMap) {
        this.optimizedCode = new ArrayList<>(optimizedCode);
        this.assemblyInstructions = new ArrayList<>();
        this.typeMap = typeMap != null ? typeMap : new HashMap<>();
        this.idToNameMap = idToNameMap != null ? idToNameMap : new HashMap<>();
        this.tempRegisterMap = new HashMap<>();
    }

    public String generate() {
        if (optimizedCode == null || optimizedCode.isEmpty()) {
            return "No optimized code available for code generation.";
        }

        generateAssemblyCode();

        StringBuilder result = new StringBuilder();
        result.append("🔧 Assembly Code Generation\n");
        result.append("=".repeat(60)).append("\n\n");

        result.append("⚙ Generated Assembly Code:\n");
        for (int i = 0; i < assemblyInstructions.size(); i++) {
            result.append(String.format("%2d. %s\n", i + 1, assemblyInstructions.get(i)));
        }

        result.append("\n").append("=".repeat(60)).append("\n");
        result.append("✅ Code generation completed!\n");
        result.append(String.format("📊 Total Instructions: %d\n", assemblyInstructions.size()));

        return result.toString();
    }

    private void generateAssemblyCode() {
        for (String instruction : optimizedCode) {
            processInstruction(instruction.trim());
        }
    }

    private void processInstruction(String instr) {
        if (instr.isEmpty()) return;

        Pattern assignPattern = Pattern.compile("(\\w+)\\s*=\\s*(.+)");
        Matcher matcher = assignPattern.matcher(instr);

        if (!matcher.matches()) return;

        String target = matcher.group(1);
        String expression = matcher.group(2).trim();

        boolean isFinalDestination = target.startsWith("id");

        // Handle int2float - just store the expression for later use
        if (expression.startsWith("int2float")) {
            if (!isFinalDestination) {
                tempRegisterMap.put(target, expression);
            }
            return;
        }

        // Check for binary operation
        Pattern binaryOpPattern = Pattern.compile("(.+?)\\s*([+\\-/])\\s(.+)");
        Matcher opMatcher = binaryOpPattern.matcher(expression);

        if (opMatcher.matches()) {
            handleBinaryOperation(
                target,
                opMatcher.group(1).trim(),
                opMatcher.group(2),
                opMatcher.group(3).trim(),
                isFinalDestination
            );
            return;
        }

        // Simple assignment
        handleSimpleAssignment(target, expression, isFinalDestination);
    }

    private void handleSimpleAssignment(String target, String source, boolean isFinalDestination) {
        // Check if source is in register map
        if (tempRegisterMap.containsKey(source)) {
            String val = tempRegisterMap.get(source);
            
            if (val.equals("R2")) {
                // Already in R2
                if (isFinalDestination) {
                    assemblyInstructions.add(String.format("STF   %s, R2%s", target, getFloatNotation(target)));
                } else {
                    tempRegisterMap.put(target, "R2");
                }
            } else if (val.startsWith("int2float")) {
                // It's an int2float expression
                assemblyInstructions.add(String.format("LDF   R2, %s", val));
                if (isFinalDestination) {
                    assemblyInstructions.add(String.format("STF   %s, R2%s", target, getFloatNotation(target)));
                } else {
                    tempRegisterMap.put(target, "R2");
                }
            }
            return;
        }

        // Load the source value
        assemblyInstructions.add(String.format("LDF   R2, %s%s", source, getFloatNotation(source)));

        if (isFinalDestination) {
            assemblyInstructions.add(String.format("STF   %s, R2%s", target, getFloatNotation(target)));
        } else {
            tempRegisterMap.put(target, "R2");
        }
    }

    private void handleBinaryOperation(String target, String op1, String operator, String op2, boolean isFinalDestination) {
        // Get the actual values from register map
        String op1Val = tempRegisterMap.getOrDefault(op1, op1);
        String op2Val = tempRegisterMap.getOrDefault(op2, op2);

        // Check if operands are already in registers
        boolean op1InR2 = op1Val.equals("R2");
        boolean op2InR2 = op2Val.equals("R2");

        String opCode = getOperationCode(operator);
        boolean isCommutative = operator.equals("+") || operator.equals("*");

        if (op2InR2) {
            // op2 is in R2, load op1 into R1
            if (op1Val.startsWith("int2float")) {
                assemblyInstructions.add(String.format("LDF   R1, %s", op1Val));
            } else {
                assemblyInstructions.add(String.format("LDF   R1, %s%s", op1, getFloatNotation(op1)));
            }

            // For non-commutative operations, we need R1 op R2, so swap
            if (isCommutative) {
                assemblyInstructions.add(String.format("%s   R2, R2, R1", opCode));
            } else {
                // For subtraction/division: result = op1 - op2 = R1 - R2
                assemblyInstructions.add(String.format("%s   R2, R1, R2", opCode));
            }

        } else if (op1InR2) {
            // op1 is in R2, load op2 into R1
            if (op2Val.startsWith("int2float")) {
                assemblyInstructions.add(String.format("LDF   R1, %s", op2Val));
            } else {
                assemblyInstructions.add(String.format("LDF   R1, %s%s", op2, getFloatNotation(op2)));
            }

            // op1 op op2 = R2 op R1
            assemblyInstructions.add(String.format("%s   R2, R2, R1", opCode));

        } else {
            // Neither in R2, load both
            if (op1Val.startsWith("int2float")) {
                assemblyInstructions.add(String.format("LDF   R2, %s", op1Val));
            } else {
                assemblyInstructions.add(String.format("LDF   R2, %s%s", op1, getFloatNotation(op1)));
            }

            if (op2Val.startsWith("int2float")) {
                assemblyInstructions.add(String.format("LDF   R1, %s", op2Val));
            } else {
                assemblyInstructions.add(String.format("LDF   R1, %s%s", op2, getFloatNotation(op2)));
            }

            // op1 op op2 = R2 op R1
            assemblyInstructions.add(String.format("%s   R2, R2, R1", opCode));
        }

        // Store result
        if (isFinalDestination) {
            assemblyInstructions.add(String.format("STF   %s, R2%s", target, getFloatNotation(target)));
        } else {
            tempRegisterMap.put(target, "R2");
        }
    }

    private String getFloatNotation(String var) {
        if (var.matches("\\d+\\.\\d+")) return " (float)";
        
        if (var.startsWith("id")) {
            String name = idToNameMap.get(var);
            if (name != null && "float".equals(typeMap.get(name))) {
                return " (float)";
            }
            if ("float".equals(typeMap.get(var))) {
                return " (float)";
            }
        }
        
        if ("float".equals(typeMap.get(var))) return " (float)";
        
        return "";
    }

    private String getOperationCode(String op) {
        switch (op) {
            case "+": return "ADDF";
            case "-": return "SUBF";
            case "*": return "MULF";
            case "/": return "DIVF";
            default: return "ADDF";
        }
    }

    public List<String> getAssemblyCode() {
        return new ArrayList<>(assemblyInstructions);
    }
}
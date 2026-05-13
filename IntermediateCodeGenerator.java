package fundemental;

import java.util.*;

public class IntermediateCodeGenerator {
    private final TreeNode semanticRoot;
    private final Map<String, String> typeMap;
    private final Map<String, String> idToNameMap;
    private int tempCounter;
    private List<String> threeAddressCode;

    public IntermediateCodeGenerator(TreeNode semanticRoot, Map<String, String> typeMap, Map<String, String> idToNameMap) {
        this.semanticRoot = semanticRoot;
        this.typeMap = typeMap;
        this.idToNameMap = idToNameMap;
        this.tempCounter = 1;
        this.threeAddressCode = new ArrayList<>();
    }

    public String generate() {
        if (semanticRoot == null) {
            return "No semantic tree available for ICG.";
        }

        StringBuilder result = new StringBuilder();
        result.append("📝 Intermediate Code Generation (Three Address Code)\n");
        result.append("=".repeat(60)).append("\n\n");

        generateAssignment(semanticRoot);

        for (int i = 0; i < threeAddressCode.size(); i++) {
            result.append(String.format("%2d. %s\n", i + 1, threeAddressCode.get(i)));
        }

        result.append("\n").append("=".repeat(60)).append("\n");
        result.append("✅ Code generation completed!\n");

        return result.toString();
    }

    private void generateAssignment(TreeNode node) {
        if (node == null) return;

        if (node.value.equals(":=") || node.value.equals("=")) {
            String leftSide = node.left.value; // The target variable (e.g., id1)
            String rightResult = generateExpression(node.right);
            
            threeAddressCode.add(leftSide + " = " + rightResult);
        }
    }

    private String generateExpression(TreeNode node) {
        if (node == null) return "";

        if (node.left == null && node.right == null) {
            return node.value;
        }

        if (node.value.equals("int2float")) {
            String operand = generateExpression(node.left);
            String temp = getNewTemp();
            threeAddressCode.add(temp + " = int2float(" + operand + ")");
            return temp;
        }

       
        if (node.value.matches("[+\\-*/]")) {
            String left = generateExpression(node.left);
            String right = generateExpression(node.right);
            String temp = getNewTemp();
            threeAddressCode.add(temp + " = " + left + " " + node.value + " " + right);
            return temp;
        }

        return node.value;
    }

    private String getNewTemp() {
        return "temp" + (tempCounter++);
    }

    public List<String> getCodeList() {
        return new ArrayList<>(threeAddressCode);
    }

 
}
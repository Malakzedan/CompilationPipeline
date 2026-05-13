package fundemental;

import java.util.Map;
import java.util.HashMap;

public class SemanticAnalyzer {
    private final TreeNode root;
    private final Map<String, String> typeMap; 
    private final Map<String, String> idToNameMap;
    private boolean hasAnyFloat;
    private boolean hasFloatLiteral;

    public SemanticAnalyzer(TreeNode root, Map<String, String> typeMap, Map<String, String> lexicalIdMap) {
        this.root = root;
        this.typeMap = typeMap;
        this.idToNameMap = lexicalIdMap;
        this.hasAnyFloat = typeMap.values().stream().anyMatch(type -> type != null && type.equals("float"));
        this.hasFloatLiteral = checkForFloatLiterals(root);
        
        if (hasFloatLiteral) {
            hasAnyFloat = true;
        }
    }

    private boolean checkForFloatLiterals(TreeNode node) {
        if (node == null) return false;
        
        if (node.value.matches("\\d+\\.\\d+")) {
            return true;
        }
        
        return checkForFloatLiterals(node.left) || checkForFloatLiterals(node.right);
    }

    public TreeNode analyze() {
        if (root == null) return null;
        TreeNode clonedRoot = cloneTree(root);
        return analyzeNode(clonedRoot, true);
    }

    private TreeNode cloneTree(TreeNode node) {
        if (node == null) return null;
        TreeNode clone = new TreeNode(node.value);
        clone.left = cloneTree(node.left);
        clone.right = cloneTree(node.right);
        return clone;
    }

    private TreeNode analyzeNode(TreeNode node, boolean isLeftOfAssignment) {
        if (node == null) return null;

        if (node.value.equals(":=") || node.value.equals("=")) {
            node.left = analyzeNode(node.left, true);
            node.right = analyzeNode(node.right, false);
            node.type = null;
            return node;
        }

        if (node.left == null && node.right == null) {
            String value = node.value;
            
            if (isLeftOfAssignment) {
                node.type = null;
                return node;
            }
            
            if (value.matches("\\d+\\.\\d+")) {
                node.type = "float";
                return node; 
            }
            
            if (value.startsWith("id")) {
                String idType = typeMap.get(value);
                
                if (idType == null && idToNameMap.containsKey(value)) {
                    String originalName = idToNameMap.get(value);
                    idType = typeMap.get(originalName);
                }
                
                if (idType == null) {
                    idType = "int";
                }
                
                node.type = idType; 
                

                if (idType.equals("int") && hasAnyFloat) {
                    TreeNode conversionNode = new TreeNode("int2float");
                    conversionNode.left = node;
                    conversionNode.right = null;
                    conversionNode.type = "float";
                    return conversionNode;
                }
                
                return node;
            }
            
            node.type = "int";
            
            if (hasAnyFloat) {
                TreeNode conversionNode = new TreeNode("int2float");
                conversionNode.left = node;
                conversionNode.right = null;
                conversionNode.type = "float";
                return conversionNode;
            }
            
            return node;
        }

        node.left = analyzeNode(node.left, false);
        node.right = analyzeNode(node.right, false);

        String leftType = node.left != null ? node.left.type : "int";
        String rightType = node.right != null ? node.right.type : "int";

        if (leftType != null && rightType != null) {
            if (leftType.equals("float") || rightType.equals("float")) {
                node.type = "float";
            } else {
                node.type = "int";
            }
        }

        return node;
    }
}
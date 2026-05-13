package fundemental;

import java.util.*;

public class SyntaxAnalyzerGUI {

    private static ArrayList<String> tokens;
    private static int current;

    public static TreeNode buildParseTree(String lexicalForm) {
        if (lexicalForm.trim().isEmpty()) {
            throw new RuntimeException("No lexical form provided for syntax analysis.");
        }

        tokens = new ArrayList<>(Arrays.asList(lexicalForm.split("\\s+")));
        current = 0;

        TreeNode root = parseStatement();

        if (current < tokens.size()) {
            throw new RuntimeException("Extra tokens found: " + tokens.get(current));
        }

        return root;
    }

    private static TreeNode parseStatement() {
        String id = getNextToken();
        if (!id.startsWith("id")) throw new RuntimeException("Expected identifier, found: " + id);

        String assign = getNextToken();
        if (!(assign.equals(":=") || assign.equals("=")))
            throw new RuntimeException("Expected ':=' or '=', found: " + assign);

        TreeNode root = new TreeNode(assign);
        root.left = new TreeNode(id);
        root.right = parseExpression();
        return root;
    }

    private static TreeNode parseExpression() {
        TreeNode left = parseTerm();

        while (hasNext() && (peek().equals("+") || peek().equals("-"))) {
            String op = getNextToken();
            TreeNode opNode = new TreeNode(op);
            opNode.left = left;
            opNode.right = parseTerm();
            left = opNode;
        }
        return left;
    }

    private static TreeNode parseTerm() {
        TreeNode left = parseFactor();

        while (hasNext() && (peek().equals("*") || peek().equals("/"))) {
            String op = getNextToken();
            TreeNode opNode = new TreeNode(op);
            opNode.left = left;
            opNode.right = parseFactor();
            left = opNode;
        }
        return left;
    }

    private static TreeNode parseFactor() {
        String token = getNextToken();

        if (token.startsWith("id") || token.matches("\\d+(\\.\\d+)?")) {
            return new TreeNode(token);
        } else if (token.equals("(")) {
            TreeNode expr = parseExpression();
            String close = getNextToken();
            if (!close.equals(")")) throw new RuntimeException("Expected ')'");
            return expr;
        } else {
            throw new RuntimeException("Invalid token in expression: " + token);
        }
    }

    private static String getNextToken() {
        if (current >= tokens.size())
            throw new RuntimeException("Unexpected end of input.");
        return tokens.get(current++);
    }

    private static String peek() {
        return tokens.get(current);
    }

    private static boolean hasNext() {
        return current < tokens.size();
    }
}

package fundemental;

import java.util.*;

public class LexicalAnalyzerGUI {

    static Set<String> reservedWords = new HashSet<>(Arrays.asList(
            "if", "then", "else", "end", "repeat", "until", "read", "write"
    ));

    static Set<String> arithmeticSymbols = new HashSet<>(Arrays.asList("+", "-", "*", "/"));
    static Set<String> comparisonSymbols = new HashSet<>(Collections.singletonList("<"));
    static Set<String> assignmentSymbols = new HashSet<>(Arrays.asList(":=", "="));
    static Set<String> parentheses = new HashSet<>(Arrays.asList("(", ")"));
    static Set<String> semicolons = new HashSet<>(Collections.singletonList(";"));
    static Set<String> commentBrackets = new HashSet<>(Arrays.asList("{", "}"));

    static boolean isFloat(String s) { return s.matches("\\d+\\.\\d+"); }
    static boolean isInt(String s) { return s.matches("\\d+"); }
    static boolean isIdentifier(String s) { return s.matches("[a-zA-Z][a-zA-Z0-9_]*"); }
    static boolean isComment(String s) { return s.startsWith("%%") && s.length() > 2 && Character.isLetter(s.charAt(2)); }

    static boolean containsArabic(String s) {
        for (char c : s.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.ARABIC) {
                return true;
            }
        }
        return false;
    }

    static boolean containsInvalidCharacters(String s) {
        for (char c : s.toCharArray()) {
            if (c > 127 || (c < 32 && c != '\n' && c != '\r' && c != '\t')) {
                return true;
            }
        }
        return false;
    }

    static boolean isMathematicalForm(String input) {
        String pattern = "^[\\w\\s\\d\\+\\-\\*/<>=:;(){}%%.]*$";
        return input.matches(pattern);
    }

    public static Map<String, String> getIdMapping(String input) {
        input = input.replace(":=", " __ASSIGN__ ");
        String formatted = input
                .replace("(", " ( ")
                .replace(")", " ) ")
                .replace("+", " + ")
                .replace("-", " - ")
                .replace("*", " * ")
                .replace("/", " / ")
                .replace("<", " < ")
                .replace(";", " ; ")
                .replace("{", " { ")
                .replace("}", " } ")
                .replace("=", " = ")
                .replace("__ASSIGN__", ":=");

        String[] tokens = formatted.trim().split("\\s+");
        
        int assignPos = -1;
        for (int i = 0; i < tokens.length; i++) {
            if (assignmentSymbols.contains(tokens[i])) {
                assignPos = i;
                break;
            }
        }
        
        Map<String, String> idMap = new LinkedHashMap<>();
        Map<String, String> rightHandIdMap = new HashMap<>();
        String leftHandIdentifier = null;
        int idCount = 1;

        // First pass: identify left-hand side identifier
        if (assignPos > 0 && assignPos < tokens.length) {
            for (int i = 0; i < assignPos; i++) {
                String token = tokens[i];
                if (isIdentifier(token) && !reservedWords.contains(token)) {
                    leftHandIdentifier = token;
                    if (!idMap.containsKey(token)) {
                        idMap.put(token, "id" + idCount);
                        idCount++;
                    }
                    break;
                }
            }
        }

        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];
            if (isIdentifier(token) && !reservedWords.contains(token)) {
                boolean isRightHandSide = (assignPos != -1 && i > assignPos);
                
                if (isRightHandSide && token.equals(leftHandIdentifier)) {
                    String rightHandKey = token + "_rhs";
                    if (!rightHandIdMap.containsKey(rightHandKey)) {
                        rightHandIdMap.put(rightHandKey, "id" + idCount);
                        idCount++;
                    }
                } else if (!idMap.containsKey(token)) {
                    // New identifier (left-hand side or different right-hand side identifier)
                    idMap.put(token, "id" + idCount);
                    idCount++;
                }
            }
        }

        Map<String, String> reverseMap = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : idMap.entrySet()) {
            reverseMap.put(entry.getValue(), entry.getKey());
        }
        for (Map.Entry<String, String> entry : rightHandIdMap.entrySet()) {
            String originalName = entry.getKey().replace("_rhs", "");
            reverseMap.put(entry.getValue(), originalName);
        }
        
        return reverseMap;
    }

    public static String analyze(String input) {
        if (input.trim().isEmpty()) {
            return "⚠️ Please enter some input.";
        }

        if (containsArabic(input)) {
            return "❌ Lexical Error: Arabic characters detected!\n" +
                   "Invalid input: Contains non-English characters.\n" +
                   "Please use only English letters, numbers, and operators.";
        }

        if (containsInvalidCharacters(input)) {
            return "❌ Lexical Error: Invalid characters detected!\n" +
                   "Please use only ASCII characters (English letters, numbers, and standard symbols).";
        }

        if (!isMathematicalForm(input)) {
            return "❌ Error: Input is not a valid mathematical or expression form!";
        }

        input = input.replace(":=", " __ASSIGN__ ");
        String formatted = input
                .replace("(", " ( ")
                .replace(")", " ) ")
                .replace("+", " + ")
                .replace("-", " - ")
                .replace("*", " * ")
                .replace("/", " / ")
                .replace("<", " < ")
                .replace(";", " ; ")
                .replace("{", " { ")
                .replace("}", " } ")
                .replace("=", " = ")
                .replace("__ASSIGN__", ":=");

        String[] tokens = formatted.trim().split("\\s+");

        StringBuilder result = new StringBuilder("📦 Tokens:\n");
        boolean hasError = false;

        for (String token : tokens) {
            if (containsArabic(token) || containsInvalidCharacters(token)) {
                result.append(token).append(" : ❌ Invalid Characters (Lexical Error)\n");
                hasError = true;
                continue;
            }

            if (reservedWords.contains(token)) {
                result.append(token).append(" : Reserved Word\n");
            } else if (arithmeticSymbols.contains(token)) {
                result.append(token).append(" : Arithmetic Operator\n");
            } else if (comparisonSymbols.contains(token)) {
                result.append(token).append(" : Comparison Operator\n");
            } else if (assignmentSymbols.contains(token)) {
                result.append(token).append(" : Assignment Operator\n");
            } else if (parentheses.contains(token)) {
                result.append(token).append(" : Parenthesis\n");
            } else if (semicolons.contains(token)) {
                result.append(token).append(" : Semicolon\n");
            } else if (commentBrackets.contains(token)) {
                result.append(token).append(" : Curly Bracket\n");
            } else if (isComment(token)) {
                result.append(token).append(" : Comment\n");
            } else if (isFloat(token)) {
                result.append(token).append(" : Float Number\n");
            } else if (isInt(token)) {
                result.append(token).append(" : Integer Number\n");
            } else if (isIdentifier(token)) {
                result.append(token).append(" : Identifier\n");
            } else {
                result.append(token).append(" : ❌ Unknown Token (Error)\n");
                hasError = true;
            }
        }

        if (hasError) {
            result.append("\n❌ Lexical Error: Cannot generate lexical form due to invalid tokens!");
            return result.toString();
        }

        Map<String, String> idMap = new HashMap<>();
        String lexicalForm = generateLexicalForm(tokens, idMap);

        result.append("\n✅ Lexical Form:\n");
        result.append(lexicalForm).append("\n");

        return result.toString();
    }

    private static String generateLexicalForm(String[] tokens, Map<String, String> idMap) {
        int idCount = 1;
        StringBuilder lexicalForm = new StringBuilder();
        
        int assignPos = -1;
        for (int i = 0; i < tokens.length; i++) {
            if (assignmentSymbols.contains(tokens[i])) {
                assignPos = i;
                break;
            }
        }
        
        Map<String, String> rightHandIdMap = new HashMap<>();
        String leftHandIdentifier = null;
        
        if (assignPos > 0 && assignPos < tokens.length) {
            for (int i = 0; i < assignPos; i++) {
                String token = tokens[i];
                if (isIdentifier(token) && !reservedWords.contains(token)) {
                    leftHandIdentifier = token;
                    if (!idMap.containsKey(token)) {
                        idMap.put(token, "id" + idCount);
                        idCount++;
                    }
                    break;
                }
            }
        }

        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];

            if (isComment(token)) continue;

            if (isIdentifier(token) && !reservedWords.contains(token)) {
                boolean isRightHandSide = (assignPos != -1 && i > assignPos);
                
                if (isRightHandSide) {
                    if (token.equals(leftHandIdentifier)) {
                        String rightHandKey = token + "_rhs";
                        if (!rightHandIdMap.containsKey(rightHandKey)) {
                            rightHandIdMap.put(rightHandKey, "id" + idCount);
                            idCount++;
                        }
                        lexicalForm.append(rightHandIdMap.get(rightHandKey));
                    } else {
                        if (!idMap.containsKey(token)) {
                            idMap.put(token, "id" + idCount);
                            idCount++;
                        }
                        lexicalForm.append(idMap.get(token));
                    }
                } else {
                    if (!idMap.containsKey(token)) {
                        idMap.put(token, "id" + idCount);
                        idCount++;
                    }
                    lexicalForm.append(idMap.get(token));
                }
            } else {
                lexicalForm.append(token);
            }

            if (i < tokens.length - 1 && !isComment(tokens[i + 1])) {
                lexicalForm.append(" ");
            }
        }

        return lexicalForm.toString();
    }
}
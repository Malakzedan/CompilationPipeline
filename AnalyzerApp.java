package fundemental;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;
 
public class AnalyzerApp {

    public static void createAndShowGUI() {
        JFrame frame = new JFrame("Compiler Analysis Tool");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1600, 900);
        frame.setLayout(new BorderLayout());
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ===================== HEADER PANEL =====================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(45, 15, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = new JLabel(" Compiler Analysis Tool");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 182, 193));
        
        JLabel subtitleLabel = new JLabel("Complete Compiler Pipeline: Lexical → Syntax → Semantic → ICG → Optimization & Assembly");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(255, 218, 233));
        
        JPanel titlePanel = new JPanel(new BorderLayout(5, 8));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        frame.add(headerPanel, BorderLayout.NORTH);

        // ===================== MAIN CONTENT AREA WITH CARD LAYOUT =====================
        JPanel mainContentPanel = new JPanel();
        CardLayout cardLayout = new CardLayout();
        mainContentPanel.setLayout(cardLayout);
        mainContentPanel.setBackground(new Color(255, 245, 250));

        // ===================== INPUT PANEL (ALWAYS VISIBLE) =====================
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(createModernBorder(" Source Code Input", new Color(255, 105, 250)));
        inputPanel.setBackground(Color.WHITE);
        
        // Input Type Selection
        JPanel typeSelectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        typeSelectionPanel.setBackground(Color.WHITE);
        
        JLabel typeLabel = new JLabel("Input Mode:");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        typeLabel.setForeground(Color.BLACK);
        
        ButtonGroup typeGroup = new ButtonGroup();
        JRadioButton mathFormRadio = new JRadioButton("Math Form (=)");
        JRadioButton sourceCodeRadio = new JRadioButton("Source Code (:=)");
        mathFormRadio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sourceCodeRadio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mathFormRadio.setBackground(Color.WHITE);
        sourceCodeRadio.setBackground(Color.WHITE);
        sourceCodeRadio.setSelected(true);
        
        typeGroup.add(mathFormRadio);
        typeGroup.add(sourceCodeRadio);
        
        typeSelectionPanel.add(typeLabel);
        typeSelectionPanel.add(sourceCodeRadio);
        typeSelectionPanel.add(mathFormRadio);
        
        inputPanel.add(typeSelectionPanel, BorderLayout.NORTH);
        
        JTextArea inputArea = new JTextArea(6, 50);
        inputArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 14));
        inputArea.setBackground(new Color(255, 240, 245));
        inputArea.setForeground(new Color(199, 21, 133));
        inputArea.setCaretColor(Color.BLACK);
        inputArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createLineBorder(new Color(255, 182, 193), 2));
        
        inputPanel.add(inputScroll, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton analyzeButton = createModernButton(" Run Analysis", new Color(255, 105, 180), new Color(219, 112, 147));
        JButton clearButton = createModernButton(" Clear All", new Color(255, 182, 193), new Color(255, 105, 180));
        
      


        buttonPanel.add(analyzeButton);
        buttonPanel.add(clearButton);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        // ===================== OUTPUT PANELS (CARDS) =====================
        
        // 1. Lexical Analysis Panel
        JTextArea lexicalOutput = new JTextArea();
        lexicalOutput.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        lexicalOutput.setEditable(false);
        lexicalOutput.setBackground(Color.WHITE);
        lexicalOutput.setForeground(new Color(102, 0, 51));
        lexicalOutput.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JScrollPane lexicalScroll = new JScrollPane(lexicalOutput);
        lexicalScroll.setBorder(createModernBorder(" Lexical Analysis",new Color(255, 105, 180)));
        
        JPanel lexicalPanel = createOutputPanel(lexicalScroll);
        
        // 2. Syntax Parse Tree Panel
        ParseTreePanel syntaxPanel = new ParseTreePanel();
        syntaxPanel.setBackground(Color.WHITE);
        JScrollPane syntaxScroll = new JScrollPane(syntaxPanel);
        syntaxScroll.setBorder(createModernBorder(" Syntax Parse Tree", new Color(255, 20, 147)));
        syntaxScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        syntaxScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        JPanel syntaxTreePanel = createOutputPanel(syntaxScroll);

        // 3. Semantic Parse Tree Panel
        ParseTreePanel semanticPanel = new ParseTreePanel();
        semanticPanel.setBackground(Color.WHITE);
        JScrollPane semanticScroll = new JScrollPane(semanticPanel);
        semanticScroll.setBorder(createModernBorder(" Semantic Parse Tree", new Color(255, 105, 180)));
        semanticScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        semanticScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        JPanel semanticTreePanel = createOutputPanel(semanticScroll);

        // 4. ICG Panel
        JTextArea icgOutput = new JTextArea();
        icgOutput.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        icgOutput.setEditable(false);
        icgOutput.setBackground(Color.WHITE);
        icgOutput.setForeground(new Color(102, 0, 51));
        icgOutput.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JScrollPane icgScroll = new JScrollPane(icgOutput);
        icgScroll.setBorder(createModernBorder(" Intermediate Code Generation", new Color(255, 105, 180)));
        
        JPanel icgPanel = createOutputPanel(icgScroll);

        // 5. Optimization & Code Generation Panel (Combined)
        JTextArea optCodeGenOutput = new JTextArea();
        optCodeGenOutput.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        optCodeGenOutput.setEditable(false);
        optCodeGenOutput.setBackground(Color.WHITE);
        optCodeGenOutput.setForeground(Color.BLACK);
        optCodeGenOutput.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JScrollPane optCodeGenScroll = new JScrollPane(optCodeGenOutput);
        optCodeGenScroll.setBorder(createModernBorder(" Optimization & Assembly Generation", new Color(236, 72, 153)));
        
        JPanel optCodeGenPanel = createOutputPanel(optCodeGenScroll);

        // Add all cards to main content
        mainContentPanel.add(lexicalPanel, "LEXICAL");
        mainContentPanel.add(syntaxTreePanel, "SYNTAX");
        mainContentPanel.add(semanticTreePanel, "SEMANTIC");
        mainContentPanel.add(icgPanel, "ICG");
        mainContentPanel.add(optCodeGenPanel, "OPTCODEGEN");

        // ===================== NAVIGATION PANEL =====================
        JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        navigationPanel.setBackground(new Color(255, 240, 245));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JButton lexicalBtn = createNavButton(" Lexical", new Color(255, 105, 180), new Color(255, 20, 147));
        JButton syntaxBtn = createNavButton(" Syntax", new Color(255, 20, 147), new Color(199, 21, 133));
        JButton semanticBtn = createNavButton(" Semantic", new Color(255, 105, 180), new Color(255, 20, 147));
        JButton icgBtn = createNavButton(" ICG", new Color(255, 182, 193), new Color(255, 105, 180));
        JButton optCodeGenBtn = createNavButton(" Opt & Assembly", new Color(255, 20, 147), new Color(219, 112, 147));
        
        navigationPanel.add(lexicalBtn);
        navigationPanel.add(syntaxBtn);
        navigationPanel.add(semanticBtn);
        navigationPanel.add(icgBtn);
        navigationPanel.add(optCodeGenBtn);

        // Navigation button actions
        lexicalBtn.addActionListener(e -> {
            showResultWindow(frame, " Lexical Analysis", lexicalOutput.getText(), new Color(153, 102, 255));
        });
        syntaxBtn.addActionListener(e -> {
            showTreeWindow(frame, " Syntax Parse Tree", syntaxPanel, new Color(128, 0, 128));
        });
        semanticBtn.addActionListener(e -> {
            showTreeWindow(frame, " Semantic Parse Tree", semanticPanel, new Color(186, 85, 211));
        });
        icgBtn.addActionListener(e -> {
            showResultWindow(frame, " Intermediate Code Generation", icgOutput.getText(), new Color(148, 0, 211));
        });
        optCodeGenBtn.addActionListener(e -> {
            showResultWindow(frame, " Optimization & Assembly Generation", optCodeGenOutput.getText(), new Color(221, 160, 221));
        });

        // Set initial active button
        JButton[] allButtons = {lexicalBtn, syntaxBtn, semanticBtn, icgBtn, optCodeGenBtn};
        updateActiveButton(allButtons, lexicalBtn);

        // ===================== LAYOUT ASSEMBLY =====================
        JPanel contentWrapper = new JPanel(new BorderLayout(0, 0));
        contentWrapper.setBackground(new Color(248, 250, 252));
        contentWrapper.add(inputPanel, BorderLayout.NORTH);
        contentWrapper.add(navigationPanel, BorderLayout.CENTER);
        contentWrapper.add(mainContentPanel, BorderLayout.SOUTH);
        
        JScrollPane mainScrollPane = new JScrollPane(contentWrapper);
        mainScrollPane.setBorder(null);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        frame.add(mainScrollPane, BorderLayout.CENTER);

        // ===================== BUTTON ACTIONS =====================
        analyzeButton.addActionListener(e -> {
            String input = inputArea.getText().trim();
            if (input.isEmpty()) {
                showModernMessage(frame, " Please enter source code to analyze.", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                boolean isMathForm = mathFormRadio.isSelected();
                
                if (!isMathForm && containsMathFormPattern(input)) {
                    lexicalOutput.setText(" Lexical Analysis\n");
                    lexicalOutput.append(" Input Type: Source Code (:=)\n");
                    lexicalOutput.append("=".repeat(60) + "\n\n");
                    lexicalOutput.append(" Lexical Error: Math form pattern detected!\n");
                    lexicalOutput.append("Please use explicit '*' operator or select 'Math Form' mode.");
                    icgOutput.setText(" Cannot generate ICG due to lexical errors.");
                    optCodeGenOutput.setText(" Cannot generate optimization and assembly code due to lexical errors.");
                    cardLayout.show(mainContentPanel, "LEXICAL");
                    updateActiveButton(allButtons, lexicalBtn);
                    showModernMessage(frame, " Math form pattern detected!\nPlease use explicit '*' operator.", "Lexical Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String processedInput = input;
                boolean wasConverted = false;
                String conversionDetails = "";
                
                if (isMathForm) {
                    if (containsMathFormPattern(input)) {
                        processedInput = convertMathFormToSourceCode(input);
                        conversionDetails += " Math patterns converted\n";
                        wasConverted = true;
                    }
                    
                    if (input.contains("=") && !input.contains(":=")) {
                        int eqIndex = processedInput.indexOf('=');
                        if (eqIndex > 0) {
                            processedInput = processedInput.substring(0, eqIndex) + ":=" + processedInput.substring(eqIndex + 1);
                            conversionDetails += " Assignment converted: = → :=\n";
                            wasConverted = true;
                        }
                    }
                }
                
                lexicalOutput.setText(" Lexical Analysis\n");
                lexicalOutput.append("=".repeat(60) + "\n\n");
                lexicalOutput.append(" Input Mode: " + (isMathForm ? "Math Form (=)" : "Source Code (:=)") + "\n");
                if (wasConverted) {
                    lexicalOutput.append(conversionDetails);
                    lexicalOutput.append(" Original: " + input + "\n");
                    lexicalOutput.append(" Processed: " + processedInput + "\n");
                }
                lexicalOutput.append("\n" + "=".repeat(60) + "\n\n");
                
                LexicalAnalysisResult lexicalResult = performLexicalAnalysis(processedInput);
                lexicalOutput.append(lexicalResult.outputText());

                if (!lexicalResult.hasError()) {
                    String leftHandId = extractLeftHandIdentifier(processedInput);
                    Set<String> rightHandIds = extractRightHandIdentifiers(processedInput);
                    
                    Map<String, String> lexicalIdMap = LexicalAnalyzerGUI.getIdMapping(processedInput);
                    
                    Map<String, String> typeMap = promptForDataTypes(frame, lexicalResult.idMap(), leftHandId, rightHandIds);
                    
                    if (typeMap == null) {
                        lexicalOutput.append("\n" + "=".repeat(60) + "\n");
                        lexicalOutput.append(" Invalid data types selected!\n");
                        lexicalOutput.append("Only 'int' and 'float' are supported.");
                        icgOutput.setText(" Cannot generate ICG due to type errors.");
                        optCodeGenOutput.setText(" Cannot generate optimization and assembly code due to type errors.");
                        cardLayout.show(mainContentPanel, "LEXICAL");
                        updateActiveButton(allButtons, lexicalBtn);
                        return;
                    }
                    
                    Map<String, String> idToTypeMap = createIdToTypeMap(lexicalResult.lexicalForm(), typeMap, lexicalIdMap, leftHandId);
                    
                    lexicalOutput.append("\n" + "=".repeat(60) + "\n");
                    lexicalOutput.append(" Data Type Mapping:\n");
                    for (var entry : idToTypeMap.entrySet()) {
                        String idName = lexicalIdMap.get(entry.getKey());
                        lexicalOutput.append("   " + entry.getKey() + " (" + (idName != null ? idName : "?") + ") → " + entry.getValue() + "\n");
                    }

                    TreeNode syntaxRoot = SyntaxAnalyzerGUI.buildParseTree(lexicalResult.lexicalForm());
                    syntaxPanel.setRoot(syntaxRoot);
                    syntaxPanel.revalidate();
                    syntaxPanel.repaint();

                    SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(syntaxRoot, idToTypeMap, lexicalIdMap);
                    TreeNode semanticRoot = semanticAnalyzer.analyze();
                    semanticPanel.setRoot(semanticRoot);
                    semanticPanel.revalidate();
                    semanticPanel.repaint();
                    
                    IntermediateCodeGenerator icg = new IntermediateCodeGenerator(semanticRoot, typeMap, lexicalIdMap);
                    String icgCode = icg.generate();
                    icgOutput.setText(icgCode);
                    
                    CodeOptimizer optimizer = new CodeOptimizer(icg.getCodeList());
                    String optimizedCode = optimizer.optimize();
                    
                    // Generate assembly code with 3 parameters: optimizedCode, typeMap, lexicalIdMap
                    CodeGenerator codeGen = new CodeGenerator(optimizer.getOptimizedCode(), typeMap, lexicalIdMap);
                    String assemblyCode = codeGen.generate();
                    
                    // Combine optimization and assembly output
                    optCodeGenOutput.setText(optimizedCode + "\n\n" + assemblyCode);
                    
                    showModernMessage(frame, " Analysis completed successfully!\nClick the colored buttons to view results in popup windows.", "Success", JOptionPane.INFORMATION_MESSAGE);

                } else {
                    icgOutput.setText(" Cannot generate ICG due to lexical errors.");
                    optCodeGenOutput.setText(" Cannot generate optimization and assembly code due to lexical errors.");
                    cardLayout.show(mainContentPanel, "LEXICAL");
                    updateActiveButton(allButtons, lexicalBtn);
                    showModernMessage(frame, " Lexical errors detected.\nPlease fix the input and try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                icgOutput.setText(" Error:\n" + ex.getMessage());
                optCodeGenOutput.setText(" Error:\n" + ex.getMessage());
                showModernMessage(frame, " Error: " + ex.getMessage(), "Analysis Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearButton.addActionListener(e -> {
            inputArea.setText("");
            lexicalOutput.setText("");
            icgOutput.setText("");
            optCodeGenOutput.setText("");
            syntaxPanel.setRoot(null);
            semanticPanel.setRoot(null);
            syntaxPanel.repaint();
            semanticPanel.repaint();
            cardLayout.show(mainContentPanel, "LEXICAL");
            updateActiveButton(allButtons, lexicalBtn);
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ===================== HELPER METHODS FOR UI =====================
    
    private static void showResultWindow(JFrame parent, String title, String content, Color themeColor) {
        JDialog dialog = new JDialog(parent, title, false);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(themeColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Content
        JTextArea textArea = new JTextArea(content);
        textArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(Color.BLACK);
        textArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 2));
        
        // Close button
        JButton closeBtn = createModernButton(" Close", new Color(100, 116, 139), new Color(71, 85, 105));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(closeBtn);
        
        closeBtn.addActionListener(e -> dialog.dispose());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private static void showTreeWindow(JFrame parent, String title, ParseTreePanel treePanel, Color themeColor) {
        JDialog dialog = new JDialog(parent, title, false);
        dialog.setSize(1000, 800);
        dialog.setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(themeColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Tree panel clone
        ParseTreePanel clonedTree = new ParseTreePanel();
        clonedTree.setRoot(treePanel.getRoot());
        clonedTree.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(clonedTree);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 2));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        // Close button
        JButton closeBtn = createModernButton(" Close", new Color(100, 116, 139), new Color(71, 85, 105));
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(closeBtn);
        
        closeBtn.addActionListener(e -> dialog.dispose());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private static JPanel createOutputPanel(JComponent content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }
    
    private static void updateActiveButton(JButton[] buttons, JButton activeButton) {
        for (JButton btn : buttons) {
            btn.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        }
        activeButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(activeButton.getBackground().darker(), 3),
            BorderFactory.createEmptyBorder(9, 25, 9, 25)
        ));
    }
    
    private static JButton createNavButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setPreferredSize(new Dimension(180, 50));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private static JButton createModernButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(180, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private static Border createModernBorder(String title, Color color) {
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(color, 2, true),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Segoe UI", Font.BOLD, 14),
            color
        );
        return BorderFactory.createCompoundBorder(
            titledBorder,
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }
    
    private static void showModernMessage(JFrame parent, String message, String title, int messageType) {
        JOptionPane.showMessageDialog(parent, message, title, messageType);
    }

    // ===================== ANALYSIS HELPER METHODS =====================
 
    private static boolean containsMathFormPattern(String input) {
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            char current = chars[i];
            char next = chars[i + 1];
            
            if (Character.isDigit(current) && Character.isLetter(next)) {
                boolean isFloat = false;
                if (i > 0) {
                    for (int j = i - 1; j >= 0 && (Character.isDigit(chars[j]) || chars[j] == '.'); j--) {
                        if (chars[j] == '.') {
                            isFloat = true;
                            break;
                        }
                    }
                }
                if (!isFloat) return true;
            }
            else if (Character.isLetter(current) && Character.isDigit(next)) {
                return true;
            }
        }
        return false;
    }
    
    private static String convertMathFormToSourceCode(String input) {
        StringBuilder result = new StringBuilder();
        char[] chars = input.toCharArray();
        
        for (int i = 0; i < chars.length; i++) {
            result.append(chars[i]);
            
            if (i < chars.length - 1) {
                char current = chars[i];
                char next = chars[i + 1];
         
                if (Character.isDigit(current) && Character.isLetter(next)) {
                    boolean isFloat = false;
                    if (i > 0) {
                        for (int j = i - 1; j >= 0 && (Character.isDigit(chars[j]) || chars[j] == '.'); j--) {
                            if (chars[j] == '.') {
                                isFloat = true;
                                break;
                            }
                        }
                    }
                    if (!isFloat) result.append("*");
                }
                else if (Character.isLetter(current) && Character.isDigit(next)) {
                    result.append("*");
                }
            }
        }
        
        return result.toString();
    }
    
    private static LexicalAnalysisResult performLexicalAnalysis(String input) {
        String resultText = LexicalAnalyzerGUI.analyze(input);
        int formIndex = resultText.indexOf(" Lexical Form:");
        String lexicalForm = "";
        if (formIndex != -1) {
            lexicalForm = resultText.substring(formIndex + " Lexical Form:".length()).trim().split("\n")[0];
        }
        Map<String, String> idMap = extractIdMap(resultText);
        boolean hasError = resultText.contains(" Lexical Error");
        return new LexicalAnalysisResult(resultText, lexicalForm, idMap, hasError);
    }

    private static Map<String, String> extractIdMap(String text) {
        Map<String, String> map = new LinkedHashMap<>();
        String[] lines = text.split("\n");
        for (String line : lines) {
            if (line.contains(": Identifier")) {
                String id = line.split(" : ")[0].trim();
                map.put(id, id);
            }
        }
        return map;
    }

    private static String extractLeftHandIdentifier(String input) {
        String trimmed = input.trim();
        int assignPos = trimmed.indexOf(":=");
        if (assignPos == -1) assignPos = trimmed.indexOf("=");
        if (assignPos > 0) {
            return trimmed.substring(0, assignPos).trim();
        }
        return "";
    }

    private static Map<String, String> createIdToTypeMap(String lexicalForm, Map<String, String> typeMap,  Map<String, String> lexicalIdMap, String leftHandId) {
        Map<String, String> idToTypeMap = new HashMap<>();
        if (lexicalForm == null || lexicalForm.isEmpty()) return idToTypeMap;
        
        String[] tokens = lexicalForm.split("\\s+");
        int assignPos = -1;
        for (int i = 0; i < tokens.length; i++) {
            if (tokens[i].equals(":=") || tokens[i].equals("=")) {
                assignPos = i;
                break;
            }
        }
        
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];
            if (token.startsWith("id")) {
                boolean isLeftHandSide = (assignPos != -1 && i < assignPos);
                if (isLeftHandSide) {
                    idToTypeMap.put(token, "int");
                } else {
                    String idName = lexicalIdMap.get(token);
                    if (idName != null && typeMap.containsKey(idName)) {
                        idToTypeMap.put(token, typeMap.get(idName));
                    } else {
                        idToTypeMap.put(token, "int");
                    }
                }
            }
        }
        return idToTypeMap;
    }

    private static Set<String> extractRightHandIdentifiers(String input) {
        Set<String> rightHandIds = new LinkedHashSet<>();
        String trimmed = input.trim();
        int assignPos = trimmed.indexOf(":=");
        if (assignPos == -1) assignPos = trimmed.indexOf("=");
        
        if (assignPos > 0 && assignPos < trimmed.length() - 1) {
            String rightPart = trimmed.substring(assignPos + (trimmed.substring(assignPos).startsWith(":=") ? 2 : 1)).trim();
            String formatted = rightPart
                    .replace("(", " ( ").replace(")", " ) ")
                    .replace("+", " + ").replace("-", " - ")
                    .replace("*", " * ").replace("/", " / ")
                    .replace("<", " < ").replace(";", " ; ");
            
            String[] tokens = formatted.trim().split("\\s+");
            Set<String> reservedWords = new HashSet<>(Arrays.asList(
                    "if", "then", "else", "end", "repeat", "until", "read", "write"
            ));
            
            for (String token : tokens) {
                if (token.matches("[a-zA-Z][a-zA-Z0-9_]*") && !reservedWords.contains(token)) {
                    rightHandIds.add(token);
                }
            }
        }
        return rightHandIds;
    }

    private static Map<String, String> promptForDataTypes(JFrame parent, Map<String, String> idMap, 
                                                           String leftHandId, Set<String> rightHandIds) {
        Map<String, String> typeMap = new HashMap<>();
        
        if (!leftHandId.isEmpty()) {
            typeMap.put(leftHandId, "int");
        }
        
        Map<String, String> filteredIdMap = new LinkedHashMap<>();
        for (String id : idMap.keySet()) {
            if (rightHandIds.contains(id)) {
                filteredIdMap.put(id, idMap.get(id));
            }
        }
        
        if (filteredIdMap.isEmpty()) return typeMap;

        JPanel panel = new JPanel(new GridLayout(filteredIdMap.size(), 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        Map<String, JComboBox<String>> comboBoxes = new HashMap<>();
        
        for (String id : filteredIdMap.keySet()) {
            JLabel label = new JLabel(id + " :");
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            JComboBox<String> combo = new JComboBox<>(new String[]{"int", "float", "string", "char"});
            combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            combo.setSelectedIndex(0);
            
            panel.add(label);
            panel.add(combo);
            comboBoxes.put(id, combo);
        }
        
        int result = JOptionPane.showConfirmDialog(parent, panel, 
            "Specify Data Types for Variables", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
        if (result == JOptionPane.OK_OPTION) {
            java.util.List<String> invalidTypes = new java.util.ArrayList<>();
            for (java.util.Map.Entry<String, JComboBox<String>> entry : comboBoxes.entrySet()) {
                String selectedType = entry.getValue().getSelectedItem().toString();
                typeMap.put(entry.getKey(), selectedType);
                
                if (selectedType.equals("string") || selectedType.equals("char")) {
                    invalidTypes.add(entry.getKey() + " (" + selectedType + ")");
                }
            }
            
            if (!invalidTypes.isEmpty()) {
                String errorMessage = " Invalid data types detected!\n\n";
                errorMessage += "Unsupported types:\n";
                for (String invalid : invalidTypes) {
                    errorMessage += "   • " + invalid + "\n";
                }
                errorMessage += "\nOnly 'int' and 'float' are supported.";
                JOptionPane.showMessageDialog(parent, errorMessage, 
                    "Invalid Data Types", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        } else {
            for (String id : filteredIdMap.keySet()) {
                typeMap.put(id, "int");
            }
        }
        return typeMap;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AnalyzerApp::createAndShowGUI);
    }
}

record LexicalAnalysisResult(String outputText, String lexicalForm, Map<String, String> idMap, boolean hasError) {}
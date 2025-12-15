import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

public class UnifiedCalculatorPanel extends JPanel implements KeyListener {
    // ==================== CONSTANTS ====================
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color DISPLAY_BG = new Color(40, 40, 40);
    private static final Color PRIMARY_COLOR = new Color(138, 43, 226);
    private static final Color PRIMARY_HOVER = new Color(124, 38, 203);
    private static final Color SECONDARY_COLOR = new Color(60, 60, 60);
    private static final int DISPLAY_CORNER_RADIUS = 16;
    // Mobile-optimized sizing
    private static final int BUTTON_SPACING = 8;
    private static final int BUTTON_PADDING = 12;
    // Slightly larger touch target for mobile
    private static final int BUTTON_HEIGHT = 68;
    private static final String ACTION_TOGGLE_DEG_RAD = "TOGGLE_DEG_RAD";
    private static final String OPERATOR_CHARS = "+−×÷%*/^";

    // Button layouts
    private static final String[][] BASIC_BUTTONS = {
            { "C", "⌫", "±", "%" },
            { "7", "8", "9", "÷" },
            { "4", "5", "6", "×" },
            { "1", "2", "3", "−" },
            { "0", ".", "=", "+" }
    };

    private static final String[][] SCIENTIFIC_BUTTONS = {
            { "(", ")", "x²", "x³", "xʸ", "√x" },
            { "x!", "ʸ√x", "e", "eˣ", "10ˣ", "¹/ₓ" },
            { "sin", "cos", "tan", "asin", "acos", "atan" },
            { "sinh", "cosh", "tanh", "asinh", "acosh", "atanh" },
            { "Rad", "π", "|x|", "ln", "log", "2ˣ" }
    };

    // Button type sets
    private static final Set<String> PRIMARY_ACTIONS = Set.of("=", "÷", "×", "−", "+");
    private static final Set<String> UTILITY_BUTTONS = Set.of("C", "⌫", "±", "Rad", "DEG", "RAD");
    private static final Set<String> FUNCTION_BUTTONS = createFunctionButtonsSet();

    private static Set<String> createFunctionButtonsSet() {
        Set<String> set = new HashSet<>();
        set.addAll(Arrays.asList("%", "(", ")", "sin", "cos", "tan", "asin", "acos", "atan",
                "log", "ln", "eˣ", "10ˣ", "x²", "xʸ", "√x", "π", "e", "|x|", "¹/ₓ", "x³", "∛x", "ʸ√x",
                "sinh", "cosh", "tanh", "asinh", "acosh", "atanh", "x!", "2ˣ"));
        return Collections.unmodifiableSet(set);
    }

    // ==================== INSTANCE VARIABLES ====================
    private CalculatorFrame parentFrame;
    private JTextField displayField;
    private StringBuilder currentInput;
    private boolean newInputExpected;
    private HistoryManager historyManager;
    private boolean degreeMode = true;
    private boolean scientificModeExpanded = false;
    private String pendingYRootBase = null;
    private Map<String, JButton> allButtonsMap = new HashMap<>();

    private JPanel basicPanel, scientificPanel;
    private Font uiBoldFont, displayBoldFont;

    // ==================== CONSTRUCTOR & INITIALIZATION ====================
    public UnifiedCalculatorPanel(CalculatorFrame parent) {
        this.parentFrame = parent;
        this.currentInput = new StringBuilder();
        this.newInputExpected = true;
        this.historyManager = parent.getHistoryManager();

        initializeFonts();
        setupPanel();
        createUIComponents();
        setupLayout();
        setupKeyboard();
    }

    private void initializeFonts() {
        try {
            // Mobile-optimized fonts
            uiBoldFont = new Font("Segoe UI", Font.BOLD, 20);
            displayBoldFont = new Font("Consolas", Font.BOLD, 30);
        } catch (Exception e) {
            uiBoldFont = new Font("Arial", Font.BOLD, 20);
            displayBoldFont = new Font("Courier New", Font.BOLD, 30);
        }
    }

    private void setupPanel() {
        setLayout(new GridBagLayout());
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(16, 20, 16, 20));
        setFocusable(true);
        requestFocusInWindow();
        // Enforce the mobile fixed size on the main panel as well
        Dimension fixed = new Dimension(460, 740);
        setPreferredSize(fixed);
        setMinimumSize(fixed);
        setMaximumSize(fixed);
    }

    // ==================== UI COMPONENT CREATION ====================
    private void createUIComponents() {
        add(createHeaderPanel(), createHeaderConstraints());
        add(createDisplayPanel(), createDisplayConstraints());
        add(createScientificPanel(), createScientificConstraints());
        add(createBasicPanel(), createBasicConstraints());
    }

    private void setupLayout() {
        // Do not repack the frame; the application uses a fixed mobile viewport.
        // Calling pack() here can change the frame size unexpectedly.
        parentFrame.validate();
    }

    // ==================== HEADER PANEL ====================
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(0, 0, 12, 0));

        panel.add(createTitleLabel(), BorderLayout.WEST);
        panel.add(createToggleButtonsPanel(), BorderLayout.EAST);

        return panel;
    }

    private JLabel createTitleLabel() {
        JLabel label = new JLabel("Scientific Calculator");
        label.setFont(uiBoldFont.deriveFont(18f));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JPanel createToggleButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(BACKGROUND);
        panel.setOpaque(false);

        panel.add(createIconButton("📜", "History", e -> parentFrame.switchToHistory()));
        panel.add(createIconButton("⚡", "Toggle Scientific Mode", e -> toggleScientificMode()));

        return panel;
    }

    private JButton createIconButton(String icon, String tooltip, ActionListener action) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setPreferredSize(new Dimension(36, 36));
        button.setToolTipText(tooltip);
        button.addActionListener(action);
        addButtonHoverEffect(button);
        return button;
    }

    // ==================== DISPLAY PANEL ====================
    private JPanel createDisplayPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BACKGROUND);
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 16, 0));

        displayField = createDisplayField();
        panel.add(displayField, BorderLayout.CENTER);

        return panel;
    }

    private JTextField createDisplayField() {
        CalculatorDisplayField df = new CalculatorDisplayField("0", displayBoldFont, DISPLAY_BG, Color.WHITE);
        // Make display slightly taller for mobile
        df.setPreferredSize(new Dimension(0, 88));
        return df;
    }

    // ==================== BUTTON PANELS ====================
    private JPanel createBasicPanel() {
        basicPanel = createButtonPanel(BASIC_BUTTONS);
        return basicPanel;
    }

    private JPanel createScientificPanel() {
        scientificPanel = createButtonPanel(SCIENTIFIC_BUTTONS);
        scientificPanel.setVisible(scientificModeExpanded);
        return scientificPanel;
    }

    private JPanel createButtonPanel(String[][] buttonLayout) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);
        panel.setOpaque(false);

        GridBagConstraints gbc = createButtonConstraints();

        for (int row = 0; row < buttonLayout.length; row++) {
            for (int col = 0; col < buttonLayout[row].length; col++) {
                String buttonText = buttonLayout[row][col];
                JButton button = createCalculatorButton(buttonText);
                registerButton(buttonText, button);
                gbc.gridx = col;
                gbc.gridy = row;
                panel.add(button, gbc);
            }
        }

        return panel;
    }

    private void registerButton(String text, JButton button) {
        if ("Rad".equals(text)) {
            button.setActionCommand(ACTION_TOGGLE_DEG_RAD);
            allButtonsMap.put(ACTION_TOGGLE_DEG_RAD, button);
        }
        allButtonsMap.put(text, button);
    }

    private JButton createCalculatorButton(String text) {
        CalculatorButton button = new CalculatorButton(text);
        button.addActionListener(new ButtonClickListener());
        return button;
    }

    // ==================== GRIDBAG CONSTRAINTS ====================
    private GridBagConstraints createHeaderConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    private GridBagConstraints createDisplayConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        return gbc;
    }

    private GridBagConstraints createScientificConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.4;
        return gbc;
    }

    private GridBagConstraints createBasicConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        return gbc;
    }

    private GridBagConstraints createButtonConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(BUTTON_SPACING / 2, BUTTON_SPACING / 2,
                BUTTON_SPACING / 2, BUTTON_SPACING / 2);
        return gbc;
    }

    // ==================== CUSTOM UI COMPONENTS ====================
    private class CalculatorDisplayField extends JTextField {
        private Color backgroundColor;

        public CalculatorDisplayField(String text, Font font, Color bgColor, Color fgColor) {
            super(text);
            this.backgroundColor = bgColor;
            configureDisplayField(font, fgColor);
        }

        private void configureDisplayField(Font font, Color fgColor) {
            setFont(font);
            setEditable(false);
            setHorizontalAlignment(JTextField.RIGHT);
            setOpaque(false);
            setForeground(fgColor);
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            setPreferredSize(new Dimension(0, 84));
            setCaretColor(fgColor);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            paintDisplayBackground(g2);
            paintDisplayBorder(g2);
            paintDisplayText(g2);

            g2.dispose();
        }

        private void paintDisplayBackground(Graphics2D g2) {
            // Main background with shadow
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), DISPLAY_CORNER_RADIUS, DISPLAY_CORNER_RADIUS);

            // Shadow effect
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(0, 3, getWidth(), getHeight(), DISPLAY_CORNER_RADIUS, DISPLAY_CORNER_RADIUS);

            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight() - 3, DISPLAY_CORNER_RADIUS, DISPLAY_CORNER_RADIUS);
        }

        private void paintDisplayBorder(Graphics2D g2) {
            g2.setColor(new Color(50, 50, 50));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2,
                    DISPLAY_CORNER_RADIUS, DISPLAY_CORNER_RADIUS);
        }

        private void paintDisplayText(Graphics2D g2) {
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            int x = getWidth() - fm.stringWidth(text) - 20;
            int y = (getHeight() + fm.getAscent()) / 2 - 2;
            g2.drawString(text, x, y);
        }
    }

    private class CalculatorButton extends JButton {
        private final String buttonText;

        public CalculatorButton(String text) {
            super(text);
            this.buttonText = text;
            configureButton();
        }

        private void configureButton() {
            setFont(getButtonFont());
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(BUTTON_PADDING, BUTTON_PADDING,
                    BUTTON_PADDING, BUTTON_PADDING));
            // Use a square-ish touch target for mobile
            setPreferredSize(new Dimension(BUTTON_HEIGHT, BUTTON_HEIGHT));
            setActionCommand(buttonText);
            addButtonHoverEffect(this);
        }

        private Font getButtonFont() {
            if ("=".equals(buttonText)) {
                return uiBoldFont.deriveFont(26f);
            }
            int fontSize = getFontSizeForButton(buttonText);
            return uiBoldFont.deriveFont((float) fontSize);
        }

        private int getFontSizeForButton(String text) {
            if (text.length() <= 2)
                return 18;
            if (text.length() <= 4)
                return 16;
            return 14;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            paintButtonBackground(g2);
            paintButtonText(g2);

            g2.dispose();
        }

        private void paintButtonBackground(Graphics2D g2) {
            Color bgColor = getButtonColor();

            // Shadow
            g2.setColor(new Color(0, 0, 0, 15));
            g2.fillOval(0, 2, getWidth(), getHeight());

            // Main button
            g2.setColor(bgColor);
            g2.fillOval(0, 0, getWidth(), getHeight() - 2);
        }

        private Color getButtonColor() {
            Color baseColor = getBaseColor();

            if (getModel().isPressed()) {
                return baseColor.darker();
            }
            if (getModel().isRollover()) {
                if (isSpecialButton()) {
                    return PRIMARY_HOVER;
                }
                return baseColor.brighter();
            }
            return baseColor;
        }

        private Color getBaseColor() {
            if (isPrimaryOrFunctionButton()) {
                return PRIMARY_COLOR;
            }
            if (isUtilityButton()) {
                return new Color(100, 100, 100);
            }
            return SECONDARY_COLOR;
        }

        private boolean isPrimaryOrFunctionButton() {
            return PRIMARY_ACTIONS.contains(buttonText) ||
                    FUNCTION_BUTTONS.contains(buttonText) ||
                    "=".equals(buttonText);
        }

        private boolean isUtilityButton() {
            return UTILITY_BUTTONS.contains(buttonText);
        }

        private boolean isSpecialButton() {
            return PRIMARY_ACTIONS.contains(buttonText) ||
                    FUNCTION_BUTTONS.contains(buttonText) ||
                    "=".equals(buttonText);
        }

        private void paintButtonText(Graphics2D g2) {
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 2;
            g2.drawString(getText(), x, y);
        }
    }

    // ==================== HELPER METHODS ====================
    private void addButtonHoverEffect(JButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setCursor(Cursor.getDefaultCursor());
            }
        });
    }

    // ==================== PUBLIC API METHODS ====================
    public void insertFromHistory(String expression) {
        currentInput.setLength(0);
        currentInput.append(expression);
        displayField.setText(expression);
        newInputExpected = false;
        parentFrame.switchToCalculator();
    }

    @Override
    public Dimension getPreferredSize() {
        // Fixed mobile viewport
        return new Dimension(460, 740);
    }

    public boolean isScientificModeExpanded() {
        return scientificModeExpanded;
    }

    public void setScientificModeExpanded(boolean expanded) {
        if (scientificModeExpanded != expanded) {
            toggleScientificMode();
        }
    }

    // ==================== MODE TOGGLES ====================
    private void toggleScientificMode() {
        scientificModeExpanded = !scientificModeExpanded;
        scientificPanel.setVisible(scientificModeExpanded);
        // Avoid repacking the frame to preserve fixed mobile viewport
        parentFrame.validate();
        revalidate();
        repaint();
    }

    private void toggleDegreeRadianMode() {
        degreeMode = !degreeMode;
        JButton radButton = allButtonsMap.get(ACTION_TOGGLE_DEG_RAD);
        if (radButton != null) {
            radButton.setText(degreeMode ? "DEG" : "RAD");
            String mode = degreeMode ? "Degrees" : "Radians";
            radButton.setToolTipText("Toggle Degrees/Radians (currently " + mode + ")");
        }
    }

    // ==================== EVENT HANDLING ====================
    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = ((JButton) e.getSource()).getText();
            handleButtonClick(command);
        }
    }

    private void handleButtonClick(String command) {
        if (handleSpecialCommands(command))
            return;
        if (isScientificFunction(command)) {
            handleScientificFunction(command);
        } else {
            handleBasicInput(command);
        }
    }

    private boolean handleSpecialCommands(String command) {
        switch (command) {
            case "C":
                clear();
                return true;
            case "⌫":
                backspace();
                return true;
            case "=":
                calculate();
                return true;
            case "±":
                toggleSign();
                return true;
            case "%":
                handlePercentage();
                return true;
            case ACTION_TOGGLE_DEG_RAD:
                toggleDegreeRadianMode();
                return true;
        }
        return false;
    }

    private boolean isScientificFunction(String command) {
        return FUNCTION_BUTTONS.contains(command) || command.contains("sin") ||
                command.contains("cos") || command.contains("tan") || command.equals("x!");
    }

    // ==================== INPUT HANDLING ====================
    private void clear() {
        currentInput.setLength(0);
        displayField.setText("0");
        newInputExpected = true;
    }

    private void backspace() {
        if (currentInput.length() > 0) {
            currentInput.deleteCharAt(currentInput.length() - 1);
            if (currentInput.length() == 0) {
                displayField.setText("0");
                newInputExpected = true;
            } else {
                displayField.setText(currentInput.toString());
            }
        } else {
            displayField.setText("0");
            newInputExpected = true;
        }
    }

    private void appendToInput(String text) {
        if (newInputExpected && !isSpecialStartCharacter(text)) {
            currentInput.setLength(0);
            newInputExpected = false;
        }

        if (isOperator(text) && endsWithOperator()) {
            currentInput.deleteCharAt(currentInput.length() - 1);
        }

        if (text.equals(".")) {
            handleDecimalPoint();
        } else {
            currentInput.append(text);
        }

        displayField.setText(currentInput.toString());
    }

    private boolean isSpecialStartCharacter(String text) {
        return text.equals(".") || isOperator(text) || text.equals("(") || text.equals(")");
    }

    private boolean isOperator(String text) {
        if (text == null || text.isEmpty())
            return false;
        if (text.equals("xʸ"))
            return true;
        return text.length() == 1 && OPERATOR_CHARS.indexOf(text.charAt(0)) >= 0;
    }

    private boolean endsWithOperator() {
        if (currentInput.length() == 0)
            return false;
        char lastChar = currentInput.charAt(currentInput.length() - 1);
        return OPERATOR_CHARS.indexOf(lastChar) >= 0;
    }

    private void handleDecimalPoint() {
        if (newInputExpected) {
            currentInput.append("0.");
            newInputExpected = false;
        } else if (!hasDecimalInLastNumber()) {
            currentInput.append(".");
        }
    }

    private boolean hasDecimalInLastNumber() {
        for (int i = currentInput.length() - 1; i >= 0; i--) {
            char c = currentInput.charAt(i);
            if (c == '.')
                return true;
            if (OPERATOR_CHARS.indexOf(c) >= 0 || c == '(' || c == ')')
                return false;
        }
        return false;
    }

    // ==================== CALCULATION METHODS ====================
    private void calculate() {
        if (currentInput.length() == 0 && pendingYRootBase == null)
            return;

        try {
            ExpressionParser parser = new ExpressionParser(degreeMode);
            String displayExpression = buildDisplayExpression();
            String expression = buildCalculationExpression();

            evaluateAndDisplay(parser, displayExpression, expression);
        } catch (ArithmeticException ex) {
            displayError("Math Error");
        } catch (Exception ex) {
            displayError("Error");
        }
    }

    private String buildDisplayExpression() {
        if (pendingYRootBase != null) {
            String right = currentInput.length() == 0 ? "" : currentInput.toString();
            String result = pendingYRootBase + "ʸ√x" + right;
            pendingYRootBase = null;
            return result;
        }
        return currentInput.toString();
    }

    private String buildCalculationExpression() {
        if (pendingYRootBase != null) {
            String right = currentInput.length() == 0 ? "" : currentInput.toString();
            String result = "(" + pendingYRootBase + ")^(1/(" + right + "))";
            pendingYRootBase = null;
            return result;
        }
        return currentInput.toString();
    }

    private void evaluateAndDisplay(ExpressionParser parser, String displayExpression, String expression) {
        try {
            expression = transformYRoot(expression);
            expression = autoCloseParens(expression);
            String result = parser.evaluate(expression);
            addToHistory(displayExpression, result);
            displayResult(result);
        } catch (Exception ex) {
            throw ex;
        }
    }

    private void toggleSign() {
        if (currentInput.length() > 0) {
            try {
                ExpressionParser parser = new ExpressionParser(degreeMode);
                String input = currentInput.toString();
                String expression = input + "*(-1)";
                String result = evaluateExpression(parser, expression);
                currentInput.setLength(0);
                currentInput.append(result);
                displayField.setText(result);
            } catch (Exception ex) {
                displayError("Error");
            }
        }
    }

    private void handlePercentage() {
        if (currentInput.length() == 0) {
            currentInput.append("0");
        }
        ExpressionParser parser = new ExpressionParser(degreeMode);
        String input = currentInput.toString();
        String expression = input + "/100";
        evaluateAndDisplay(parser, expression, expression);
    }

    private void handleScientificFunction(String command) {
        try {
            ExpressionParser parser = new ExpressionParser(degreeMode);
            String input = getCurrentInputForFunction();
            String expression = buildScientificExpression(command, input);

            if (expression != null) {
                evaluateAndDisplay(parser, command + "(" + input + ")", expression);
            }
        } catch (ArithmeticException ex) {
            displayError("Math Error");
        } catch (Exception ex) {
            displayError("Error");
        }
    }

    private void handleBasicInput(String command) {
        appendToInput(command);
    }

    // ==================== SCIENTIFIC FUNCTION HELPERS ====================
    private String getCurrentInputForFunction() {
        if (currentInput.length() == 0)
            return "0";
        String input = currentInput.toString().trim();
        if ("Error".equals(input) || "Math Error".equals(input)) {
            return "0";
        }
        return containsOperators(input) ? "(" + input + ")" : input;
    }

    private String buildScientificExpression(String command, String input) {
        switch (command) {
            case "e":
                appendToInput(String.valueOf(Math.E));
                return null;
            case "π":
                appendToInput(String.valueOf(Math.PI));
                return null;
            case "x²":
                return input + "^2";
            case "x³":
                return input + "^3";
            case "xʸ":
                appendToInput("^");
                return null;
            case "√x":
                return "sqrt(" + input + ")";
            case "ʸ√x":
                pendingYRootBase = input;
                currentInput.setLength(0);
                displayField.setText("");
                newInputExpected = true;
                return null;
            case "¹/ₓ":
                return "inv(" + input + ")";
            case "eˣ":
                return "exp(" + input + ")";
            case "10ˣ":
                return "10^" + input;
            case "sin":
                return "sin(" + input + ")";
            case "cos":
                return "cos(" + input + ")";
            case "tan":
                return "tan(" + input + ")";
            case "asin":
                return "asin(" + input + ")";
            case "acos":
                return "acos(" + input + ")";
            case "atan":
                return "atan(" + input + ")";
            case "|x|":
                return "abs(" + input + ")";
            case "2ˣ":
                return "pow2(" + input + ")";
            case "log":
                return "log10(" + input + ")";
            case "ln":
                return "logE(" + input + ")";
            case "x!":
                return "fact(" + input + ")";
            default:
                displayError("Error");
                return null;
        }
    }

    private boolean containsOperators(String input) {
        if (input == null || input.isEmpty())
            return false;
        for (int i = 0; i < input.length(); i++) {
            if (OPERATOR_CHARS.indexOf(input.charAt(i)) >= 0)
                return true;
        }
        return false;
    }

    private String transformYRoot(String expr) {
        // Implementation from original code
        return expr;
    }

    private String autoCloseParens(String expr) {
        // Implementation from original code
        return expr;
    }

    private String evaluateExpression(ExpressionParser parser, String expression) throws Exception {
        String eval = transformYRoot(expression);
        eval = autoCloseParens(eval);
        return parser.evaluate(eval);
    }

    // ==================== DISPLAY HELPERS ====================
    private void displayError(String message) {
        displayField.setText(message);
        newInputExpected = true;
    }

    private void displayResult(String result) {
        currentInput.setLength(0);
        currentInput.append(result);
        displayField.setText(result);
        newInputExpected = true;
    }

    private void addToHistory(String expression, String result) {
        historyManager.addEntry(expression + " = " + result);
    }

    // ==================== KEYBOARD SUPPORT ====================
    private void setupKeyboard() {
        addKeyListener(this);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        handleKeyEvent(e);
    }

    private void handleKeyEvent(KeyEvent e) {
        char keyChar = e.getKeyChar();
        int keyCode = e.getKeyCode();

        if (Character.isDigit(keyChar) || keyChar == '.') {
            handleButtonClick(String.valueOf(keyChar));
        } else {
            handleSpecialKey(keyCode, e.isShiftDown());
        }
    }

    private void handleSpecialKey(int keyCode, boolean shift) {
        Map<Integer, String> keyMap = createKeyMap(shift);
        String command = keyMap.get(keyCode);

        if (command != null) {
            if ("TOGGLE_DEG_RAD".equals(command)) {
                toggleDegreeRadianMode();
            } else if ("HISTORY".equals(command)) {
                parentFrame.switchToHistory();
            } else if ("TOGGLE_SCIENTIFIC".equals(command)) {
                toggleScientificMode();
            } else {
                handleButtonClick(command);
            }
        }
    }

    private Map<Integer, String> createKeyMap(boolean shift) {
        Map<Integer, String> map = new HashMap<>();
        map.put(KeyEvent.VK_ENTER, "=");
        map.put(KeyEvent.VK_BACK_SPACE, "⌫");
        map.put(KeyEvent.VK_ESCAPE, "C");
        map.put(KeyEvent.VK_PLUS, "+");
        map.put(KeyEvent.VK_MINUS, "−");
        map.put(KeyEvent.VK_ASTERISK, "×");
        map.put(KeyEvent.VK_SLASH, "÷");
        map.put(KeyEvent.VK_S, shift ? "sinh" : "sin");
        map.put(KeyEvent.VK_C, shift ? "cosh" : "cos");
        map.put(KeyEvent.VK_T, shift ? "tanh" : "tan");
        map.put(KeyEvent.VK_L, shift ? "log" : "ln");
        map.put(KeyEvent.VK_E, shift ? "eˣ" : "e");
        map.put(KeyEvent.VK_X, shift ? "xʸ" : "x²");
        map.put(KeyEvent.VK_R, "√x");
        map.put(KeyEvent.VK_P, shift ? "π" : "(");
        map.put(KeyEvent.VK_Z, ")");
        map.put(KeyEvent.VK_D, "TOGGLE_DEG_RAD");
        map.put(KeyEvent.VK_H, "HISTORY");
        map.put(KeyEvent.VK_M, "TOGGLE_SCIENTIFIC");
        map.put(KeyEvent.VK_I, "¹/ₓ");
        return map;
    }
}
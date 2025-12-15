import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class HistoryPanel extends JPanel {
    private CalculatorFrame parentFrame;
    private HistoryManager historyManager;
    private JList<String> historyList;
    private DefaultListModel<String> listModel;

    // Constants
    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color PRIMARY_COLOR = new Color(138, 43, 226);
    private static final Color RED = new Color(220, 53, 69);
    private static final Color GREEN = new Color(40, 167, 69);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LIST_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 16);

    public HistoryPanel(CalculatorFrame parent) {
        this.parentFrame = parent;
        this.historyManager = parent.getHistoryManager();

        setupPanel();
        createUI();
    }

    private void setupPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));
    }

    private void createUI() {
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createHistoryScrollPane(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JLabel title = createLabel("Calculation History", TITLE_FONT, Color.WHITE);
        JButton backButton = createButton("← Back to Calculator", PRIMARY_COLOR,
                e -> parentFrame.switchToCalculator());

        panel.add(title, BorderLayout.WEST);
        panel.add(backButton, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane createHistoryScrollPane() {
        listModel = new DefaultListModel<>();
        refreshHistoryList();

        historyList = new JList<>(listModel);
        styleHistoryList(historyList);
        setupListListeners(historyList);

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        return scrollPane;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(BACKGROUND);

        panel.add(createButton("Clear History", RED, e -> handleClearHistory()));
        panel.add(createButton("Insert Selected", GREEN, e -> handleInsertSelected()));

        return panel;
    }

    // Component creation helpers
    private JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    private JButton createButton(String text, Color color, ActionListener action) {
        JButton button = new CalculatorButton(text, color, BUTTON_FONT);
        button.addActionListener(action);
        return button;
    }

    private void styleHistoryList(JList<String> list) {
        list.setBackground(new Color(40, 40, 40));
        list.setForeground(Color.WHITE);
        list.setFont(LIST_FONT);
        list.setSelectionBackground(PRIMARY_COLOR);
        list.setSelectionForeground(Color.WHITE);
        list.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
    }

    private void setupListListeners(JList<String> list) {
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleDoubleClick(e.getPoint());
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                list.setCursor(Cursor.getDefaultCursor());
            }
        });
    }

    // Event handlers
    private void handleDoubleClick(Point point) {
        int index = historyList.locationToIndex(point);
        if (index >= 0) {
            insertEntryAtIndex(index);
        }
    }

    private void handleClearHistory() {
        if (confirmClear()) {
            historyManager.clearHistory();
            refreshHistoryList();
        }
    }

    private void handleInsertSelected() {
        String selected = historyList.getSelectedValue();
        if (selected != null) {
            insertSelectedEntry(selected);
        } else {
            showWarning("Please select an entry first", "No Selection");
        }
    }

    private boolean confirmClear() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all history?",
                "Clear History",
                JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }

    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void insertEntryAtIndex(int index) {
        extractAndInsertExpression(listModel.getElementAt(index));
    }

    private void insertSelectedEntry(String entry) {
        extractAndInsertExpression(entry);
    }

    private void extractAndInsertExpression(String entry) {
        int equalsIndex = entry.indexOf(" = ");
        if (equalsIndex != -1) {
            String expression = entry.substring(0, equalsIndex);
            parentFrame.getUnifiedCalculatorPanel().insertFromHistory(expression);
        }
    }

    // Public API
    public void refreshHistory() {
        refreshHistoryList();
    }

    private void refreshHistoryList() {
        listModel.clear();
        List<String> history = historyManager.getHistory();
        if (history.isEmpty()) {
            listModel.addElement("No history yet. Calculations will appear here.");
        } else {
            history.forEach(listModel::addElement);
        }
    }

    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    @Override
    public Dimension getPreferredSize() {
        // Match the mobile fixed viewport
        return new Dimension(460, 740);
    }

    // Custom Button Class
    private static class CalculatorButton extends JButton {
        private final Color color;

        public CalculatorButton(String text, Color color, Font font) {
            super(text);
            this.color = color;
            configureButton(font);
        }

        private void configureButton(Font font) {
            setFont(font);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            setPreferredSize(new Dimension(160, 52));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setCursor(Cursor.getDefaultCursor());
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color currentColor = getModel().isPressed() ? color.darker()
                    : getModel().isRollover() ? color.brighter() : color;

            g2.setColor(currentColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 2;
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }
}
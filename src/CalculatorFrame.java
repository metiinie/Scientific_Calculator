import javax.swing.*;
import java.awt.*;
// Removed unused ComponentListener imports; component resizing handled in panel toggle

public class CalculatorFrame extends JFrame {
    private JPanel mainPanel;
    private UnifiedCalculatorPanel unifiedCalculatorPanel;
    private HistoryPanel historyPanel;
    private HistoryManager historyManager;
    private CardLayout cardLayout;

    // Unused sizing constants removed; UnifiedCalculatorPanel now provides
    // preferred size

    public CalculatorFrame() {
        setTitle("Scientific Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        historyManager = new HistoryManager();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        unifiedCalculatorPanel = new UnifiedCalculatorPanel(this);
        historyPanel = new HistoryPanel(this);

        mainPanel.add(unifiedCalculatorPanel, "CALCULATOR");
        mainPanel.add(historyPanel, "HISTORY");

        add(mainPanel);

        Dimension mobileSize = new Dimension(460, 740);
        setPreferredSize(mobileSize);
        setMinimumSize(mobileSize);
        setMaximumSize(mobileSize);
        pack();
        setSize(mobileSize);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void switchToCalculator() {
        cardLayout.show(mainPanel, "CALCULATOR");
    }

    public void switchToHistory() {
        historyPanel.refreshHistory();
        cardLayout.show(mainPanel, "HISTORY");
    }

    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    public UnifiedCalculatorPanel getUnifiedCalculatorPanel() {
        return unifiedCalculatorPanel;
    }
}
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {
    private List<String> history;
    private static final int MAX_HISTORY = 100;

    public HistoryManager() {
        history = new ArrayList<>();
    }

    public void addEntry(String entry) {
        history.add(0, entry); // Add to beginning for newest first
        if (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1); // Remove oldest
        }
    }

    public List<String> getHistory() {
        return new ArrayList<>(history); // Return copy
    }

    public void clearHistory() {
        history.clear();
    }

    public String getEntry(int index) {
        if (index >= 0 && index < history.size()) {
            return history.get(index);
        }
        return null;
    }

    public int getHistorySize() {
        return history.size();
    }
}
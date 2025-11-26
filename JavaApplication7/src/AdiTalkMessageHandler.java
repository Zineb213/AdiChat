import java.util.*;

public class AdiTalkMessageHandler {
    private final Map<String, List<String>> history = new HashMap<>();
    private final Set<String> unreadTargets = new HashSet<>();
    
    public void addToHistory(String target, String msg) {
        history.computeIfAbsent(target, k -> new ArrayList<>()).add(msg);
    }
    
    public List<String> getHistory(String target) {
        return history.getOrDefault(target, new ArrayList<>());
    }
    
    public void clearHistory(String target) {
        history.remove(target);
    }
    
    public void markAsRead(String target) {
        unreadTargets.remove(target);
    }
    
    public void markAsUnread(String target) {
        unreadTargets.add(target);
    }
    
    public boolean isUnread(String target) {
        return unreadTargets.contains(target);
    }
    
    public String formatMessage(String msg) {
        if (msg.startsWith("Moi")) return "→ " + msg;
        return "← " + msg;
    }
    
    public String detectSource(String msg) {
        if (msg.startsWith("[")) {
            int end = msg.indexOf("]");
            if (end > 1) return "Groupe:" + msg.substring(1, end);
        } else if (msg.startsWith("[Broadcast]")) return "Broadcast";
        else if (msg.startsWith("[Multicast]")) {
            return "Multicast";
        }
        else if (msg.contains(":")) return msg.split(":")[0];
        return "Inconnu";
    }
}


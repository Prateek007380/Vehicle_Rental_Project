package com.vehiclerental;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory notification inbox used by the CLI to record and read per-user messages.
 */
final class ConsoleNotificationObserver implements NotificationInbox {
    private final Map<String, List<String>> inbox = new HashMap<>();

    @Override public void notify(String id, String message) {
        Contracts.text(id, "User ID");
        Contracts.text(message, "Message");
        inbox.computeIfAbsent(id, key -> new ArrayList<>()).add(message);
    }

    @Override public List<String> messages(String id) {
        return List.copyOf(inbox.getOrDefault(Contracts.text(id, "User ID"), List.of()));
    }
}

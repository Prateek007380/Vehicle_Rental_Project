package com.vehiclerental;

import java.util.List;

/**
 * Extension of {@link NotificationObserver} that retains per-user notification messages.
 */
interface NotificationInbox extends NotificationObserver {
    List<String> messages(String userId);
}

package com.vehiclerental;

import java.util.List;

interface NotificationInbox extends NotificationObserver {
    List<String> messages(String userId);
}

package com.vehiclerental;

/**
 * Observer interface notified when a user-facing event occurs.
 */
interface NotificationObserver { void notify(String userId,String message); }

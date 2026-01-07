package com.labwork1.notification;

/**
 * Observer interface for notifications (Observer Pattern).
 * Different implementations can provide different notification methods
 * (console, email, SMS, etc.).
 */
public interface NotificationObserver {
    /**
     * Sends a notification message to the observer.
     *
     * @param message Notification message
     */
    void notify(String message);

    /**
     * Gets the notification method name.
     *
     * @return Notification method identifier (e.g., "CONSOLE", "EMAIL", "SMS")
     */
    String getNotificationMethod();
}


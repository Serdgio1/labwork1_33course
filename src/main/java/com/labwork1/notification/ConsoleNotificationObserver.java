package com.labwork1.notification;

/**
 * Console notification observer implementation.
 * Prints notifications to the console output.
 */
public class ConsoleNotificationObserver implements NotificationObserver {
    private final String clientId;

    /**
     * Creates a console notification observer for a specific client.
     *
     * @param clientId Client identifier to include in notifications
     */
    public ConsoleNotificationObserver(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public void notify(String message) {
        System.out.println("[NOTIFICATION for Client " + clientId + "]: " + message);
    }

    @Override
    public String getNotificationMethod() {
        return "CONSOLE";
    }
}


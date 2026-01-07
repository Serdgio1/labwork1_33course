package com.labwork1;

import com.labwork1.cli.ConsoleApp;
import com.labwork1.factory.AccountFactoryInitializer;

/**
 * Main entry point for the Banking System application.
 * Initializes account factories and starts the console interface.
 */
public class Main {
    /**
     * Private constructor to prevent instantiation.
     * This class contains only the main method.
     */
    private Main() {
    }

    /**
     * Main method that initializes the application and starts the console interface.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        AccountFactoryInitializer.initialize();
        ConsoleApp app = new ConsoleApp();
        app.run();
    }
}

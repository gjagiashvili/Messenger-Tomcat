package com.messenger;

public class MessageValidator {
    private static MessageValidator instance;

    private MessageValidator() {}

    public static synchronized MessageValidator getInstance() {
        if (instance == null) {
            instance = new MessageValidator();
        }
        return instance;
    }

    public boolean isValid(String message) {
        return message != null && !message.trim().isEmpty();
    }
}
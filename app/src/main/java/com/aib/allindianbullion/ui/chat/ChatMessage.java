package com.aib.allindianbullion.ui.chat;

public class ChatMessage {
    public enum Type { USER, BOT, TYPING }

    public final String text;
    public final Type type;
    public final long timestamp;

    public ChatMessage(String text, Type type) {
        this.text = text;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }
}

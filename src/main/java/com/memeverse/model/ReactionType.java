package com.memeverse.model;

public enum ReactionType {
    FIRE, SKULL, LAUGH, CAP;

    public static ReactionType fromString(String value) {
        return ReactionType.valueOf(value.toUpperCase());
    }

    public String emoji() {
        return switch (this) {
            case FIRE -> "🔥";
            case SKULL -> "💀";
            case LAUGH -> "😂";
            case CAP -> "🧢";
        };
    }
}

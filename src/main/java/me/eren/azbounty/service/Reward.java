package me.eren.azbounty.service;

import java.util.Locale;

public record Reward(Type type, double amount, String item) {

    public enum Type {
        DIAMONDS("diamonds"), HEARTS("hearts"), MONEY("money"), CUSTOM_ITEM("custom");

        public final String key;

        Type(String key) {
            this.key = key;
        }
    }

    public static Type fromKey(String key) {
        if (key == null) {
            return Type.DIAMONDS;
        }
        return switch (key.trim().toLowerCase(Locale.ROOT)) {
            case "hearts", "hp" -> Type.HEARTS;
            case "money" -> Type.MONEY;
            case "custom", "custom_item", "item" -> Type.CUSTOM_ITEM;
            default -> Type.DIAMONDS;
        };
    }
}

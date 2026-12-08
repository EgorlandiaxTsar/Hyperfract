package com.egorgoncharov.hyperfract.util;

import java.util.*;
import java.util.stream.Collectors;

import static org.lwjgl.glfw.GLFW.*;

public record KeyCombination(int key, int requiredMods) {
    private static final Map<String, Integer> KEY_ALIASES = new HashMap<>() {{
        put("SPACE", GLFW_KEY_SPACE);
        put("ESC", GLFW_KEY_ESCAPE);
        put("ESCAPE", GLFW_KEY_ESCAPE);
        put("ENTER", GLFW_KEY_ENTER);
        put("TAB", GLFW_KEY_TAB);
        put("BACKSPACE", GLFW_KEY_BACKSPACE);
        put("SHIFT", GLFW_KEY_LEFT_SHIFT);
        put("CTRL", GLFW_KEY_LEFT_CONTROL);
        put("ALT", GLFW_KEY_LEFT_ALT);
        put("UP", GLFW_KEY_UP);
        put("DOWN", GLFW_KEY_DOWN);
        put("LEFT", GLFW_KEY_LEFT);
        put("RIGHT", GLFW_KEY_RIGHT);
    }};
    private static final Map<Integer, String> CODE_TO_ALIAS;

    static {
        Set<Integer> seenValues = new HashSet<>();
        CODE_TO_ALIAS = KEY_ALIASES.entrySet()
                .stream()
                .filter(entry -> seenValues.add(entry.getValue()))
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    public static KeyCombination parse(String combo) {
        String[] parts = combo.trim().split("\\+");
        int mods = 0;
        int mainKey = GLFW_KEY_UNKNOWN;
        for (int i = 0; i < parts.length; i++) {
            String token = parts[i].trim().toUpperCase(Locale.ROOT);
            int modFlag = resolveModifierFlag(token);
            if (modFlag != 0) {
                mods |= modFlag;
            } else if (i == parts.length - 1) {
                mainKey = resolveKeyCode(token);
            } else {
                throw new IllegalArgumentException("Unknown modifier in key combination: " + token);
            }
        }
        return new KeyCombination(mainKey, mods);
    }

    private static int resolveModifierFlag(String token) {
        return switch (token) {
            case "SHIFT" -> GLFW_MOD_SHIFT;
            case "CTRL", "CONTROL" -> GLFW_MOD_CONTROL;
            case "ALT", "OPTION" -> GLFW_MOD_ALT;
            case "SUPER", "CMD", "WIN" -> GLFW_MOD_SUPER;
            default -> 0;
        };
    }

    private static int resolveKeyCode(String token) {
        try {
            if (KEY_ALIASES.containsKey(token)) return KEY_ALIASES.get(token);
            if (token.length() == 1) {
                char c = token.charAt(0);
                if (c >= 'A' && c <= 'Z') return GLFW_KEY_A + (c - 'A');
                if (c >= '0' && c <= '9') return GLFW_KEY_0 + (c - '0');
            }
            if (token.startsWith("F") && token.length() <= 3) {
                int fNum = Integer.parseInt(token.substring(1));
                if (fNum >= 1 && fNum <= 25) return GLFW_KEY_F1 + (fNum - 1);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Unsupported GLFW key token: " + token, e);
        }
        throw new IllegalArgumentException("Unsupported GLFW key token: " + token);
    }

    private static String resolveKeyName(int keyCode) {
        if (CODE_TO_ALIAS.containsKey(keyCode)) return CODE_TO_ALIAS.get(keyCode);
        if (keyCode >= GLFW_KEY_A && keyCode <= GLFW_KEY_Z) return String.valueOf((char) ('A' + (keyCode - GLFW_KEY_A)));
        if (keyCode >= GLFW_KEY_0 && keyCode <= GLFW_KEY_9) return String.valueOf((char) ('0' + (keyCode - GLFW_KEY_0)));
        if (keyCode >= GLFW_KEY_F1 && keyCode <= GLFW_KEY_F25) return "F" + (1 + (keyCode - GLFW_KEY_F1));
        throw new IllegalArgumentException("Unsupported GLFW key code: " + keyCode);
    }

    public boolean matches(int pressedKey, int activeMods) {
        int cleanMods = activeMods & (GLFW_MOD_SHIFT | GLFW_MOD_CONTROL | GLFW_MOD_ALT | GLFW_MOD_SUPER);
        return this.key == pressedKey && this.requiredMods == cleanMods;
    }

    public boolean isDown(BitSet pressedKeys) {
        if (key != GLFW_KEY_UNKNOWN) {
            if (key < 0 || key >= 512 || !pressedKeys.get(key)) return false;
        }
        boolean shiftDown = pressedKeys.get(GLFW_KEY_LEFT_SHIFT) || pressedKeys.get(GLFW_KEY_RIGHT_SHIFT);
        boolean ctrlDown = pressedKeys.get(GLFW_KEY_LEFT_CONTROL) || pressedKeys.get(GLFW_KEY_RIGHT_CONTROL);
        boolean altDown = pressedKeys.get(GLFW_KEY_LEFT_ALT) || pressedKeys.get(GLFW_KEY_RIGHT_ALT);
        boolean superDown = pressedKeys.get(GLFW_KEY_LEFT_SUPER) || pressedKeys.get(GLFW_KEY_RIGHT_SUPER);
        return ((requiredMods & GLFW_MOD_SHIFT) != 0) == shiftDown
                && ((requiredMods & GLFW_MOD_CONTROL) != 0) == ctrlDown
                && ((requiredMods & GLFW_MOD_ALT) != 0) == altDown
                && ((requiredMods & GLFW_MOD_SUPER) != 0) == superDown;
    }

    @SuppressWarnings("NullableProblems")
    @Override
    public String toString() {
        StringJoiner joiner = new StringJoiner("+");
        if ((requiredMods & GLFW_MOD_CONTROL) != 0) joiner.add("CTRL");
        if ((requiredMods & GLFW_MOD_SHIFT) != 0) joiner.add("SHIFT");
        if ((requiredMods & GLFW_MOD_ALT) != 0) joiner.add("ALT");
        if ((requiredMods & GLFW_MOD_SUPER) != 0) joiner.add("SUPER");
        joiner.add(resolveKeyName(key));
        return joiner.toString();
    }
}

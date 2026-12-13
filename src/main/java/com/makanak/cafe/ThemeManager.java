package com.makanak.cafe;

public class ThemeManager {

    public static final String BRAND_PRIMARY = "#79543C";
    public static final String BRAND_DARK = "#5A3D2B";
    public static final String BRAND_ACCENT = "#A67B5B";

    private boolean darkMode = false;

    public boolean isDarkMode() {
        return darkMode;
    }

    public void toggleTheme() {
        darkMode = !darkMode;
    }

    public String appBackground() {
        return darkMode ? "#16110E" : "#FAF5F0";
    }

    public String headerBackground() {
        return darkMode ? "#1E1713" : "#FFFFFF";
    }

    public String sidebarBackground() {
        return darkMode ? "#1C1511" : "#3B281E";
    }

    public String sidebarGroupLabel() {
        return darkMode ? "#8E7A6E" : "#B8A396";
    }

    public String activeNavBackground() {
        return darkMode ? "#6E4C36" : "#79543C";
    }

    public String cardBackground() {
        return darkMode ? "#231B16" : "#FFFFFF";
    }

    public String inputBackground() {
        return darkMode ? "#2A211B" : "#F5F2EF";
    }

    public String badgeBackground() {
        return darkMode ? "#332821" : "#EFE9E3";
    }

    public String textPrimary() {
        return darkMode ? "#F5EFEA" : "#241913";
    }

    public String textMuted() {
        return darkMode ? "#A8978C" : "#7A685E";
    }

    public String borderColor() {
        return darkMode ? "#362A22" : "#EAE2DA";
    }
}
package com.drivelogix.ui.components;

import java.awt.Color;
import java.awt.Font;

/** Centralised visual constants for a consistent look across the app. */
public final class Theme {

    private Theme() {}

    // Palette
    public static final Color BG = new Color(0x0F1729);
    public static final Color SURFACE = new Color(0x1B2540);
    public static final Color SURFACE_ALT = new Color(0x243155);
    public static final Color BORDER = new Color(0x2F3F70);
    public static final Color TEXT = new Color(0xE8ECF7);
    public static final Color TEXT_MUTED = new Color(0x9AA6C7);
    public static final Color ACCENT = new Color(0x4F8CFF);
    public static final Color ACCENT_HOVER = new Color(0x6BA0FF);
    public static final Color SUCCESS = new Color(0x46C387);
    public static final Color DANGER = new Color(0xE5575C);

    // Fonts
    public static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font FONT_BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    // Layout
    public static final int PAD = 12;
    public static final int RADIUS = 14;
    public static final int CARD_WIDTH = 280;
    public static final int CARD_HEIGHT = 320;
}

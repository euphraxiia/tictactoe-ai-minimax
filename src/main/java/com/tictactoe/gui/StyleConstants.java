package com.tictactoe.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

// centralised style constants for the entire UI
// uses a pastel pink and white colour palette throughout 
public final class StyleConstants {

    private StyleConstants() {}

    // colour palette — pastel pinks and whites
    public static final Color BACKGROUND = new Color(255, 240, 245);       // lavender blush
    public static final Color PANEL_BG = new Color(255, 255, 255);         // white
    public static final Color PRIMARY_PINK = new Color(255, 182, 193);     // light pink
    public static final Color HOVER_PINK = new Color(255, 154, 175);       // deeper pink for hover
    public static final Color ACCENT_PINK = new Color(255, 228, 225);      // misty rose
    public static final Color CREAM = new Color(255, 250, 240);            // floral white
    public static final Color CELL_BG = new Color(255, 247, 250);          // very soft pink-white
    public static final Color CELL_HOVER = new Color(255, 228, 235);       // light pink hover
    public static final Color BORDER_PINK = new Color(240, 208, 216);      // subtle pink border
    public static final Color WIN_HIGHLIGHT = new Color(255, 209, 220);    // bright highlight
    public static final Color DISABLED_PINK = new Color(232, 213, 218);    // muted pink

    // text colours
    public static final Color TEXT_DARK = new Color(92, 61, 78);           // dark muted maroon
    public static final Color TEXT_MEDIUM = new Color(122, 85, 104);       // medium pink-brown
    public static final Color TEXT_LIGHT = new Color(170, 140, 155);       // light muted pink
    public static final Color TEXT_WHITE = new Color(255, 255, 255);       // white text

    // mark colours — two distinguishable shades of rose
    public static final Color X_COLOUR = new Color(212, 99, 122);         // deeper rose for X
    public static final Color O_COLOUR = new Color(180, 80, 130);         // mauve-rose for O

    // fonts — clean, modern sans-serif
    private static final String FONT_FAMILY = "SansSerif";

    public static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 32);
    public static final Font SUBTITLE_FONT = new Font(FONT_FAMILY, Font.PLAIN, 18);
    public static final Font BODY_FONT = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font LABEL_FONT = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font BUTTON_FONT = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font MARK_FONT = new Font(FONT_FAMILY, Font.BOLD, 44);
    public static final Font STATUS_FONT = new Font(FONT_FAMILY, Font.PLAIN, 16);
    public static final Font SMALL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);

    // dimensions
    public static final int WINDOW_WIDTH = 520;
    public static final int WINDOW_HEIGHT = 660;
    public static final int CELL_SIZE = 120;
    public static final int BORDER_RADIUS = 15;
    public static final int CELL_RADIUS = 12;
    public static final Insets PADDING = new Insets(20, 30, 20, 30);
    public static final int COMPONENT_GAP = 12;
}

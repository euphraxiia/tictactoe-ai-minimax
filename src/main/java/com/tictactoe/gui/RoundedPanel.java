package com.tictactoe.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

// custom JPanel with rounded corners and optional shadow effect
public class RoundedPanel extends JPanel {

    private final int radius;
    private Color backgroundColour;

    public RoundedPanel() {
        this(StyleConstants.BORDER_RADIUS, StyleConstants.PANEL_BG);
    }

    public RoundedPanel(int radius, Color bg) {
        this.radius = radius;
        this.backgroundColour = bg;
        setOpaque(false);
    }

    public void setBackgroundColour(Color colour) {
        this.backgroundColour = colour;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // soft shadow effect
        g2.setColor(new Color(220, 200, 210, 40));
        g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, radius, radius);

        // main background
        g2.setColor(backgroundColour);
        g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}

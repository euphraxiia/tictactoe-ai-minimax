package com.tictactoe.gui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

// custom JTextField with rounded corners and a subtle pink border
public class RoundedTextField extends JTextField {

    private final int radius;

    public RoundedTextField(int columns) {
        super(columns);
        this.radius = StyleConstants.BORDER_RADIUS;

        setOpaque(false);
        setBorder(new EmptyBorder(8, 14, 8, 14));
        setFont(StyleConstants.BODY_FONT);
        setForeground(StyleConstants.TEXT_DARK);
        setCaretColor(StyleConstants.TEXT_DARK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // white background fill
        g2.setColor(StyleConstants.PANEL_BG);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        // subtle border
        g2.setColor(StyleConstants.BORDER_PINK);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Insets getInsets() {
        return new Insets(8, 14, 8, 14);
    }
}

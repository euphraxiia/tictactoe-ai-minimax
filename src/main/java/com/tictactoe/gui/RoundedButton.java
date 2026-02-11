package com.tictactoe.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

// custom JButton with rounded corners, smooth hover effect, and pastel styling
public class RoundedButton extends JButton {

    private Color backgroundColour;
    private Color hoverColour;
    private Color pressedColour;
    private boolean hovering = false;
    private boolean pressing = false;
    private int radius;

    public RoundedButton(String text) {
        this(text, StyleConstants.PRIMARY_PINK, StyleConstants.HOVER_PINK);
    }

    public RoundedButton(String text, Color bg, Color hover) {
        super(text);
        this.backgroundColour = bg;
        this.hoverColour = hover;
        this.pressedColour = hover.darker();
        this.radius = StyleConstants.BORDER_RADIUS;

        // remove default button styling
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(StyleConstants.BUTTON_FONT);
        setForeground(StyleConstants.TEXT_WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // hover and press effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovering = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovering = false;
                pressing = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressing = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressing = false;
                repaint();
            }
        });
    }

    public void setBackgroundColour(Color colour) {
        this.backgroundColour = colour;
        repaint();
    }

    public void setHoverColour(Color colour) {
        this.hoverColour = colour;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // choose the correct fill colour based on state
        Color fill;
        if (!isEnabled()) {
            fill = StyleConstants.DISABLED_PINK;
        } else if (pressing) {
            fill = pressedColour;
        } else if (hovering) {
            fill = hoverColour;
        } else {
            fill = backgroundColour;
        }

        // draw rounded rectangle background
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}

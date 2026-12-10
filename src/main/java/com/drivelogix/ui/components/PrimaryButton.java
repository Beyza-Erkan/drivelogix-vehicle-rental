package com.drivelogix.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

/** Flat, rounded button with hover feedback. */
public class PrimaryButton extends JButton {

    private Color base;
    private Color hover;
    private boolean hovered;

    public PrimaryButton(String text) {
        this(text, Theme.ACCENT, Theme.ACCENT_HOVER);
    }

    public PrimaryButton(String text, Color base, Color hover) {
        super(text);
        this.base = base;
        this.hover = hover;
        setFont(Theme.FONT_BUTTON);
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(120, 36));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setColors(Color base, Color hover) {
        this.base = base;
        this.hover = hover;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = isEnabled() ? (hovered ? hover : base) : base.darker();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.RADIUS, Theme.RADIUS);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

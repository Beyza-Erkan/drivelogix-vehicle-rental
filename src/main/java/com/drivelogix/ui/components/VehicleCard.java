package com.drivelogix.ui.components;

import com.drivelogix.model.Car;
import com.drivelogix.model.Motorcycle;
import com.drivelogix.model.Truck;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleStatus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Visual card that renders a {@link Vehicle} with image and primary actions. */
public class VehicleCard extends JPanel {

    private final Vehicle vehicle;

    public VehicleCard(Vehicle vehicle, JPanel actions) {
        this.vehicle = vehicle;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        Dimension size = new Dimension(Theme.CARD_WIDTH, Theme.CARD_HEIGHT);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);

        add(buildImage(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        if (actions != null) {
            actions.setOpaque(false);
            add(actions, BorderLayout.SOUTH);
        }
    }

    private JPanel buildImage() {
        BufferedImage img = ImageLoader.load(vehicle.getImageKey() == null
                ? vehicle.getCategoryLabel().toLowerCase()
                : vehicle.getImageKey(), Theme.CARD_WIDTH - 16, 140);
        JPanel wrap = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.SURFACE_ALT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                            Theme.RADIUS, Theme.RADIUS);
                    g2.drawImage(img, (getWidth() - img.getWidth()) / 2,
                            (getHeight() - img.getHeight()) / 2, null);
                } finally {
                    g2.dispose();
                }
            }
        };
        wrap.setOpaque(false);
        wrap.setPreferredSize(new Dimension(Theme.CARD_WIDTH - 16, 140));

        // status pill
        JLabel status = new JLabel(vehicle.getStatus() == VehicleStatus.AVAILABLE
                ? "Available" : "Rented");
        status.setOpaque(true);
        status.setBackground(vehicle.getStatus() == VehicleStatus.AVAILABLE
                ? Theme.SUCCESS : Theme.DANGER);
        status.setForeground(Color.WHITE);
        status.setFont(Theme.FONT_SMALL);
        status.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        status.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        topRow.setOpaque(false);
        topRow.add(status);
        wrap.add(topRow, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));

        JLabel title = new JLabel(vehicle.getYear() + " " + vehicle.getBrand()
                + " " + vehicle.getModel());
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel category = new JLabel(vehicle.getCategoryLabel() + " - "
                + categoryDetail(vehicle));
        category.setFont(Theme.FONT_SMALL);
        category.setForeground(Theme.TEXT_MUTED);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel price = new JLabel(String.format(
                "$%.2f / day", vehicle.getEffectiveDailyPrice()));
        price.setFont(Theme.FONT_BODY);
        price.setForeground(Theme.ACCENT);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(title);
        body.add(Box.createVerticalStrut(2));
        body.add(category);
        body.add(Box.createVerticalStrut(6));
        body.add(price);
        return body;
    }

    private String categoryDetail(Vehicle v) {
        if (v instanceof Car c) return c.getSeatCount() + " " + v.getType().getExtraUnitLabel();
        if (v instanceof Motorcycle m) return m.getEngineCc() + " " + v.getType().getExtraUnitLabel();
        if (v instanceof Truck t) return t.getCargoCapacityTons() + " " + v.getType().getExtraUnitLabel();
        return "";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                    Theme.RADIUS, Theme.RADIUS);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                    Theme.RADIUS, Theme.RADIUS);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

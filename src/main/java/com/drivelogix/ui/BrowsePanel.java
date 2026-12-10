package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleStatus;
import com.drivelogix.model.VehicleType;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;
import com.drivelogix.ui.components.VehicleCard;
import com.drivelogix.ui.components.WrapLayout;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;

public class BrowsePanel extends JPanel {

    private static final String ANY = "Any";

    private final AppFrame app;
    private final User user;

    private final JTextField brandField = new JTextField(10);
    private final JTextField modelField = new JTextField(10);
    private final JComboBox<String> categoryCombo = buildCategoryCombo();
    private final JTextField maxPriceField = new JTextField(6);
    private final JCheckBox onlyAvailable = new JCheckBox("Only available", true);

    private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
    private final JLabel emptyLabel = new JLabel("No vehicles match your filters.");

    private static JComboBox<String> buildCategoryCombo() {
        String[] items = new String[VehicleType.values().length + 1];
        items[0] = ANY;
        for (int i = 0; i < VehicleType.values().length; i++) {
            items[i + 1] = VehicleType.values()[i].getLabel();
        }
        return new JComboBox<>(items);
    }

    public BrowsePanel(AppFrame app, User user) {
        this.app = app;
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildFilters(), BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildFilters() {
        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 8));
        filters.setBackground(Theme.SURFACE);
        filters.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        styleField(brandField);
        styleField(modelField);
        styleField(maxPriceField);
        categoryCombo.setBackground(java.awt.Color.WHITE);
        categoryCombo.setForeground(java.awt.Color.BLACK);
        onlyAvailable.setOpaque(false);
        onlyAvailable.setForeground(Theme.TEXT_MUTED);
        onlyAvailable.setFont(Theme.FONT_SMALL);

        filters.add(small("Brand:"));
        filters.add(brandField);
        filters.add(small("Model:"));
        filters.add(modelField);
        filters.add(small("Type:"));
        filters.add(categoryCombo);
        filters.add(small("Max $/day:"));
        filters.add(maxPriceField);
        filters.add(Box.createHorizontalStrut(8));
        filters.add(onlyAvailable);

        PrimaryButton apply = new PrimaryButton("Apply");
        apply.addActionListener(e -> refresh());
        filters.add(apply);

        PrimaryButton clear = new PrimaryButton("Clear", Theme.SURFACE_ALT, Theme.TEXT);        clear.addActionListener(e -> {
            brandField.setText("");
            modelField.setText("");
            maxPriceField.setText("");
            categoryCombo.setSelectedItem(ANY);
            onlyAvailable.setSelected(true);
            refresh();
        });
        filters.add(clear);

        filters.setPreferredSize(new Dimension(0, 104));
        filters.setMinimumSize(new Dimension(0, 104));
        return filters;
    }

    private JLabel small(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.TEXT_MUTED);
        l.setFont(Theme.FONT_SMALL);
        return l;
    }

    private void styleField(JTextField f) {
        f.setBackground(Theme.SURFACE_ALT);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private JScrollPane buildGrid() {
        grid.setBackground(Theme.BG);
        emptyLabel.setForeground(Theme.TEXT_MUTED);
        emptyLabel.setFont(Theme.FONT_BODY);
        JScrollPane sp = new JScrollPane(grid,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        sp.getViewport().setBackground(Theme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    void refresh() {
        Double max = null;
        try {
            String s = maxPriceField.getText().trim();
            if (!s.isEmpty()) max = Double.parseDouble(s);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Max price must be a number",
                    "Invalid filter", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String selected = (String) categoryCombo.getSelectedItem();
        VehicleType type = ANY.equals(selected) ? null : VehicleType.fromLabel(selected);

        Vehicle[] results = app.vehicleService().search(
                brandField.getText().trim(),
                modelField.getText().trim(),
                type, max, onlyAvailable.isSelected());

        grid.removeAll();
        if (results.length == 0) {
            grid.add(emptyLabel);
        } else {
            for (Vehicle v : results) {
                grid.add(buildCard(v));
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    private VehicleCard buildCard(Vehicle v) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        if (user.canRent() && v.getStatus() == VehicleStatus.AVAILABLE) {
            PrimaryButton rent = new PrimaryButton("Rent");
            rent.setPreferredSize(new Dimension(90, 32));
            rent.addActionListener(e -> openRentDialog(v));
            actions.add(rent);
        } else {
            JLabel info = new JLabel(
                    v.getStatus() == VehicleStatus.RENTED
                            ? "Currently rented"
                            : "Sellers cannot rent");
            info.setForeground(Theme.TEXT_MUTED);
            info.setFont(Theme.FONT_SMALL);
            actions.add(info);
        }
        return new VehicleCard(v, actions);
    }

    private void openRentDialog(Vehicle v) {
        try {
            RentDialog dialog = new RentDialog(
                    (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                    app, user, v);
            dialog.setVisible(true);
            if (dialog.wasConfirmed()) {
                refresh();
            }
        } catch (DriveLogixException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Rental error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleStatus;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;
import com.drivelogix.ui.components.VehicleCard;
import com.drivelogix.ui.components.WrapLayout;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

public class MyListingsPanel extends JPanel {

    private final AppFrame app;
    private final User user;
    private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));

    public MyListingsPanel(AppFrame app, User user) {
        this.app = app;
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        grid.setBackground(Theme.BG);
        JScrollPane sp = new JScrollPane(grid,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getViewport().setBackground(Theme.BG);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JLabel title = new JLabel("Your listings");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        PrimaryButton add = new PrimaryButton("+ Add vehicle");
        add.addActionListener(e -> openAddDialog());
        right.add(add);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void openAddDialog() {
        AddVehicleDialog dialog = new AddVehicleDialog(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                app, user);
        dialog.setVisible(true);
        if (dialog.wasConfirmed()) refresh();
    }

    void refresh() {
        grid.removeAll();
        Vehicle[] mine = app.vehicleService().listingsOf(user.getId());
        if (mine.length == 0) {
            JLabel empty = new JLabel("You have not listed any vehicles yet.");
            empty.setForeground(Theme.TEXT_MUTED);
            empty.setFont(Theme.FONT_BODY);
            grid.add(empty);
        } else {
            for (Vehicle v : mine) {
                grid.add(buildCard(v));
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    private VehicleCard buildCard(Vehicle v) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        PrimaryButton remove = new PrimaryButton("Remove",
                Theme.DANGER, Theme.DANGER.brighter());
        remove.setPreferredSize(new Dimension(100, 32));
        remove.setEnabled(v.getStatus() == VehicleStatus.AVAILABLE);
        if (!remove.isEnabled()) {
            remove.setToolTipText("Cannot remove while rented");
        }
        remove.addActionListener(e -> tryRemove(v));
        actions.add(remove);
        return new VehicleCard(v, actions);
    }

    private void tryRemove(Vehicle v) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Remove " + v + "?", "Confirm",
                JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;
        try {
            app.vehicleService().removeVehicle(user, v.getId());
            refresh();
        } catch (DriveLogixException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Cannot remove", JOptionPane.ERROR_MESSAGE);
        }
    }
}
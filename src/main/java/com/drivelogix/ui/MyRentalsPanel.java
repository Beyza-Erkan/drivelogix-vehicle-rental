package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.model.Rental;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class MyRentalsPanel extends JPanel {

    private final AppFrame app;
    private final User user;
    private final RentalTableModel model = new RentalTableModel();
    private final JTable table = new JTable(model);

    public MyRentalsPanel(AppFrame app, User user) {
        this.app = app;
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Your rentals");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        styleTable();
        JScrollPane sp = new JScrollPane(table,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getViewport().setBackground(Theme.SURFACE);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(sp, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setOpaque(false);
        PrimaryButton refresh = new PrimaryButton("Refresh", Theme.SURFACE_ALT, Theme.TEXT);        refresh.addActionListener(e -> reload());
        PrimaryButton ret = new PrimaryButton("Return selected");
        ret.addActionListener(e -> returnSelected());
        actions.add(refresh);
        actions.add(ret);
        add(actions, BorderLayout.SOUTH);

        reload();
    }

    private void styleTable() {
        table.setBackground(Theme.SURFACE);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(28);
        table.setFont(Theme.FONT_BODY);
        table.setSelectionBackground(Theme.ACCENT);
        table.setSelectionForeground(java.awt.Color.WHITE);
        JTableHeader header = table.getTableHeader();
        header.setBackground(java.awt.Color.WHITE);
        header.setForeground(java.awt.Color.BLACK);
        header.setFont(Theme.FONT_SUBTITLE);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value,
                        selected, focus, row, col);
                c.setForeground(selected ? java.awt.Color.WHITE : Theme.TEXT);
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? Theme.SURFACE : Theme.SURFACE_ALT);
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private void reload() {
        Rental[] rentals = app.vehicleService().rentalsOf(user.getId());
        model.setRows(rentals);
    }

    private void returnSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a rental to return.",
                    "No selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Rental rental = model.getRow(row);
        try {
            app.vehicleService().returnRental(user, rental.getId());
            JOptionPane.showMessageDialog(this, "Vehicle returned.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            reload();
        } catch (DriveLogixException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Return failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class RentalTableModel extends AbstractTableModel {
        private final String[] columns = {
                "Rental ID", "Vehicle", "Start", "End", "Tier", "Total ($)", "Status"
        };
        private Rental[] rows = new Rental[0];

        void setRows(Rental[] rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        Rental getRow(int row) {
            return rows[row];
        }

        @Override public int getRowCount() { return rows.length; }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int c) { return columns[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Rental r = rows[row];
            Vehicle v = app.vehicleService().findVehicle(r.getVehicleId());
            return switch (col) {
                case 0 -> r.getId();
                case 1 -> v.getYear() + " " + v.getBrand() + " " + v.getModel();
                case 2 -> r.getStartDate();
                case 3 -> r.getEndDate();
                case 4 -> r.getTier().getLabel();
                case 5 -> String.format("%.2f", r.getTotalPrice());
                case 6 -> r.isReturned() ? "Returned" : "Active";
                default -> "";
            };
        }
    }
}
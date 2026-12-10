package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.RentalTier;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class RentDialog extends JDialog {

    private final AppFrame app;
    private final User customer;
    private final Vehicle vehicle;

    private final JTextField startField = new JTextField(LocalDate.now().toString());
    private final JTextField endField = new JTextField(LocalDate.now().plusDays(3).toString());
    private final JLabel summaryLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    private boolean confirmed;

    public RentDialog(Frame parent, AppFrame app, User customer, Vehicle vehicle) {
        super(parent, "Rent vehicle", true);
        this.app = app;
        this.customer = customer;
        this.vehicle = vehicle;
        setSize(420, 360);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Theme.BG);
        add(buildForm());
        recompute();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(4, 0, 4, 0);

        JLabel title = new JLabel("Rent " + vehicle);
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT);
        form.add(title, gc);

        gc.gridy++;
        JLabel base = new JLabel(String.format("Effective daily price: $%.2f",
                vehicle.getEffectiveDailyPrice()));
        base.setFont(Theme.FONT_SMALL);
        base.setForeground(Theme.TEXT_MUTED);
        form.add(base, gc);

        gc.gridy++; gc.insets = new Insets(12, 0, 4, 0);
        form.add(label("Start date (YYYY-MM-DD)"), gc);
        gc.gridy++; gc.insets = new Insets(0, 0, 8, 0);
        styleField(startField); form.add(startField, gc);

        gc.gridy++; gc.insets = new Insets(4, 0, 4, 0);
        form.add(label("End date (YYYY-MM-DD)"), gc);
        gc.gridy++; gc.insets = new Insets(0, 0, 8, 0);
        styleField(endField); form.add(endField, gc);

        gc.gridy++;
        summaryLabel.setForeground(Theme.ACCENT);
        summaryLabel.setFont(Theme.FONT_SUBTITLE);
        form.add(summaryLabel, gc);

        gc.gridy++;
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        form.add(errorLabel, gc);

        gc.gridy++; gc.insets = new Insets(8, 0, 4, 0);
        PrimaryButton estimate = new PrimaryButton("Recalculate", 
        Theme.SURFACE_ALT, Theme.TEXT);
        estimate.addActionListener(e -> recompute());
        form.add(estimate, gc);

        gc.gridy++;
        PrimaryButton confirm = new PrimaryButton("Confirm rental");
        confirm.addActionListener(e -> trySubmit());
        form.add(confirm, gc);

        return form;
    }

    private JLabel label(String text) {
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
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    private void recompute() {
        try {
            LocalDate start = parseDate(startField.getText().trim(), "Start");
            LocalDate end = parseDate(endField.getText().trim(), "End");
            if (!end.isAfter(start)) {
                throw new ValidationException("End must be after start");
            }
            long days = app.pricingService().computeDays(start, end);
            RentalTier tier = app.pricingService().tierFor(days);
            double total = app.pricingService().computeTotal(vehicle, start, end);
            summaryLabel.setText(String.format("%d day(s) - %s - Total: $%.2f",
                    days, tier.getLabel(), total));
            errorLabel.setText(" ");
        } catch (DriveLogixException ex) {
            summaryLabel.setText(" ");
            errorLabel.setText(ex.getMessage());
        }
    }

    private void trySubmit() {
        try {
            LocalDate start = parseDate(startField.getText().trim(), "Start");
            LocalDate end = parseDate(endField.getText().trim(), "End");
            app.vehicleService().rent(customer, vehicle.getId(), start, end);
            confirmed = true;
            JOptionPane.showMessageDialog(this,
                    "Rental confirmed. See 'My rentals' tab.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (DriveLogixException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private LocalDate parseDate(String s, String field) {
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " date must be YYYY-MM-DD");
        }
    }

    public boolean wasConfirmed() {
        return confirmed;
    }
}
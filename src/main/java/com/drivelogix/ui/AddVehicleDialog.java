package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.Car;
import com.drivelogix.model.Motorcycle;
import com.drivelogix.model.Truck;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleType;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AddVehicleDialog extends JDialog {

    private final AppFrame app;
    private final User seller;

    private final JComboBox<VehicleType> typeCombo = new JComboBox<>(VehicleType.values());
    private final JTextField brandField = new JTextField();
    private final JTextField modelField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField extraField = new JTextField();
    private final JLabel extraLabel = new JLabel();
    private final JLabel imageLabel = new JLabel("No image selected (placeholder will be used)");
    private final JLabel errorLabel = new JLabel(" ");

    private boolean confirmed;
    private String selectedImageKey;

    public AddVehicleDialog(Frame parent, AppFrame app, User seller) {
        super(parent, "List a vehicle", true);
        this.app = app;
        this.seller = seller;
        setSize(460, 580);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Theme.BG);
        add(buildForm());
        typeCombo.addActionListener(e -> updateExtraLabel());
        updateExtraLabel();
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

        JLabel title = new JLabel("List a new vehicle");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        form.add(title, gc);

        gc.gridy++; gc.insets = new Insets(12, 0, 4, 0);
        form.add(label("Type"), gc);
        gc.gridy++; gc.insets = new Insets(0, 0, 8, 0);
        typeCombo.setBackground(Theme.SURFACE_ALT);
        typeCombo.setForeground(Theme.TEXT);
        form.add(typeCombo, gc);

        gc.gridy++; form.add(label("Brand"), gc);
        gc.gridy++; styleField(brandField); form.add(brandField, gc);

        gc.gridy++; form.add(label("Model"), gc);
        gc.gridy++; styleField(modelField); form.add(modelField, gc);

        gc.gridy++; form.add(label("Year"), gc);
        gc.gridy++; styleField(yearField); form.add(yearField, gc);

        gc.gridy++; form.add(label("Daily price ($)"), gc);
        gc.gridy++; styleField(priceField); form.add(priceField, gc);

        gc.gridy++; extraLabel.setForeground(Theme.TEXT_MUTED);
        extraLabel.setFont(Theme.FONT_SMALL);
        form.add(extraLabel, gc);
        gc.gridy++; styleField(extraField); form.add(extraField, gc);

        gc.gridy++; gc.insets = new Insets(8, 0, 4, 0);
        form.add(label("Vehicle image (optional)"), gc);
        gc.gridy++; gc.insets = new Insets(0, 0, 4, 0);
        PrimaryButton chooseImage = new PrimaryButton("Choose image", 
                Theme.SURFACE_ALT, Theme.TEXT);
        chooseImage.addActionListener(e -> chooseImage());
        form.add(chooseImage, gc);

        gc.gridy++; gc.insets = new Insets(0, 0, 8, 0);
        imageLabel.setForeground(Theme.TEXT_MUTED);
        imageLabel.setFont(Theme.FONT_SMALL);
        form.add(imageLabel, gc);

        gc.gridy++; errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        form.add(errorLabel, gc);

        gc.gridy++; gc.insets = new Insets(8, 0, 4, 0);
        PrimaryButton submit = new PrimaryButton("Create listing");
        submit.addActionListener(e -> trySubmit());
        form.add(submit, gc);

        gc.gridy++;
        PrimaryButton cancel = new PrimaryButton("Cancel", 
                Theme.SURFACE_ALT, Theme.TEXT);
        cancel.addActionListener(e -> dispose());
        form.add(cancel, gc);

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

    private void updateExtraLabel() {
        VehicleType t = (VehicleType) typeCombo.getSelectedItem();
        extraLabel.setText(t.getExtraFieldLabel());
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser(new File("src/img"));
        chooser.setDialogTitle("Choose vehicle image");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Image files (*.jpg, *.jpeg, *.png, *.gif)",
                "jpg", "jpeg", "png", "gif"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            selectedImageKey = selected.getAbsolutePath();
            imageLabel.setText(selected.getName());
        }
    }

    private void trySubmit() {
        try {
            VehicleType type = (VehicleType) typeCombo.getSelectedItem();
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            int year = parseInt(yearField.getText().trim(), "Year");
            double price = parseDouble(priceField.getText().trim(), "Price");
            String extra = extraField.getText().trim();

            if (brand.isEmpty() || model.isEmpty()) {
                throw new ValidationException("Brand and model are required");
            }
            if (year < 1950 || year > java.time.Year.now().getValue() + 1) {
                throw new ValidationException("Year is out of range");
            }
            String key = selectedImageKey != null
                    ? selectedImageKey
                    : type.name().toLowerCase() + "_" + (Math.abs(brand.hashCode()) % 5);

            Vehicle v = switch (type) {
                case MOTORCYCLE -> new Motorcycle(seller.getId(), brand, model, year, price,
                        parseInt(extra, "Engine displacement"), key);
                case TRUCK -> new Truck(seller.getId(), brand, model, year, price,
                        parseDouble(extra, "Cargo capacity"), key);
                case CAR -> new Car(seller.getId(), brand, model, year, price,
                        parseInt(extra, "Seat count"), key);
            };
            app.vehicleService().addVehicle(seller, v);
            confirmed = true;
            JOptionPane.showMessageDialog(this, "Vehicle listed.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (DriveLogixException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private int parseInt(String s, String field) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be an integer");
        }
    }

    private double parseDouble(String s, String field) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number");
        }
    }

    public boolean wasConfirmed() {
        return confirmed;
    }
}
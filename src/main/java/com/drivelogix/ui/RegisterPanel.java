package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.model.Role;
import com.drivelogix.model.User;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Registration screen with role selection. */
public class RegisterPanel extends JPanel {

    private final AppFrame app;
    private final JComboBox<Role> roleCombo = new JComboBox<>(Role.values());
    private final JTextField usernameField = new JTextField();
    private final JTextField fullNameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField extraField = new JTextField();
    private final JLabel extraLabel = new JLabel("Driver license");
    private final JLabel errorLabel = new JLabel(" ");

    public RegisterPanel(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        add(buildCard());
        roleCombo.addActionListener(e -> updateExtraLabel());
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        card.setPreferredSize(new Dimension(460, 540));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(4, 0, 4, 0);

        JLabel title = new JLabel("Create account");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        card.add(title, gc);

        gc.gridy++;
        gc.insets = new Insets(12, 0, 4, 0);
        card.add(label("Account type"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 8, 0);
        roleCombo.setBackground(Theme.SURFACE_ALT);
        roleCombo.setForeground(Theme.TEXT);
        card.add(roleCombo, gc);

        gc.gridy++;
        gc.insets = new Insets(4, 0, 4, 0);
        card.add(label("Username"), gc);
        gc.gridy++;
        styleField(usernameField);
        card.add(usernameField, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 4, 0);
        card.add(label("Full name"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 4, 0);
        styleField(fullNameField);
        card.add(fullNameField, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 4, 0);
        card.add(label("Password (4+ chars)"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 4, 0);
        styleField(passwordField);
        card.add(passwordField, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 4, 0);
        extraLabel.setForeground(Theme.TEXT_MUTED);
        extraLabel.setFont(Theme.FONT_SMALL);
        card.add(extraLabel, gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 4, 0);
        styleField(extraField);
        card.add(extraField, gc);

        gc.gridy++;
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        card.add(errorLabel, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 4, 0);
        PrimaryButton create = new PrimaryButton("Create account");
        create.addActionListener(e -> attemptRegister());
        card.add(create, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 0, 0);
        PrimaryButton back = new PrimaryButton("Back to sign in",
                Theme.SURFACE_ALT, Theme.BORDER);
        back.addActionListener(e -> app.showLogin());
        card.add(back, gc);

        return card;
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
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        f.setFont(Theme.FONT_BODY);
    }

    private void updateExtraLabel() {
        Role role = (Role) roleCombo.getSelectedItem();
        if (role == Role.SELLER) {
            extraLabel.setText("Company name");
        } else {
            extraLabel.setText("Driver license");
        }
    }

    private void attemptRegister() {
        try {
            errorLabel.setText(" ");
            Role role = (Role) roleCombo.getSelectedItem();
            User u = app.authService().register(role,
                    usernameField.getText().trim(),
                    new String(passwordField.getPassword()),
                    fullNameField.getText().trim(),
                    extraField.getText().trim());
            passwordField.setText("");
            app.enterApp(u);
        } catch (DriveLogixException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (RuntimeException ex) {
            errorLabel.setText("Unexpected error: " + ex.getMessage());
        }
    }
}

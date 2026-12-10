package com.drivelogix.ui;

import com.drivelogix.exception.DriveLogixException;
import com.drivelogix.model.User;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Sign-in screen. */
public class LoginPanel extends JPanel {

    private final AppFrame app;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");

    public LoginPanel(AppFrame app) {
        this.app = app;
        setBackground(Theme.BG);
        setLayout(new GridBagLayout());
        add(buildCard());
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
        card.setPreferredSize(new Dimension(420, 380));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.insets = new Insets(4, 0, 4, 0);

        JLabel title = new JLabel("DriveLogix");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT);
        card.add(title, gc);

        gc.gridy++;
        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_MUTED);
        card.add(subtitle, gc);

        gc.gridy++;
        gc.insets = new Insets(16, 0, 4, 0);
        card.add(field("Username"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 8, 0);
        styleField(usernameField);
        card.add(usernameField, gc);

        gc.gridy++;
        gc.insets = new Insets(4, 0, 4, 0);
        card.add(field("Password"), gc);
        gc.gridy++;
        gc.insets = new Insets(0, 0, 8, 0);
        styleField(passwordField);
        card.add(passwordField, gc);

        gc.gridy++;
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.FONT_SMALL);
        card.add(errorLabel, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 4, 0);
        PrimaryButton signIn = new PrimaryButton("Sign in");
        signIn.addActionListener(e -> attemptLogin());
        card.add(signIn, gc);

        gc.gridy++;
        gc.insets = new Insets(8, 0, 0, 0);
        PrimaryButton register = new PrimaryButton("Create account",
                Theme.SURFACE_ALT, Theme.BORDER);
        register.addActionListener(e -> app.showRegister());
        card.add(register, gc);

        gc.gridy++;
        gc.insets = new Insets(16, 0, 0, 0);
        JLabel hint = new JLabel(
                "<html><div style='color:#9AA6C7;font-size:11px'>"
                        + "Demo accounts: <b>mustafa/mustafa123</b> (customer), "
                        + "<b>admin/admin123</b> (seller)</div></html>");
        card.add(hint, gc);

        return card;
    }

    private JLabel field(String text) {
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

    private void attemptLogin() {
        try {
            errorLabel.setText(" ");
            User user = app.authService().login(
                    usernameField.getText().trim(),
                    new String(passwordField.getPassword()));
            passwordField.setText("");
            app.enterApp(user);
        } catch (DriveLogixException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (RuntimeException ex) {
            errorLabel.setText("Unexpected error: " + ex.getMessage());
        }
    }
}

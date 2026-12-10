package com.drivelogix.ui;

import com.drivelogix.model.User;
import com.drivelogix.service.AuthService;
import com.drivelogix.service.PricingService;
import com.drivelogix.service.VehicleService;
import com.drivelogix.store.DataStore;
import com.drivelogix.ui.components.Theme;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

/** Top-level window. Switches between login, register and main views. */
public class AppFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String REGISTER = "register";
    private static final String MAIN = "main";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private final AuthService authService;
    private final VehicleService vehicleService;
    private final PricingService pricingService;

    public AppFrame() {
        super("DriveLogix");
        DataStore store = DataStore.getInstance();
        this.authService = new AuthService(store);
        this.pricingService = new PricingService();
        this.vehicleService = new VehicleService(store, pricingService);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new java.awt.Dimension(960, 640));
        setLocationRelativeTo(null);

        content.setBackground(Theme.BG);
        getContentPane().setBackground(Theme.BG);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(content, BorderLayout.CENTER);

        content.add(new LoginPanel(this), LOGIN);
        content.add(new RegisterPanel(this), REGISTER);

        showLogin();
    }

    public AuthService authService() {
        return authService;
    }

    public VehicleService vehicleService() {
        return vehicleService;
    }

    public PricingService pricingService() {
        return pricingService;
    }

    public void showLogin() {
        cards.show(content, LOGIN);
    }

    public void showRegister() {
        cards.show(content, REGISTER);
    }

    public void enterApp(User user) {
        // Always rebuild MainPanel so role-specific tabs are correct.
        for (java.awt.Component c : content.getComponents()) {
            if (MAIN.equals(c.getName())) {
                content.remove(c);
                break;
            }
        }
        MainPanel main = new MainPanel(this, user);
        main.setName(MAIN);
        content.add(main, MAIN);
        cards.show(content, MAIN);
    }
}

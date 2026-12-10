package com.drivelogix.ui;

import com.drivelogix.model.User;
import com.drivelogix.ui.components.PrimaryButton;
import com.drivelogix.ui.components.Theme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainPanel extends JPanel {

    private static final int HEADER_HEIGHT = 64;

    public MainPanel(AppFrame app, User user) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        add(buildHeader(app, user), BorderLayout.NORTH);
        add(buildTabs(app, user), BorderLayout.CENTER);
    }

    private JPanel buildHeader(AppFrame app, User user) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        header.setPreferredSize(new Dimension(0, HEADER_HEIGHT));
        header.setMinimumSize(new Dimension(0, HEADER_HEIGHT));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel brand = new JLabel("DriveLogix");
        brand.setFont(Theme.FONT_TITLE);
        brand.setForeground(Theme.TEXT);
        left.add(brand);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel who = new JLabel(user.getRole().getLabel() + ": " + user.getFullName());
        who.setForeground(Theme.TEXT_MUTED);
        who.setFont(Theme.FONT_BODY);
        right.add(who);

        PrimaryButton logout = new PrimaryButton("Sign out",
                Theme.SURFACE_ALT, Theme.TEXT);
        logout.addActionListener(e -> app.showLogin());
        right.add(logout);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JTabbedPane buildTabs(AppFrame app, User user) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(Color.BLACK);
        tabs.setFont(Theme.FONT_BODY);

        BrowsePanel browse = new BrowsePanel(app, user);
        tabs.addTab("Browse vehicles", browse);

        if (user.canRent()) {
            tabs.addTab("My rentals", new MyRentalsPanel(app, user));
        }
        if (user.canCreateListings()) {
            tabs.addTab("My listings", new MyListingsPanel(app, user));
        }
        return tabs;
    }
}
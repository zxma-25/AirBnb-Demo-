package com.airlite.ui;

import com.airlite.persistence.DataStore;
import com.airlite.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final DataStore dataStore;

    public LoginFrame(AuthService authService, DataStore dataStore) {
        super("Airlite - Login");
        this.authService = authService;
        this.dataStore = dataStore;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        var tabs = new JTabbedPane();
        tabs.addTab("Login", buildLoginPanel());
        tabs.addTab("Register", buildRegisterPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JLabel status = new JLabel(" ");

        c.gridx=0; c.gridy=0; panel.add(new JLabel("Username or Email"), c);
        c.gridx=1; c.gridy=0; panel.add(username, c);
        c.gridx=0; c.gridy=1; panel.add(new JLabel("Password"), c);
        c.gridx=1; c.gridy=1; panel.add(password, c);
        c.gridx=1; c.gridy=2; panel.add(loginBtn, c);
        c.gridx=0; c.gridy=3; c.gridwidth=2; panel.add(status, c);

        loginBtn.addActionListener(e -> {
            boolean ok = authService.login(username.getText(), new String(password.getPassword()));
            if (ok) {
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new MainFrame(authService, dataStore).setVisible(true);
                });
            } else {
                status.setText("Invalid credentials");
            }
        });
        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JButton registerBtn = new JButton("Register");
        JLabel status = new JLabel(" ");

        c.gridx=0; c.gridy=0; panel.add(new JLabel("Username"), c);
        c.gridx=1; c.gridy=0; panel.add(username, c);
        c.gridx=0; c.gridy=1; panel.add(new JLabel("Email"), c);
        c.gridx=1; c.gridy=1; panel.add(email, c);
        c.gridx=0; c.gridy=2; panel.add(new JLabel("Password"), c);
        c.gridx=1; c.gridy=2; panel.add(password, c);
        c.gridx=1; c.gridy=3; panel.add(registerBtn, c);
        c.gridx=0; c.gridy=4; c.gridwidth=2; panel.add(status, c);

        registerBtn.addActionListener(e -> {
            boolean ok = authService.register(username.getText(), email.getText(), new String(password.getPassword()));
            status.setText(ok ? "Registered! Please login." : "Registration failed.");
        });
        return panel;
    }
}

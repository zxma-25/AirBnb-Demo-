package com.airlite;

import com.airlite.persistence.DataStore;
import com.airlite.service.AuthService;
import com.airlite.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DataStore dataStore = new DataStore("data/store.json");
            dataStore.initialize();

            AuthService authService = new AuthService(dataStore);
            authService.seedAdminIfMissing();

            new LoginFrame(authService, dataStore).setVisible(true);
        });
    }
}

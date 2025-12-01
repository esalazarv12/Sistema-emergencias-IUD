package org.iudigital.emergencies;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            EmergencyManagementSystem system = new EmergencyManagementSystem();
            system.start();
        });
    }
}

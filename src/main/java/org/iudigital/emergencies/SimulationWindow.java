package org.iudigital.emergencies;

import javax.swing.*;
import java.awt.*;

public class SimulationWindow extends JFrame {

    private final EmergencyManagementSystem system;
    private JTextArea logArea;
    private JButton stopButton;

    public SimulationWindow(EmergencyManagementSystem system) {
        this.system = system;
        setTitle("Simulación Automática de Emergencias");

        setSize(1700, 800);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
    }

    private void initUI() {

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        logArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        stopButton = new JButton("Detener Simulación");
        stopButton.setPreferredSize(new Dimension(180, 35));
        stopButton.addActionListener(e -> {
            system.stopSimulationFromUI();
            appendLog("✔ Simulación detenida por el usuario.");
        });

        JButton closeButton = new JButton("Cerrar Ventana");
        closeButton.setPreferredSize(new Dimension(180, 35));
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.add(stopButton);
        buttonPanel.add(closeButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}

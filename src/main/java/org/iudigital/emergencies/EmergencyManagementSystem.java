package org.iudigital.emergencies;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class EmergencyManagementSystem {

    private final Map<Integer, Emergency> emergencies = new ConcurrentHashMap<>();
    private final Map<Integer, Resource> resources = new ConcurrentHashMap<>();

    private final PriorityBlockingQueue<Emergency> priorityQueue =
            new PriorityBlockingQueue<>();

    private final AtomicBoolean simulationRunning = new AtomicBoolean(false);

    private final AtomicInteger emergencyCounter = new AtomicInteger(1);
    private final AtomicInteger resourceCounter = new AtomicInteger(1);

    private SimulationWindow simulationWindow;
    private Thread simulatorThread;
    private Thread dispatcherThread;

    public EmergencyManagementSystem() {
        loadDefaultResources();
    }

    /** MENÚ PRINCIPAL */
    public void start() {

        boolean keepMenuOpen = true;

        while (keepMenuOpen) {

            String[] options = {
                    "Activar Simulación",
                    "Ver Estado del Sistema",
                    "Registrar Emergencia",
                    "Asignar Recursos Manualmente",
                    "Salir"
            };

            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Seleccione una opción:",
                    "Sistema de Emergencias Médicas",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            switch (choice) {

                case 0 -> {
                    keepMenuOpen = false;
                    openSimulationWindow();
                }

                case 1 -> viewSystemStatus();

                case 2 -> registerEmergency();

                case 3 -> manualAssign();

                case 4, JOptionPane.CLOSED_OPTION -> {
                    stopEmergencySimulator();
                    stopDispatcher();
                    return;
                }
            }
        }
    }

    /** REGISTRAR EMERGENCIA MANUAL */
    private void registerEmergency() {
        try {
            String desc = JOptionPane.showInputDialog("Descripción:");
            if (desc == null) return;

            String location = JOptionPane.showInputDialog("Ubicación:");
            if (location == null) return;

            EmergencySeverity severity = (EmergencySeverity) JOptionPane.showInputDialog(
                    null,
                    "Seleccione la severidad:",
                    "Gravedad",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    EmergencySeverity.values(),
                    EmergencySeverity.MODERATE
            );

            if (severity == null) return;

            int id = emergencyCounter.getAndIncrement();

            Emergency emergency = new Emergency(id, severity, location, desc);
            emergencies.put(id, emergency);
            priorityQueue.add(emergency);

            log("✔ [Nueva emergencia manual] " + emergency);

            JOptionPane.showMessageDialog(null, "Emergencia registrada.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
    /** VER ESTADO DEL SISTEMA */
    private void viewSystemStatus() {
        StringBuilder sb = new StringBuilder();

        sb.append("=== EMERGENCIAS ===\n");
        if (emergencies.isEmpty()) {
            sb.append("No hay emergencias.\n");
        } else {
            emergencies.values().forEach(e -> sb.append(e).append("\n"));
        }

        sb.append("\n=== RECURSOS ===\n");
        resources.values().forEach(r -> sb.append(r).append("\n"));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(650, 450));

        JOptionPane.showMessageDialog(null, scroll, "Estado del Sistema", JOptionPane.INFORMATION_MESSAGE);
    }

    /** ASIGNACIÓN MANUAL */
    private void manualAssign() {
        try {
            String idStr = JOptionPane.showInputDialog("ID de la emergencia:");
            if (idStr == null) return;

            int id = Integer.parseInt(idStr);

            Emergency emergency = emergencies.get(id);
            if (emergency == null) {
                JOptionPane.showMessageDialog(null, "No existe esa emergencia.");
                return;
            }

            Optional<Resource> ambulance = resources.values().stream()
                    .filter(r -> r.getType() == ResourceType.AMBULANCE)
                    .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                    .findFirst();

            Optional<Resource> medical = resources.values().stream()
                    .filter(r -> r.getType() == ResourceType.MEDICAL_TEAM)
                    .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                    .findFirst();

            if (ambulance.isEmpty() || medical.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay recursos disponibles.");
                return;
            }

            Resource amb = ambulance.get();
            Resource med = medical.get();

            amb.setStatus(ResourceStatus.BUSY);
            med.setStatus(ResourceStatus.BUSY);

            emergency.assignResources(amb.getId(), med.getId());
            emergency.setStatus(EmergencyStatus.RESOURCES_ASSIGNED);

            log("✔ [Asignación manual] " + emergency);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    /** CARGA RECURSOS POR DEFECTO */
    private void loadDefaultResources() {
        resources.put(resourceCounter.get(),
                new Resource(resourceCounter.getAndIncrement(), ResourceType.AMBULANCE, "Ambulancia 1"));

        resources.put(resourceCounter.get(),
                new Resource(resourceCounter.getAndIncrement(), ResourceType.AMBULANCE, "Ambulancia 2"));

        resources.put(resourceCounter.get(),
                new Resource(resourceCounter.getAndIncrement(), ResourceType.MEDICAL_TEAM, "Equipo Médico A"));

        resources.put(resourceCounter.get(),
                new Resource(resourceCounter.getAndIncrement(), ResourceType.MEDICAL_TEAM, "Equipo Médico B"));
    }
    /** ABRIR VENTANA DE SIMULACIÓN */
    private void openSimulationWindow() {

        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog) w.dispose();
        }

        if (simulationWindow == null) {
            simulationWindow = new SimulationWindow(this);
        }

        simulationWindow.setVisible(true);

        startEmergencySimulator();
        startDispatcher();
    }

    /** GENERADOR AUTOMÁTICO DE EMERGENCIAS */
    private void startEmergencySimulator() {

        if (simulationRunning.get()) return;
        simulationRunning.set(true);

        simulatorThread = new Thread(() -> {
            Random random = new Random();

            log("✔ Simulación iniciada.");

            while (simulationRunning.get()) {
                try {
                    Thread.sleep(1100);

                    int id = emergencyCounter.getAndIncrement();

                    EmergencySeverity sev = EmergencySeverity.values()[random.nextInt(4)];

                    Emergency e = new Emergency(
                            id,
                            sev,
                            "Zona " + (1 + random.nextInt(5)),
                            "Emergencia generada automáticamente"
                    );

                    emergencies.put(id, e);
                    priorityQueue.add(e);

                    log("[SIMULACIÓN] Nueva emergencia: " + e);

                } catch (InterruptedException ex) {
                    break;
                }
            }

            log("✖ Generador automático detenido.");
        });

        simulatorThread.start();
    }

    /** DESPACHADOR AUTOMÁTICO (ASIGNA RECURSOS Y SIMULA TIEMPO) */
    private void startDispatcher() {

        dispatcherThread = new Thread(() -> {
            Random random = new Random();

            while (simulationRunning.get()) {
                try {
                    Emergency emergency = priorityQueue.poll(1, TimeUnit.SECONDS);

                    if (emergency == null) continue;

                    Optional<Resource> ambulance = resources.values().stream()
                            .filter(r -> r.getType() == ResourceType.AMBULANCE)
                            .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                            .findFirst();

                    Optional<Resource> medical = resources.values().stream()
                            .filter(r -> r.getType() == ResourceType.MEDICAL_TEAM)
                            .filter(r -> r.getStatus() == ResourceStatus.AVAILABLE)
                            .findFirst();

                    if (ambulance.isEmpty() || medical.isEmpty()) {
                        priorityQueue.add(emergency);
                        continue;
                    }

                    Resource amb = ambulance.get();
                    Resource med = medical.get();

                    amb.setStatus(ResourceStatus.BUSY);
                    med.setStatus(ResourceStatus.BUSY);

                    emergency.assignResources(amb.getId(), med.getId());
                    emergency.setStatus(EmergencyStatus.RESOURCES_ASSIGNED);

                    int simulatedMinutes = switch (emergency.getSeverity()) {
                        case MINOR -> 5;
                        case MODERATE -> 10;
                        case SERIOUS -> 15;
                        case CRITICAL -> 20;
                    };

                    log("🚑 Recursos asignados a emergencia " + emergency.getId());

                    Thread.sleep(simulatedMinutes * 100);

                    emergency.setSimulatedTime(simulatedMinutes);
                    emergency.setStatus(EmergencyStatus.COMPLETED);

                    amb.setStatus(ResourceStatus.AVAILABLE);
                    med.setStatus(ResourceStatus.AVAILABLE);

                    log("✔ Emergencia " + emergency.getId() +
                            " RESUELTA — Tiempo total simulado: " + simulatedMinutes + " min\n");

                } catch (Exception ignored) {}
            }

            log("✖ Dispatcher detenido.");
        });

        dispatcherThread.start();
    }
    /** DETENER SIMULADOR AUTOMÁTICO */
    public void stopEmergencySimulator() {
        simulationRunning.set(false);
        if (simulatorThread != null) simulatorThread.interrupt();
    }

    /** DETENER DESPACHADOR */
    public void stopDispatcher() {
        if (dispatcherThread != null) dispatcherThread.interrupt();
    }

    /** LOG EN CONSOLA Y VENTANA */
    public void log(String msg) {
        System.out.println(msg);
        if (simulationWindow != null) simulationWindow.appendLog(msg);
    }

    /** Llamado desde la UI */
    public void stopSimulationFromUI() {
        stopEmergencySimulator();
        stopDispatcher();
    }
}

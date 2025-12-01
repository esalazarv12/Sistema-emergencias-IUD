package org.iudigital.emergencies;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Emergency.java
 */
public class Emergency implements Comparable<Emergency> {

    private final int id;
    private final EmergencySeverity severity;
    private final String location;
    private final String description;
    private final LocalDateTime createdAt;
    private volatile EmergencyStatus status;
    private volatile int assignedAmbulanced = -1;
    private volatile int assignedMedicalTeam = -1;

    // Bonus para prioridad (incrementos cuando la emergencia espera demasiado)
    private final AtomicInteger waitTimeBonus = new AtomicInteger(0);

    // Nuevo: tiempo simulado que tardó la atención (en minutos)
    private volatile int simulatedTime = 0;

    public Emergency(int id, EmergencySeverity severity, String location, String description) {
        this.id = id;
        this.severity = severity;
        this.location = location;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.status = EmergencyStatus.RECEIVED;
    }

    /* Getters básicos */
    public int getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    public EmergencySeverity getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public EmergencyStatus getStatus() {
        return status;
    }

    public int getAssignedAmbulanced() {
        return assignedAmbulanced;
    }

    public int getAssignedMedicalTeam() {
        return assignedMedicalTeam;
    }

    public void setStatus(EmergencyStatus status) {
        this.status = status;
    }

    public void assignResources(int ambulanceId, int medicalTeamId) {
        this.assignedAmbulanced = ambulanceId;
        this.assignedMedicalTeam = medicalTeamId;
    }

    public void incrementWaitTime() {
        waitTimeBonus.addAndGet(10);
    }

    /**
     * Retorna el tiempo transcurrido desde la creación hasta ahora (en minutos reales).
     */
    public long getElapsedTimeInMinutes() {
        return ChronoUnit.MINUTES.between(createdAt, LocalDateTime.now());
    }

    /**
     * Tiempo simulado que tardó la atención (en minutos).
     */
    public int getSimulatedTime() {
        return simulatedTime;
    }

    public void setSimulatedTime(int minutes) {
        this.simulatedTime = minutes;
    }

    /**
     * Prioridad total = prioridad por severidad + bonus por espera.
     */
    public int getTotalPriority() {
        return severity.getPriority() + waitTimeBonus.get();
    }

    @Override
    public int compareTo(Emergency other) {
        int priorityComparison = Integer.compare(other.getTotalPriority(), this.getTotalPriority());
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        return this.createdAt.compareTo(other.createdAt);
    }

    @Override
     public String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append("Emergency{")
          .append("id=").append(id)
          .append(", severity=").append(severity)
          .append(", location='").append(location).append('\'')
          .append(", description='").append(description).append('\'')
          .append(", createdAt=").append(createdAt)
          .append(", status=").append(status)
          .append(", priority=").append(getTotalPriority());

        long elapsed = getElapsedTimeInMinutes();

        // Mostrar elapsedTime solo si ES > 0
        if (elapsed > 0) {
            sb.append(", elapsedTime=").append(elapsed).append("min");
        }

        // Mostrar simulatedTime solo si ya fue atendida
        if (status == EmergencyStatus.COMPLETED && simulatedTime > 0) {
            sb.append(", simulatedTime=").append(simulatedTime).append("min");
        }

        sb.append('}');

        return sb.toString();
    }
}

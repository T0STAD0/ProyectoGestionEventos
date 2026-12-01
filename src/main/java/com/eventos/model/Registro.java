package com.eventos.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Registro implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter VISTA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int usuarioId;
    private int sesionId;
    private LocalDateTime fechaRegistro;
    /** Relación N:1 (poblada en el historial del usuario). */
    private Sesion sesion;

    public Registro() {
    }

    public Registro(int id, int usuarioId, int sesionId, LocalDateTime fechaRegistro) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.sesionId = sesionId;
        this.fechaRegistro = fechaRegistro;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public int getSesionId() { return sesionId; }
    public void setSesionId(int sesionId) { this.sesionId = sesionId; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public Sesion getSesion() { return sesion; }
    public void setSesion(Sesion sesion) { this.sesion = sesion; }

    public String getFechaRegistroFormateada() { return fechaRegistro == null ? "" : fechaRegistro.format(VISTA); }
}

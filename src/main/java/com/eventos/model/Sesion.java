package com.eventos.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Sesion implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter VISTA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private int id;
    private int eventoId;
    private int ponenteId;
    private String titulo;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    private String sala;
    private int cupoMaximo;
    private int cupoActual;
    /** Relaciones N:1 (se llenan con JOIN en las consultas de lectura). */
    private Evento evento;
    private Ponente ponente;

    public Sesion() {
    }

    public Sesion(int id, int eventoId, int ponenteId, String titulo, LocalDateTime inicio,
                  LocalDateTime fin, String sala, int cupoMaximo, int cupoActual) {
        this.id = id;
        this.eventoId = eventoId;
        this.ponenteId = ponenteId;
        this.titulo = titulo;
        this.inicio = inicio;
        this.fin = fin;
        this.sala = sala;
        this.cupoMaximo = cupoMaximo;
        this.cupoActual = cupoActual;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEventoId() { return eventoId; }
    public void setEventoId(int eventoId) { this.eventoId = eventoId; }
    public int getPonenteId() { return ponenteId; }
    public void setPonenteId(int ponenteId) { this.ponenteId = ponenteId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFin() { return fin; }
    public void setFin(LocalDateTime fin) { this.fin = fin; }
    public String getSala() { return sala; }
    public void setSala(String sala) { this.sala = sala; }
    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }
    public int getCupoActual() { return cupoActual; }
    public void setCupoActual(int cupoActual) { this.cupoActual = cupoActual; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public Ponente getPonente() { return ponente; }
    public void setPonente(Ponente ponente) { this.ponente = ponente; }

    public int getCupoDisponible() { return cupoMaximo - cupoActual; }

    // Ayudantes de presentación para JSP/JSTL (fmt no soporta java.time).
    public String getInicioFormateado() { return inicio == null ? "" : inicio.format(VISTA); }
    public String getFinFormateado() { return fin == null ? "" : fin.format(VISTA); }
    public String getInicioInput() { return inicio == null ? "" : inicio.format(INPUT); }
    public String getFinInput() { return fin == null ? "" : fin.format(INPUT); }
}

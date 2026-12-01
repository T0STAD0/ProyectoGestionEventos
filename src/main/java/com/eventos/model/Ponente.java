package com.eventos.model;

import java.io.Serializable;

public class Ponente implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private String email;
    private String institucion;
    private String biografia;

    public Ponente() {
    }

    public Ponente(int id, String nombre, String email, String institucion, String biografia) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.institucion = institucion;
        this.biografia = biografia;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getInstitucion() { return institucion; }
    public void setInstitucion(String institucion) { this.institucion = institucion; }
    public String getBiografia() { return biografia; }
    public void setBiografia(String biografia) { this.biografia = biografia; }
}

package com.alejandria.model;

import jakarta.persistence.*;

@Entity
@Table(name = "revista")
@DiscriminatorValue("REVISTA")
public class Revista extends Libro {

    @Column(nullable = false, length = 100)
    private String tematica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Periodicidad periodicidad;

    public String getTematica() {
        return tematica;
    }

    public void setTematica(String tematica) {
        this.tematica = tematica;
    }

    public Periodicidad getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(Periodicidad periodicidad) {
        this.periodicidad = periodicidad;
    }

}

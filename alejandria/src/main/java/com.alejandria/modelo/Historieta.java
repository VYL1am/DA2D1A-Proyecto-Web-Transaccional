package com.alejandria.model;

import jakarta.persistence.*;

@Entity
@Table(name = "historieta")
public abstract class Historieta extends Libro {

    @Column(name = "numero_volumenes", nullable = false)
    private int numeroVolumenes;

    public int getNumeroVolumenes() {
        return numeroVolumenes;
    }

    public void setNumeroVolumenes(int numeroVolumenes) {
        this.numeroVolumenes = numeroVolumenes;
    }

}

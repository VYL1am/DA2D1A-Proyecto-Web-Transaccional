package com.alejandria.model;

import jakarta.persistence.*;

@Entity
@Table(name = "novela")
@DiscriminatorValue("NOVELA")
public class Novela extends Libro {

    @Column(length = 50)
    private String edicion;

    @Column(name = "idioma_original", nullable = false, length = 50)
    private String idiomaOriginal;

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public String getIdiomaOriginal() {
        return idiomaOriginal;
    }

    public void setIdiomaOriginal(String idiomaOriginal) {
        this.idiomaOriginal = idiomaOriginal;
    }

}

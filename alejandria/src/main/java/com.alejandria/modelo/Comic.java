package com.alejandria.model;

import jakarta.persistence.*;

@Entity
@Table(name = "comic")
@DiscriminatorValue("COMIC")
public class Comic extends Historieta {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Universo universo;

    public Universo getUniverso() {
        return universo;
    }

    public void setUniverso(Universo universo) {
        this.universo = universo;
    }

}

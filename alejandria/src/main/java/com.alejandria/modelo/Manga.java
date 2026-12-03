package com.alejandria.model;

import jakarta.persistence.*;

@Entity
@Table(name = "manga")
@DiscriminatorValue("MANGA")
public class Manga extends Historieta {

    @Enumerated(EnumType.STRING)
    @Column(name = "genero_manga", nullable = false)
    private GeneroManga generoManga;

    public GeneroManga getGeneroManga() {
        return generoManga;
    }

    public void setGeneroManga(GeneroManga generoManga) {
        this.generoManga = generoManga;
    }

}

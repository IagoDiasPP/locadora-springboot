package util;

import Spring.Model.Filme;

public class FilmeCreator {

    public static Filme createFilmeToBeSaved(){
        return Filme.builder()
                .name("Ocupado")
                .build();
    }

    public static Filme createValidFilme(){
        return Filme.builder()
                .name("Ocupado")
                .id(1L)
                .build();
    }

    public static Filme createValidUpdatedFilme(){
        return Filme.builder()
                .name("Ocupado 2")
                .id(1L)
                .build();
    }
}

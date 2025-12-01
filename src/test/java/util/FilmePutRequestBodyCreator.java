package util;

import Spring.requests.FilmePostRequestBody;
import Spring.requests.FilmePutRequestBody;

public class FilmePutRequestBodyCreator {
    public static FilmePutRequestBody createFilmePutRequestBody(){
        return FilmePutRequestBody.builder()
                .name(FilmeCreator.createValidUpdatedFilme().getName())
                .build();
    }
}

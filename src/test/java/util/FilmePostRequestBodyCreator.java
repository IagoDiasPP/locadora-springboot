package util;

import Spring.Model.Filme;
import Spring.requests.FilmePostRequestBody;

public class FilmePostRequestBodyCreator {
    public static FilmePostRequestBody createFilmePostRequestBody(){
        return FilmePostRequestBody.builder()
                .name(FilmeCreator.createFilmeToBeSaved().getName())
                .build();
    }
}

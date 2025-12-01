package Spring.mapper;

import Spring.Model.Filme;
import Spring.requests.FilmePostRequestBody;
import Spring.requests.FilmePutRequestBody;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public abstract class FilmeMapper {

    public static final FilmeMapper INSTANCE = Mappers.getMapper(FilmeMapper.class);

    public abstract Filme toFilme(FilmePostRequestBody filmePostRequestBody);

    public abstract Filme toFilme(FilmePutRequestBody filmePutRequestBody);
}

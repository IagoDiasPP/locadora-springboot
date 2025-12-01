package Spring.Service;

import Spring.Model.Filme;
import Spring.Repository.FilmeRepository;
import Spring.exeption.BadRequestException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import util.FilmeCreator;
import util.FilmePostRequestBodyCreator;
import util.FilmePutRequestBodyCreator;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
class FilmeServiceTest {
    @InjectMocks
    private FilmeService filmeService;

    @Mock
    private FilmeRepository filmeRepositoryMock;

    @BeforeEach
    void setUp(){
        PageImpl<Filme> filmePage = new PageImpl<>(List.of(FilmeCreator.createValidFilme()));
        BDDMockito.when(filmeRepositoryMock.findAll(ArgumentMatchers.any(PageRequest.class)))
                .thenReturn(filmePage);

        BDDMockito.when(filmeRepositoryMock.findAll())
                .thenReturn(List.of(FilmeCreator.createValidFilme()));

        BDDMockito.when(filmeRepositoryMock.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.of(FilmeCreator.createValidFilme()));

        BDDMockito.when(filmeRepositoryMock.findByNameContainingIgnoreCase(ArgumentMatchers.anyString()))
                .thenReturn(List.of(FilmeCreator.createValidFilme()));


        BDDMockito.when(filmeRepositoryMock.save(ArgumentMatchers.any(Filme.class)))
                .thenReturn(FilmeCreator.createValidFilme());

        BDDMockito.doNothing().when(filmeRepositoryMock).delete(ArgumentMatchers.any(Filme.class));

    }


    @Test
    @DisplayName("findByIdOrThrowRequestException retorna Filme quando bem-sucedido")
    void findByIdOrThrowRequestException_ReturnsFilme_WhenSuccessful(){
        Long expectedId = FilmeCreator.createValidFilme().getId();

        Filme filme = filmeService.findByIdOrThrowRequestException(1L);

        Assertions.assertThat(filme).isNotNull();


        Assertions.assertThat(filme.getId()).isNotNull().isEqualTo(expectedId);
    }

    @Test
    @DisplayName("findByName retorna uma lista de Filmes quando bem-sucedido")
    void findByName_ReturnsListOfFilme_WhenSuccessful(){
        String expectedName = FilmeCreator.createValidFilme().getName();

        List<Filme> filmes = filmeService.findByName("filme");

        Assertions.assertThat(filmes)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(filmes.get(0).getName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("findByName retorna uma lista vazia de Filmes quando não encontrado")
    void findByName_ReturnsEmptyListOfFilme_WhenFilmeIsNotFound(){
        BDDMockito.when(filmeRepositoryMock.findByNameContainingIgnoreCase(ArgumentMatchers.anyString()))
                .thenReturn(Collections.emptyList());



        List<Filme> filmes = filmeService.findByName("filme");

        Assertions.assertThat(filmes)
                .isNotNull()
                .isEmpty();

    }

    @Test
    @DisplayName("save retorna Filme quando bem-sucedido")
    void save_ReturnsFilme_WhenSuccessful(){

        Filme filme = filmeService.save(FilmePostRequestBodyCreator.createFilmePostRequestBody());

        Assertions.assertThat(filme).isNotNull().isEqualTo(FilmeCreator.createValidFilme());

    }

    @Test
    @DisplayName("replace atualiza Filme quando bem-sucedido")
    void replace_UpdatesFilme_WhenSuccessful(){

        Assertions.assertThatCode(() ->
                filmeService.replace(1L, FilmePutRequestBodyCreator.createFilmePutRequestBody())
        ).doesNotThrowAnyException();


    }

    @Test
    @DisplayName("delete remove Filme quando bem-sucedido")
    void delete_RemovesFilme_WhenSuccessful(){

        Assertions.assertThatCode(() -> filmeService.delete(1))
                .doesNotThrowAnyException();

    }

    @Test
    @DisplayName("findByIdOrThrowRequestException lança BadRequestException quando Filme não é encontrado")
    void findByIdOrThrowRequestException_throwsBadRequestException_WhenFilmeIsNotFound(){
        BDDMockito.when(filmeRepositoryMock.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> filmeService.findByIdOrThrowRequestException(1))
                .isInstanceOf(BadRequestException.class);

    }
}
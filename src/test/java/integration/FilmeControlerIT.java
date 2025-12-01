package integration;

import Spring.Model.Filme;
import Spring.Repository.FilmeRepository;
import Spring.requests.FilmePostRequestBody;
import Spring.wrapper.PageableResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import util.FilmeCreator;
import util.FilmePostRequestBodyCreator;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class FilmeControlerIT {
    @Autowired
    private TestRestTemplate testRestTemplate;
    @LocalServerPort
    private int port;
    @Autowired
    private FilmeRepository filmeRepository;
    @Test
    @DisplayName("List returns list of anime inside page object when successful")
    void list_ReturnsListOfFilemesInsidePageObject_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        String expectedName = savedFilme.getName();

        PageableResponse<Filme> filmePage = testRestTemplate.exchange("/animes", HttpMethod.GET, null,
                new ParameterizedTypeReference<PageableResponse<Filme>>() {
                }).getBody();

        Assertions.assertThat(filmePage).isNotNull();

        Assertions.assertThat(filmePage.toList())
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(filmePage.toList().get(0).getName()).isEqualTo(expectedName);

    }

    @Test
    @DisplayName("ListAll returns list of anime when successful")
    void listAll_ReturnsListOfFilemest_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        String expectedName = savedFilme.getName();

        List<Filme> filmes = testRestTemplate.exchange("/animes/all", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Filme>>() {
                }).getBody();

        Assertions.assertThat(filmes)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(filmes.get(0).getName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("FindById returns filme when successful")
    void findById_ReturnsFilme_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        Long expectedId = savedFilme.getId();

        Filme filme = testRestTemplate.getForObject("/animes/{id})",Filme.class,expectedId);

        Assertions.assertThat(filme).isNotNull();


        Assertions.assertThat(filme.getId()).isNotNull().isEqualTo(expectedId);
    }

    @Test
    @DisplayName("FindByName returns a List of filme when successful")
    void findByName_ReturnsListOfFilme_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        String expectedName = savedFilme.getName();

        String url = String.format("/filmes/find?name=%s",expectedName);

        List<Filme> filmes = testRestTemplate.exchange(url, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Filme>>() {
                }).getBody();

        Assertions.assertThat(filmes)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(filmes.get(0).getName()).isEqualTo(expectedName);
    }

    @Test
    @DisplayName("FindByName returns an empty List of filme when is not found")
    void findByName_ReturnsEmptyListOfFilme_WhenFilmeIsNotFound(){
        List<Filme> filmes = testRestTemplate.exchange("/filmes/find?name=db2", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Filme>>() {
                }).getBody();

        Assertions.assertThat(filmes)
                .isNotNull()
                .isEmpty();

    }

    @Test
    @DisplayName("save returns filme when successful")
    void save_ReturnsFilme_WhenSuccessful(){
        FilmePostRequestBody filmePostRequestBody = FilmePostRequestBodyCreator.createFilmePostRequestBody();

        ResponseEntity<Filme> filmeResponseEntity = testRestTemplate.postForEntity("/filmes", filmePostRequestBody, Filme.class);

        Assertions.assertThat(filmeResponseEntity).isNotNull();
        Assertions.assertThat(filmeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(filmeResponseEntity.getBody()).isNotNull();
        Assertions.assertThat(filmeResponseEntity.getBody().getId()).isNotNull();

    }

    @Test
    @DisplayName("replace update filme when successful")
    void replace_UpdatesFilme_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        savedFilme.setName("new name");

        ResponseEntity<Void> filmeResponseEntity = testRestTemplate.exchange("/filmes",
                HttpMethod.PUT,new HttpEntity<>(savedFilme), Void.class);

        Assertions.assertThat(filmeResponseEntity).isNotNull();

        Assertions.assertThat(filmeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

    }

    @Test
    @DisplayName("delete removes filme when successful")
    void delete_RemovesFilme_WhenSuccessful(){
        Filme savedFilme = filmeRepository.save(FilmeCreator.createFilmeToBeSaved());

        ResponseEntity<Void> filmeResponseEntity = testRestTemplate.exchange("/filmes/{id}",
                HttpMethod.DELETE,null,Void.class, savedFilme.getId());

        Assertions.assertThat(filmeResponseEntity).isNotNull();

        Assertions.assertThat(filmeResponseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}



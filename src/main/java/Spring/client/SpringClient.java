package Spring.client;

import Spring.Model.Filme;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Log4j2
public class SpringClient {
    public static void main(String[] args) {
        ResponseEntity<Filme> entity = new RestTemplate().getForEntity("http://localhost:8080/filmes/id/{id}", Filme.class, 2);
        log.info(entity);

        Filme object = new RestTemplate().getForObject("http://localhost:8080/filmes/id/{id}", Filme.class, 2);

        log.info(object);

        Filme[] filmes = new RestTemplate().getForObject("http://localhost:8080/filmes/all", Filme[].class);

        log.info(Arrays.toString(filmes));

        ResponseEntity<List<Filme>> exchange = new RestTemplate().exchange("http://localhost:8080/filmes/all", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Filme>>() {
                });

        log.info(exchange.getBody());

//        Filme Predestinado = Filme.builder().name("Predestinado").build();
//        Filme predestinadoSave = new RestTemplate().postForObject("http://localhost:8080/filmes/", Predestinado, Filme.class);
//
//        log.info("Saved anime {}", predestinadoSave);

        Filme War = Filme.builder().name("War").build();
        ResponseEntity<Filme> warSaved = new RestTemplate().exchange(
                "http://localhost:8080/filmes/",
                HttpMethod.POST,
                new HttpEntity<>(War, createJsonHeader()),
                Filme.class);

        log.info("saved anime {}", warSaved);

        Filme filmeToBeUpdated = warSaved.getBody();
        filmeToBeUpdated.setName("War 2");

        ResponseEntity<Void> warUpdate = new RestTemplate().exchange(
                "http://localhost:8080/filmes/",
                HttpMethod.PUT,
                new HttpEntity<>(filmeToBeUpdated, createJsonHeader()),
                Void.class);

        log.info(filmeToBeUpdated);

        ResponseEntity<Void> warDelet = new RestTemplate().exchange(
                "http://localhost:8080/filmes/{id}",
                HttpMethod.DELETE,
                null,
                Void.class,
                filmeToBeUpdated.getId());

        log.info(warDelet);
    }

    
    private static HttpHeaders createJsonHeader(){
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        return httpHeaders;
        }
    }


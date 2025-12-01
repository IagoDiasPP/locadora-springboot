package Spring.Controller;

import Spring.Model.Filme;
import Spring.Service.FilmeService;
import Spring.requests.FilmePostRequestBody;
import Spring.requests.FilmePutRequestBody;
import Spring.util.DateUtil;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("filmes")
@Log4j2
@AllArgsConstructor
public class FilmeController {
    private final DateUtil dateUtil;
    private final FilmeService filmeService;


    @GetMapping(path = "/all")
    public ResponseEntity<List<Filme>>listAll(){
        log.info(dateUtil.formatLocalDateTimeToDatebaseStyle(LocalDateTime.now()));
        return ResponseEntity.ok(filmeService.listAll());
    }

    @GetMapping(path = "id/{id}")
    public ResponseEntity<Filme> findById(@PathVariable long id) {
        return ResponseEntity.ok(filmeService.findByIdOrThrowRequestException(id));
    }

    @GetMapping(path = "name/{name}")
    public ResponseEntity<List<Filme>> findByName(@PathVariable String name ) {
        return ResponseEntity.ok(filmeService.findByName(name));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Filme> save(@RequestBody @Valid FilmePostRequestBody filmePostRequestBody){
        return new ResponseEntity<>(filmeService.save(filmePostRequestBody), HttpStatus.CREATED);
    }
    @DeleteMapping (path = "/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        filmeService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> replace(@PathVariable Long id,
                                        @RequestBody FilmePutRequestBody body){
        filmeService.replace(id, body);
        return ResponseEntity.noContent().build();
    }

}

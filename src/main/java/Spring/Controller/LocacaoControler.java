package Spring.Controller;

import Spring.Model.Filme;
import Spring.Model.Locacao;
import Spring.Service.LocacaoService;
import Spring.requests.LocacaoPostRequestBody;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("locacao")
@Log4j2
@AllArgsConstructor
public class LocacaoControler {
    public final LocacaoService locacaoService;

    @PostMapping
    public ResponseEntity<Locacao> alugar(@RequestBody LocacaoPostRequestBody body) {
        Locacao locacao = locacaoService.alugar(body.getIdCliente(), body.getIdFilme());
        return new ResponseEntity<>(locacao, HttpStatus.CREATED);
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<Filme>> filmesDisponiveis() {
        return ResponseEntity.ok(locacaoService.filmeDisponivel());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Locacao> devolucao(@PathVariable Long id) {
        Locacao devolucao = locacaoService.devolucao(id);
        return ResponseEntity.ok(devolucao);
    }

    @GetMapping
    public ResponseEntity<List<Locacao>> listAll() {
        return ResponseEntity.ok(locacaoService.listAll());
    }
}

package Spring.Controller;


import Spring.Model.Cliente;
import Spring.Service.ClienteService;
import Spring.Service.FilmeService;
import Spring.requests.ClientePostRequestBody;
import Spring.requests.ClientePutRequestBody;
import jakarta.validation.Path;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("clientes")
@Log4j2
@AllArgsConstructor
public class ClienteController {
    private final ClienteService clienteService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping ()
    public ResponseEntity<Cliente> save(@RequestBody @Valid ClientePostRequestBody clientePostRequestBody) {
        return new ResponseEntity<>(clienteService.save(clientePostRequestBody), HttpStatus.CREATED);

    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> delet(@PathVariable Long id) {
        clienteService.delet(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);

    }

    @GetMapping(path = "/id/{id}")
    public ResponseEntity<Cliente> findById(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.findByIdOrThrowRequestException(id));

    }

    @GetMapping(path = "/name/{name}")
    public ResponseEntity<List<Cliente>> findByName(@PathVariable String name){
        return ResponseEntity.ok(clienteService.findByName(name));
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<Void> replace (@PathVariable Long id,
                                         @RequestBody ClientePutRequestBody clientePutRequestBody){

        clienteService.replace(id, clientePutRequestBody);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping(path = "/all")
    public ResponseEntity<List<Cliente>> listAll(){
        return ResponseEntity.ok(clienteService.listAll());
    }

}

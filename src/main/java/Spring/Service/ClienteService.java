package Spring.Service;

import Spring.Model.Cliente;
import Spring.Repository.ClienteRepository;
import Spring.exeption.BadRequestException;
import Spring.mapper.ClienteMapper;
import Spring.requests.ClientePostRequestBody;
import Spring.requests.ClientePutRequestBody;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
 @Service
 @Data
 @RequiredArgsConstructor

public class ClienteService {

    private final ClienteRepository clienteRepository;


    public Cliente save(ClientePostRequestBody clientePostRequestBody) {
        return clienteRepository.save(ClienteMapper.INSTANCE.toCliente(clientePostRequestBody));
    }

    public void delet(Long id) {
        clienteRepository.delete(findByIdOrThrowRequestException(id));
    }

    public Cliente findByIdOrThrowRequestException(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Cliente não encontrado"));
    }

    public List<Cliente> findByName(String name) {
        return clienteRepository.findByNameContainingIgnoreCase(name);
    }

    public void replace(Long id, ClientePutRequestBody clientePutRequestBody) {
        Cliente clienteSalvo = findByIdOrThrowRequestException(id);

        clienteSalvo.setName(clientePutRequestBody.getName());
        clienteSalvo.setIdade(clientePutRequestBody.getIdade());

        clienteRepository.save(clienteSalvo);
    }

    public List<Cliente> listAll() {
        return clienteRepository.findAll();
    }
}

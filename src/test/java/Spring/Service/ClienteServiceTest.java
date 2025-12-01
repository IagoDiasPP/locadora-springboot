package Spring.Service;

import Spring.Model.Cliente;
import Spring.Repository.ClienteRepository;
import Spring.exeption.BadRequestException;
import Spring.requests.ClientePostRequestBody;
import Spring.requests.ClientePutRequestBody;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


@ExtendWith(SpringExtension.class)
class ClienteServiceTest {

    @InjectMocks
    private ClienteService clienteService;

    @Mock
    private ClienteRepository clienteRepositoryMock;

    private Cliente clienteValido;

    @BeforeEach
    void setUp() {
        clienteValido = new Cliente(1L, "Joao", 30);

        PageImpl<Cliente> clientePage = new PageImpl<>(List.of(clienteValido));

        BDDMockito.when(clienteRepositoryMock.findAll(ArgumentMatchers.any(PageRequest.class)))
                .thenReturn(clientePage);

        BDDMockito.when(clienteRepositoryMock.findAll())
                .thenReturn(List.of(clienteValido));

        BDDMockito.when(clienteRepositoryMock.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.of(clienteValido));

        BDDMockito.when(clienteRepositoryMock.findByNameContainingIgnoreCase(ArgumentMatchers.anyString()))
                .thenReturn(List.of(clienteValido));

        BDDMockito.when(clienteRepositoryMock.save(ArgumentMatchers.any(Cliente.class)))
                .thenReturn(clienteValido);

        BDDMockito.doNothing().when(clienteRepositoryMock)
                .delete(ArgumentMatchers.any(Cliente.class));
    }

    @Test
    @DisplayName("findByIdOrThrowRequestException deve retornar Cliente quando for bem-sucedido")
    void findByIdOrThrowRequestException_ReturnsCliente_WhenSuccessful() {
        Cliente cliente = clienteService.findByIdOrThrowRequestException(1L);

        Assertions.assertThat(cliente).isNotNull();
        Assertions.assertThat(cliente.getId()).isEqualTo(clienteValido.getId());
    }

    @Test
    @DisplayName("findByName retorna uma lista de resultados quando bem-sucedido")
    void findByName_ReturnsList_WhenSuccessful() {
        List<Cliente> clientes = clienteService.findByName("joao");

        Assertions.assertThat(clientes)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1);
    }

    @Test
    @DisplayName("findByName retorna vazio quando nenhum é encontrado")
    void findByName_ReturnsEmpty_WhenNotFound() {
        BDDMockito.when(clienteRepositoryMock.findByNameContainingIgnoreCase(ArgumentMatchers.anyString()))
                .thenReturn(Collections.emptyList());

        List<Cliente> clientes = clienteService.findByName("joao");

        Assertions.assertThat(clientes)
                .isNotNull()
                .isEmpty();
    }

    @Test
    @DisplayName("save retorna Cliente quando bem-sucedido")
    void save_ReturnsCliente_WhenSuccessful() {
        ClientePostRequestBody clienteParaSalvar = new ClientePostRequestBody();
        clienteParaSalvar.setName("Joao");
        clienteParaSalvar.setIdade(30);

        Cliente salvo = clienteService.save(clienteParaSalvar);

        Assertions.assertThat(salvo).isNotNull();
        Assertions.assertThat(salvo.getName()).isEqualTo(clienteValido.getName());
    }


    @Test
    @DisplayName("replace atualiza Cliente quando bem-sucedido")
    void replace_UpdatesCliente_WhenSuccessful() {
        ClientePutRequestBody clienteParaReplace = new ClientePutRequestBody();
        clienteParaReplace.setName("Joao");
        clienteParaReplace.setIdade(30);

        Assertions.assertThatCode(() ->
                clienteService.replace(1L, clienteParaReplace)
        ).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("delet remove Cliente quando bem-sucedido")
    void delete_RemovesCliente_WhenSuccessful() {
        Assertions.assertThatCode(() ->
                clienteService.delet(1L)
        ).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("findByIdOrThrowRequestException lança BadRequestException quando não encontrado")
    void findByIdOrThrowRequestException_ThrowsException_WhenNotFound() {
        BDDMockito.when(clienteRepositoryMock.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() ->
                clienteService.findByIdOrThrowRequestException(1L)
        ).isInstanceOf(BadRequestException.class);
    }
}




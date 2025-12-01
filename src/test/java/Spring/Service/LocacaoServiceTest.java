package Spring.Service;

import Spring.CategoriaFilme;
import Spring.Model.Cliente;
import Spring.Model.Filme;
import Spring.Model.Locacao;
import Spring.Repository.ClienteRepository;
import Spring.Repository.FilmeRepository;
import Spring.Repository.LocacaoRepository;
import Spring.exeption.BadRequestException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class LocacaoServiceTest {

    @InjectMocks
    private LocacaoService locacaoService;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private FilmeRepository filmeRepository;

    @Mock
    private LocacaoRepository locacaoRepository;

    private Cliente clienteValido;
    private Filme filmeValido;
    private Locacao locacao;

    @BeforeEach
    void setUp() {
        clienteValido = Cliente.builder()
                .id(1L)
                .name("João")
                .idade(20)
                .build();

        filmeValido = new Filme();
        filmeValido.setId(1L);
        filmeValido.setName("Matrix");
        filmeValido.setQuantidade(10);
        filmeValido.setDisponiveis(5);
        filmeValido.setCategoria(CategoriaFilme.ACAO); // Use seu Enum real
        filmeValido.setIdadeMinima(16);

        locacao = Locacao.builder()
                .id(1L)
                .cliente(clienteValido)
                .filme(filmeValido)
                .devolvido(false)
                .dataLocacao(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("alugar retorna Locacao quando bem-sucedido")
    void alugar_ReturnsLocacao_WhenSuccessful() {

        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido));
        Mockito.when(filmeRepository.findById(1L)).thenReturn(Optional.of(filmeValido));
        Mockito.when(locacaoRepository.save(Mockito.any())).thenReturn(locacao);

        Locacao resultado = locacaoService.alugar(1L, 1L);

        Assertions.assertThat(resultado).isNotNull();
        Assertions.assertThat(resultado.getCliente()).isEqualTo(clienteValido);
        Assertions.assertThat(resultado.getFilme()).isEqualTo(filmeValido);

        Mockito.verify(filmeRepository).save(Mockito.any(Filme.class));
        Mockito.verify(locacaoRepository).save(Mockito.any(Locacao.class));
    }

    @Test
    @DisplayName("alugar lança exceção quando cliente não existe")
    void alugar_ThrowsException_WhenClienteNotFound() {

        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.alugar(1L, 1L))
                .withMessage("Cliente não encontrado");
    }

    @Test
    @DisplayName("alugar lança exceção quando filme não existe")
    void alugar_ThrowsException_WhenFilmeNotFound() {

        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido));
        Mockito.when(filmeRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.alugar(1L, 1L))
                .withMessage("Filme não encontrado");
    }

    @Test
    @DisplayName("alugar lança exceção quando cliente é menor que idade mínima")
    void alugar_ThrowsException_WhenIdadeInsuficiente() {

        clienteValido.setIdade(10); // menor de idade
        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido));
        Mockito.when(filmeRepository.findById(1L)).thenReturn(Optional.of(filmeValido));

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.alugar(1L, 1L))
                .withMessage("O cliente não tem idade suficiente para alugar este filme");
    }

    @Test
    @DisplayName("alugar lança exceção quando não há cópias disponíveis")
    void alugar_ThrowsException_WhenNoCopiesLeft() {

        filmeValido.setDisponiveis(0);

        Mockito.when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteValido));
        Mockito.when(filmeRepository.findById(1L)).thenReturn(Optional.of(filmeValido));

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.alugar(1L, 1L))
                .withMessage("Não há cópias disponíveis para este filme");
    }

    @Test
    @DisplayName("devolucao retorna Locacao quando bem-sucedido")
    void devolucao_ReturnsLocacao_WhenSuccessful() {

        Mockito.when(locacaoRepository.findById(1L)).thenReturn(Optional.of(locacao));
        Mockito.when(locacaoRepository.save(Mockito.any())).thenReturn(locacao);

        Locacao resultado = locacaoService.devolucao(1L);

        Assertions.assertThat(resultado.getDevolvido()).isTrue();
        Assertions.assertThat(resultado.getFilme().getDisponiveis()).isEqualTo(6);

        Mockito.verify(filmeRepository).save(Mockito.any(Filme.class));
        Mockito.verify(locacaoRepository).save(Mockito.any(Locacao.class));
    }

    @Test
    @DisplayName("devolucao lança exceção quando locação não existe")
    void devolucao_ThrowsException_WhenNotFound() {

        Mockito.when(locacaoRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.devolucao(1L))
                .withMessage("Locação não encontrada");
    }

    @Test
    @DisplayName("devolucao lança exceção quando a locação já está devolvida")
    void devolucao_ThrowsException_WhenAlreadyReturned() {

        locacao.setDevolvido(true);

        Mockito.when(locacaoRepository.findById(1L)).thenReturn(Optional.of(locacao));

        Assertions.assertThatExceptionOfType(BadRequestException.class)
                .isThrownBy(() -> locacaoService.devolucao(1L))
                .withMessage("Essa locação já foi devolvida");
    }

    @Test
    @DisplayName("listAll retorna lista de locações")
    void listAll_ReturnsList_WhenSuccessful() {

        Mockito.when(locacaoRepository.findAll()).thenReturn(List.of(locacao));

        List<Locacao> resultado = locacaoService.listAll();

        Assertions.assertThat(resultado).isNotEmpty();
        Assertions.assertThat(resultado.get(0)).isEqualTo(locacao);
    }
}


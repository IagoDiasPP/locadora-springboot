package Spring.Service;

import Spring.Model.Cliente;
import Spring.Model.Filme;
import Spring.Model.Locacao;
import Spring.Repository.ClienteRepository;
import Spring.Repository.FilmeRepository;
import Spring.Repository.LocacaoRepository;
import Spring.exeption.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LocacaoService {
    private final ClienteRepository clienteRepository;
    private final FilmeRepository filmeRepository;
    private final LocacaoRepository locacaoRepository;

    public Locacao alugar(Long idCliente, Long idFilme) {

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new BadRequestException("Cliente não encontrado"));

        Filme filme = filmeRepository.findById(idFilme)
                .orElseThrow(() -> new BadRequestException("Filme não encontrado"));

        if (cliente.getIdade() < filme.getIdadeMinima()) {
            throw new BadRequestException("O cliente não tem idade suficiente para alugar este filme");
        }

        if (filme.getDisponiveis() <= 0) {
            throw new BadRequestException("Não há cópias disponíveis para este filme");
        }


        filme.setDisponiveis(filme.getDisponiveis() - 1);
        filmeRepository.save(filme);


        Locacao locacao = Locacao.builder()
                .cliente(cliente)
                .filme(filme)
                .dataLocacao(LocalDateTime.now())
                .devolvido(false)
                .build();

        return locacaoRepository.save(locacao);
    }

    public  List<Filme> filmeDisponivel(){
    return filmeRepository.findByDisponiveisGreaterThan(0);

    }

    public Locacao devolucao(Long id) {

        Locacao locacao = locacaoRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Locação não encontrada"));

        if (Boolean.TRUE.equals(locacao.getDevolvido())) {
            throw new BadRequestException("Essa locação já foi devolvida");
        }

        locacao.setDevolvido(true);


        Filme filme = locacao.getFilme();
        filme.setDisponiveis(filme.getDisponiveis() + 1);
        filmeRepository.save(filme);


        return locacaoRepository.save(locacao);
    }

    public List<Locacao> listAll() {
        return locacaoRepository.findAll();
    }

}

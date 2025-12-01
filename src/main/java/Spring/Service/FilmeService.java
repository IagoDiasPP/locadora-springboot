package Spring.Service;

import Spring.Model.Filme;
import Spring.Repository.FilmeRepository;
import Spring.exeption.BadRequestException;
import Spring.mapper.FilmeMapper;
import Spring.requests.FilmePostRequestBody;
import Spring.requests.FilmePutRequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FilmeService {

    private final FilmeRepository filmeRepository;

    public List<Filme> listAll() {
        return filmeRepository.findAll();
    }

    public List<Filme> findByName(String name) {
        return filmeRepository.findByNameContainingIgnoreCase(name);
    }

    public Filme findByIdOrThrowRequestException(long id) {
        return filmeRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Filme não encontrado"));
    }

    public Filme save(FilmePostRequestBody filmePostRequestBody) {
      return filmeRepository.save(FilmeMapper.INSTANCE.toFilme(filmePostRequestBody));
    }

    public void delete(long id) {
        filmeRepository.delete(findByIdOrThrowRequestException(id));
    }

    public void replace(Long id, FilmePutRequestBody body) {

        Filme filmeSalvo = findByIdOrThrowRequestException(id);

        int quantidadeAtual = filmeSalvo.getQuantidade();
        int novaQuantidade = body.getQuantidade();
        int disponiveisAtuais = filmeSalvo.getDisponiveis();

        int diferenca = novaQuantidade - quantidadeAtual;

        // Redução de estoque
        if (diferenca < 0) {
            int remover = Math.abs(diferenca);

            if (remover > disponiveisAtuais) {
                throw new BadRequestException(
                        "Operação inválida: tentando reduzir " + remover +
                                " unidades, mas só " + disponiveisAtuais + " estão disponíveis (há unidades alugadas)."
                );
            }

            filmeSalvo.setDisponiveis(disponiveisAtuais - remover);
        }

        // Aumento de estoque
        if (diferenca > 0) {
            filmeSalvo.setDisponiveis(disponiveisAtuais + diferenca);
        }

        filmeSalvo.setQuantidade(novaQuantidade);
        filmeSalvo.setName(body.getName());
        filmeSalvo.setCategoria(body.getCategoria());
        filmeSalvo.setIdadeMinima(body.getIdadeMinima());

        filmeRepository.save(filmeSalvo);
    }

}




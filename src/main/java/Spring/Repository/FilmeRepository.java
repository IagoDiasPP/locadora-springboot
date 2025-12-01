package Spring.Repository;

import Spring.Model.Filme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilmeRepository extends JpaRepository<Filme, Long> {

    List<Filme> findByNameContainingIgnoreCase(String name);
    List<Filme> findByDisponiveisGreaterThan(int valor);


}

package Spring.requests;

import Spring.CategoriaFilme;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FilmePostRequestBody {
    @NotBlank (message = "The filme name cannot be empty or null")
    private String name;
    private int quantidade;
    private CategoriaFilme categoria;
    private int idadeMinima;
}

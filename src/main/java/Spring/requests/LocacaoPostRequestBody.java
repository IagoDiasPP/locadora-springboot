package Spring.requests;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LocacaoPostRequestBody {

    @NotNull(message = "O id do cliente é obrigatório")
    private Long idCliente;

    @NotNull(message = "O id do filme é obrigatório")
    private Long idFilme;

}

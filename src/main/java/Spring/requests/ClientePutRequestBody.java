package Spring.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor

    public class ClientePutRequestBody {

        private int id;

        @NotBlank(message = "The filme name cannot be empty or null")
        private String name;
        private  int idade;
}

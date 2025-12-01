package Spring.exeption;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class ValidationExeptionDetails extends ExeptionDetails {
    private final String fields;
    private final String fildsMessage;
}

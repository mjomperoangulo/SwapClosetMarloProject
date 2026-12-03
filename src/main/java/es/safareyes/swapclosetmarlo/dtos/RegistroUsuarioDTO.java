package es.safareyes.swapclosetmarlo.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegistroUsuarioDTO {

    @NotBlank
    private String nombre;
    @NotBlank
    private String contraseña;
}

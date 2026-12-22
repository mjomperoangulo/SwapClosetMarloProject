package es.safareyes.swapclosetmarlo.dtos;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LoginUsuarioDTO {
private String nombre;

//Para que java reciba del dto get contraseña.
@JsonProperty("password")
private String contraseña;

}

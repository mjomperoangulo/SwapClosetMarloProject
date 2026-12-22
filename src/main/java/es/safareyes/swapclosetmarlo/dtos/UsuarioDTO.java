package es.safareyes.swapclosetmarlo.dtos;


import es.safareyes.swapclosetmarlo.modelos.Rol;
import lombok.Data;


@Data
public class UsuarioDTO {

    private Integer id;


    private String nombre;


    private Rol rol;

    private Integer idPerfil;


}

package es.safareyes.swapclosetmarlo.dtos;


import lombok.Data;

import java.sql.Timestamp;
import java.util.Set;

import es.safareyes.swapclosetmarlo.errores.validaciones.EdadMinima;
@Data
public class PerfilRequestDTO {



    private String apellido1;

    private String apellido2;

    private String ciudad;

    private String nombre;

    @EdadMinima
    private Timestamp fechanacimiento;

    private String talla;

    private String email;

    private Set<Integer> estilos;
}

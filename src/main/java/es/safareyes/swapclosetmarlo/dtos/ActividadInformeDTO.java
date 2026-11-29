package es.safareyes.swapclosetmarlo.dtos;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Data
public class ActividadInformeDTO {

    private Integer anio;
    private Integer mes;
    private Integer idCategoria;
    private String nombreCategoria;

    private Long publicaciones;
    private Long intercambios;
    private Long prestamos;
}


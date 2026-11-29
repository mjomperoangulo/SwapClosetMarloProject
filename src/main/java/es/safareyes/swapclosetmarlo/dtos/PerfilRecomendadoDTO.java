package es.safareyes.swapclosetmarlo.dtos;

import lombok.Data;

@Data
public class PerfilRecomendadoDTO {

    private Integer id;
    private String nombre;
    private String apellido1;
    private Long estilosComunes;
    private Double reputacionMedia;
    private Long numeroValoraciones;
}

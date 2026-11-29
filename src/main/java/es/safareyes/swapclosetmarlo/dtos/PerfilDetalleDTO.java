package es.safareyes.swapclosetmarlo.dtos;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class PerfilDetalleDTO {
    private Integer id;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private String ciudad;
    private Double reputacion;

    private String Talla;
    private Set<EstilosResponseDTO> estilos;

    private List<PrendaPerfilDTO> prendas;
}

package es.safareyes.swapclosetmarlo.dtos;

import es.safareyes.swapclosetmarlo.modelos.Estado;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PrendaResponseDTO {
    private Integer id;
    private Estado estado;
    private String nombre;
    private String talla;
    private String marca;
    private Integer tipo;
    private Date fechaPublicacion;
    private List<FotoPrendaResponseDTO> fotos;
}

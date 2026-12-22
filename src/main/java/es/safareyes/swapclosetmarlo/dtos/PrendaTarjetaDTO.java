package es.safareyes.swapclosetmarlo.dtos;

import es.safareyes.swapclosetmarlo.modelos.Estado;
import es.safareyes.swapclosetmarlo.repositorios.FotoPrendaView;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PrendaTarjetaDTO {

    private Integer id;
    private String nombre;
    private String talla;
    private String marca;
    private Integer tipo;
    private Estado estado;
    private Date fechaPublicacion;
    private List<FotoPrendaView> fotos;
}

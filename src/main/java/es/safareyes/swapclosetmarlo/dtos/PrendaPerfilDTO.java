package es.safareyes.swapclosetmarlo.dtos;

import lombok.Data;

import java.util.Date;

@Data
public class PrendaPerfilDTO {

    private Integer id;
    private String nombre;
    private String talla;
    private String marca;
    private Integer tipo;
    private String estado;
    private Date fechaPublicacion;
}
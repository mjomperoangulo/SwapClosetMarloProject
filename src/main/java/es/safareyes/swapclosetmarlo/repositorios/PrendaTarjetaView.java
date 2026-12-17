package es.safareyes.swapclosetmarlo.repositorios;


import es.safareyes.swapclosetmarlo.modelos.Estado;

import java.util.Date;
import java.util.List;

public interface PrendaTarjetaView {

    Integer getId();

    String getNombre();

    String getTalla();

    String getMarca();

    Integer getTipo();

    Estado getEstado();

    Date getFechaPublicacion();

    List<FotoPrendaView> getFotos();
}

package es.safareyes.swapclosetmarlo.repositorios;

public interface ActividadInformeView {
    Integer getAnio();
    Integer getMes();
    Integer getIdCategoria();
    String getNombreCategoria();

    Long getPublicaciones();
    Long getIntercambios();
    Long getPrestamos();
}

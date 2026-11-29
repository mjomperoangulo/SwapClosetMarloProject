package es.safareyes.swapclosetmarlo.errores;

public class PrendaNoAutorizada extends RuntimeException {
    public PrendaNoAutorizada(String message) {
        super(message);
    }
}

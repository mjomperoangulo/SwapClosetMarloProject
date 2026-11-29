package es.safareyes.swapclosetmarlo.repositorios;

import es.safareyes.swapclosetmarlo.modelos.Valoraciones;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IValoracionesRepository extends JpaRepository<Valoraciones, Integer> {

    boolean existsBySolicitud_IdAndValorador_Id(Integer idSolicitud, Integer idPerfil);

    List<Valoraciones> findByValorado_Id(Integer idPerfil);


}

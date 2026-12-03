package es.safareyes.swapclosetmarlo.repositorios;

import es.safareyes.swapclosetmarlo.modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IUsuarioRepository extends JpaRepository<Usuario,Integer> {

    Usuario findUsuarioRepositorioByNombreEqualsIgnoreCase(String nombre);

    Boolean existsByNombreEqualsIgnoreCase(String nombre);

}

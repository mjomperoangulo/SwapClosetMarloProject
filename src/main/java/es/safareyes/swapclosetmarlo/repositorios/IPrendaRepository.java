package es.safareyes.swapclosetmarlo.repositorios;

import es.safareyes.swapclosetmarlo.dtos.PrendaRequestDTO;
import es.safareyes.swapclosetmarlo.modelos.Categoria;
import es.safareyes.swapclosetmarlo.modelos.Estado;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Prenda;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

public interface IPrendaRepository extends JpaRepository<Prenda, Integer>, JpaSpecificationExecutor<Prenda> {




    List<Prenda> findByCategoria(Categoria categoria);
    List<Prenda>findByTipo(Integer tipo);
    List<Prenda>findByTalla(String talla);

    List<Prenda>findByEstado(Estado estado);

    Page<Prenda> findByPerfil_CiudadIgnoreCase(String ciudad, Pageable pageable);

    Optional<Prenda> findById(Integer id);   //Clase de java para decir si un resultado puede o no existir (Optimal)

    Page<Prenda> findByCategoria_Id(
            Integer idCategoria,
            Pageable pageable
    );

    Page<Prenda> findByTallaIgnoreCase(
            String talla,
            Pageable pageable
    );

    Page<Prenda> findByEstado(
            Estado estado,
            Pageable pageable
    );

    Page<Prenda> findByTipo(
            Integer tipo,
            Pageable pageable
    );

    Page<Prenda> findDistinctByPerfil_Estilos_Id(
            Integer idEstilo,
            Pageable pageable
    );




    //Segunda consulta
    @Query("""
        SELECT DISTINCT p
        FROM Prenda p
        LEFT JOIN FETCH p.fotos
        JOIN FETCH p.perfil
        WHERE p.id = :id
        """)
    Prenda findDetalleById(@Param("id") Integer id);
    //2 consulta
    Prenda findPrendaById(Integer id);


    //Tercera consulta
    //Aqui he buscado otra manera de hacerlo sin que sea List<Object> porque me suena que dijistes que no era
    //optimo en una lista poner object porque quien te decia que era la primera posicion y la segunda
    //no me acuerdo si lo dijistes para el set o list asi que te lo he hecho asi que sigue dando lo mismo

    //Es una proyeccion es lo que yo he entendido
    @Query("""
    SELECT c.id AS idCategoria,
           c.nombre AS nombreCategoria,
           COUNT(p) AS numeroPrendas
    FROM Categoria c
    LEFT JOIN Prenda p ON p.categoria = c AND p.estado = :estado
    GROUP BY c.id, c.nombre
    """)
    List<PrendasPorCategorias> contarPrendasDisponiblesPorCategoria(@Param("estado") Estado estado);
    List<Prenda> findByPerfil_Id(Integer idPerfil);




    //Ultima consulta del get

    @Query(value = """
    SELECT
        c.nombre AS categoria,
        EXTRACT(YEAR FROM s.fechainicio)::INTEGER AS anio,
        EXTRACT(MONTH FROM s.fechainicio)::INTEGER AS mes,
        CASE
            WHEN p.tipo = 1 THEN 'Intercambio'
            WHEN p.tipo = 2 THEN 'Préstamo'
            ELSE 'Desconocido'
        END AS "tipoOperacion",
        COUNT(DISTINCT s.id) AS "totalOperaciones"
    FROM swapcloset.se_relaciona sr
    JOIN swapcloset.prenda p
        ON p.id = sr.id_prenda
    JOIN swapcloset.categoria c
        ON c.id = p.id_categoria
    JOIN swapcloset.solicitudes s
        ON s.id = sr.id_solicitud
    WHERE p.estado <> 'Borrador'
    GROUP BY
        c.nombre,
        EXTRACT(YEAR FROM s.fechainicio),
        EXTRACT(MONTH FROM s.fechainicio),
        p.tipo
    ORDER BY anio, mes, categoria, p.tipo
    """, nativeQuery = true)
    List<EstadisticaCategoriaMes> contarOperacionesPorCategoriaYMes();


    @Query(value = """
    SELECT p.*
    FROM swapcloset.prenda p
    JOIN swapcloset.se_relaciona sr
        ON sr.id_prenda = p.id
    WHERE sr.id_solicitud = :idSolicitud
    """, nativeQuery = true)
    List<Prenda> buscarPrendasPorSolicitud(
            @Param("idSolicitud") Integer idSolicitud
    );


    @Query("""
    SELECT DISTINCT
        p.id AS id,
        p.nombre AS nombre,
        p.talla AS talla,
        p.marca AS marca,
        p.tipo AS tipo,
        p.estado AS estado,
        p.fechaPublicacion AS fechaPublicacion
    FROM Prenda p
    JOIN p.perfil perfil
    LEFT JOIN perfil.estilos estilo
    WHERE p.estado <> es.safareyes.swapclosetmarlo.modelos.Estado.Borrador
      AND p.estado <> es.safareyes.swapclosetmarlo.modelos.Estado.Retirada
      AND (:idCategoria IS NULL OR p.categoria.id = :idCategoria)
      AND (:talla IS NULL OR p.talla = :talla)
      AND (:estado IS NULL OR p.estado = :estado)
      AND (:idEstilo IS NULL OR estilo.id = :idEstilo)
      AND (:ciudad IS NULL OR perfil.ciudad = :ciudad)
      AND (:tipo IS NULL OR p.tipo = :tipo)
    """)
    Page<PrendaTarjetaView> buscarPrendas(
            @Param("idCategoria") Integer idCategoria,
            @Param("talla") String talla,
            @Param("estado") Estado estado,
            @Param("idEstilo") Integer idEstilo,
            @Param("ciudad") String ciudad,
            @Param("tipo") Integer tipo,
            Pageable pageable
    );


    List<Prenda> findByPerfil_IdAndEstadoNotIn(Integer idPerfil, List<Estado> estados);






















}

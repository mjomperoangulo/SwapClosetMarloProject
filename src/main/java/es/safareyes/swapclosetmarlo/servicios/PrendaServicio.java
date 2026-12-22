
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.ActividadInformeDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaDetalleDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaRequestDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaTarjetaDTO;
import es.safareyes.swapclosetmarlo.errores.PrendaNoAutorizada;
import es.safareyes.swapclosetmarlo.errores.PrendaNoEncontrada;
import es.safareyes.swapclosetmarlo.mappers.PrendaMapper;
import es.safareyes.swapclosetmarlo.modelos.*;
import es.safareyes.swapclosetmarlo.repositorios.*;

import org.springframework.data.domain.Page;

import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PrendaServicio {

    private final IPrendaRepository iPrendaRepository;
    private final IPerfilRepository iPerfilRepository;
    private final ICategoriaRepository iCategoriaRepository;
    private final PrendaMapper prendaMapper;
    private final ISolicitudesRepository iSolicitudesRepository;
    private final IValoracionesRepository iValoracionesRepository;


    public PrendaServicio(
            IPrendaRepository iPrendaRepository, IPerfilRepository iPerfilRepository, ICategoriaRepository iCategoriaRepository,
            PrendaMapper prendaMapper, ISolicitudesRepository iSolicitudesRepository, IValoracionesRepository iValoracionesRepository) {
        this.iPrendaRepository = iPrendaRepository;
        this.iPerfilRepository = iPerfilRepository;
        this.iCategoriaRepository = iCategoriaRepository;
        this.prendaMapper = prendaMapper;
        this.iSolicitudesRepository = iSolicitudesRepository;
        this.iValoracionesRepository = iValoracionesRepository;
    }

    // Obtener todas las prendas
    public List<PrendaRequestDTO> getAll() {
        return prendaMapper.toDtoList(
                iPrendaRepository.findByEstado(Estado.disponible)
        );
    }

    // Obtener una prenda por ID
    public PrendaRequestDTO getById(Integer id) {
        Prenda prenda = iPrendaRepository.findById(id)
                //Comprobacion de que no este retirada, para que no aparezca prendas retiradas
                .filter(p -> p.getEstado() != Estado.Retirada)
                .orElseThrow(() -> new PrendaNoEncontrada(
                        "No existe una prenda con ID: " + id
                ));

        return prendaMapper.toDTO(prenda);
    }

    public PrendaDetalleDTO getDetalleById(Integer id) {

        Prenda prenda = iPrendaRepository.findDetalleById(id);

        if (prenda == null || prenda.getEstado() == Estado.Retirada) {
            throw new PrendaNoEncontrada(
                    "No existe una prenda con ID: " + id
            );
        }

        PrendaDetalleDTO dto = prendaMapper.toDetalleDTO(prenda);

        List<Valoraciones> valoraciones =
                iValoracionesRepository.findByValorado_Id(
                        prenda.getPerfil().getId()
                );

        if (!valoraciones.isEmpty()) {

            double media = valoraciones.stream()
                    .mapToInt(Valoraciones::getEstrellitas)
                    .average()
                    .orElse(0);

            dto.getPropietario().setReputacion(media);
        }

        return dto;
    }

    // Crear una prenda
    @Transactional
    public PrendaRequestDTO create(PrendaRequestDTO dto, Integer idPerfil,Integer idCategoria) {
        Prenda prenda = prendaMapper.toEntity(dto);

        Perfil perfil = iPerfilRepository.findById(idPerfil)
                        .orElseThrow(() -> new RuntimeException("No existe ese perfil"));


        Categoria categoria = iCategoriaRepository.findById(idCategoria)
                        .orElseThrow(() -> new RuntimeException("No existe ese categoria"));

        validarTalla(dto.getTalla(), idCategoria);

        prenda.setPerfil(perfil);
        prenda.setCategoria(categoria);

        prenda.setEstado(Estado.Borrador);


        Prenda guardada = iPrendaRepository.save(prenda);

        return prendaMapper.toDTO(guardada);
    }

    // Actualizar una prenda
    @Transactional
    public PrendaRequestDTO update(
            Integer id,Integer idPerfil, PrendaRequestDTO dto) {

        Prenda prenda = iPrendaRepository.findById(id)
                .orElseThrow(() -> new PrendaNoEncontrada(
                        "No existe una prenda con ID: " + id
                ));

        validarTalla(dto.getTalla(), prenda.getCategoria().getId());

        if (!prenda.getPerfil().getId().equals(idPerfil)) {
            throw new PrendaNoAutorizada("No puedes modificar una prenda que no es tuya");
        }





        prenda.setNombre(dto.getNombre());
        prenda.setTalla(dto.getTalla());
        prenda.setMarca(dto.getMarca());
        prenda.setTipo(dto.getTipo());
        prenda.setFechaPublicacion(dto.getFechaPublicacion());

        Prenda actualizada = iPrendaRepository.save(prenda);

        return prendaMapper.toDTO(actualizada);
    }

    // Eliminar una prenda RN-10
    @Transactional
    public void delete(Integer id, Integer idPerfil) {

        Prenda prenda = iPrendaRepository.findById(id)
                .orElseThrow(() -> new PrendaNoEncontrada(
                        "No existe una prenda con ID: " + id
                ));

        // Comprobar que la prenda tiene que pertenecer al perfil
        System.out.println("PERFIL PROPIETARIO: " + prenda.getPerfil().getId());
        System.out.println("PERFIL QUE BORRA: " + idPerfil);
        if (!prenda.getPerfil().getId().equals(idPerfil)) {
            throw new PrendaNoAutorizada(
                    "No puedes retirar una prenda que no es tuya"
            );
        }

        // Borrado con baja logica, cambia el estado pero no lo borra del todo
        prenda.setEstado(Estado.Retirada);

        // Cancelar solicitudes pendientes
        iSolicitudesRepository.cancelarSolicitudesPendientes(id);

        iPrendaRepository.save(prenda);
    }




    public Page<PrendaTarjetaDTO> buscarPrendas(
            Integer idCategoria,
            String talla,
            Estado estado,
            Integer idEstilo,
            String ciudad,
            Integer tipo,
            Pageable pageable) {

        Page<PrendaTarjetaView> pagina = iPrendaRepository.buscarPrendas(
                idCategoria,
                talla,
                estado,
                idEstilo,
                ciudad,
                tipo,
                pageable
        );
        return pagina.map(prenda -> {

            PrendaTarjetaDTO dto = new PrendaTarjetaDTO();

            dto.setId(prenda.getId());
            dto.setNombre(prenda.getNombre());
            dto.setTalla(prenda.getTalla());
            dto.setMarca(prenda.getMarca());
            dto.setTipo(prenda.getTipo());
            dto.setEstado(prenda.getEstado());
            dto.setFechaPublicacion(prenda.getFechaPublicacion());

            List<FotoPrendaView> fotos =
                    iPrendaRepository.buscarFotosPorPrenda(prenda.getId());

            dto.setFotos(fotos);

            return dto;
        });
    }

    private void validarTalla(String talla, Integer idCategoria) {

        boolean valida = false;

        if (talla == null) {
            valida = false;
        } else if (idCategoria == 1 || idCategoria == 3) {
            valida = talla.equals("XS") || talla.equals("S") || talla.equals("M") || talla.equals("L") || talla.equals("XL") || talla.equals("XXL");
        } else if (idCategoria == 2 || idCategoria == 4) {
            try {
                int numero = Integer.parseInt(talla);

                if (idCategoria == 2) {
                    valida = numero >= 34 && numero <= 50;
                } else {
                    valida = numero >= 35 && numero <= 46;
                }
            } catch (NumberFormatException e) {
                valida = false;
            }
        }

        if (!valida) { //para que nos suelte un error especifico
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY, "La talla no es válida para esta categoría");
        }
    }




    public List<ActividadInformeDTO> consultarActividad(
            LocalDate desde,
            LocalDate hasta) {

        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "El rango de fechas no es válido"
            );
        }

        List<ActividadInformeView> resultados =
                iPrendaRepository.consultarActividadPorCategoriaYMes(desde, hasta);

        List<ActividadInformeDTO> lista = new ArrayList<>();

        for (ActividadInformeView resultado : resultados) {

            ActividadInformeDTO dto = new ActividadInformeDTO();

            dto.setAnio(resultado.getAnio());
            dto.setMes(resultado.getMes());
            dto.setIdCategoria(resultado.getIdCategoria());
            dto.setNombreCategoria(resultado.getNombreCategoria());
            dto.setPublicaciones(resultado.getPublicaciones());
            dto.setIntercambios(resultado.getIntercambios());
            dto.setPrestamos(resultado.getPrestamos());

            lista.add(dto);
        }

        return lista;
    }



}

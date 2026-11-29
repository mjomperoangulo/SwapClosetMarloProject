
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.PrendaDetalleDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaRequestDTO;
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




    public Page<PrendaTarjetaView> buscarPrendas(
            Integer idCategoria,
            String talla,
            Estado estado,
            Integer idEstilo,
            String ciudad,
            Integer tipo,
            Pageable pageable) {

        return iPrendaRepository.buscarPrendas(
                idCategoria,
                talla,
                estado,
                idEstilo,
                ciudad,
                tipo,
                pageable
        );
    }





}

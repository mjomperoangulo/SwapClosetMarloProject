
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.PerfilDetalleDTO;
import es.safareyes.swapclosetmarlo.dtos.PerfilRecomendadoDTO;
import es.safareyes.swapclosetmarlo.dtos.PerfilRequestDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaPerfilDTO;
import es.safareyes.swapclosetmarlo.mappers.PerfilMapper;
import es.safareyes.swapclosetmarlo.modelos.Estado;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Prenda;
import es.safareyes.swapclosetmarlo.modelos.Valoraciones;
import es.safareyes.swapclosetmarlo.repositorios.IPerfilRepository;
import es.safareyes.swapclosetmarlo.errores.PerfilNoEncontrado;


import es.safareyes.swapclosetmarlo.repositorios.IPrendaRepository;
import es.safareyes.swapclosetmarlo.repositorios.IValoracionesRepository;
import es.safareyes.swapclosetmarlo.repositorios.PerfilRecomendado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PerfilServicio {

    private final IPerfilRepository iPerfilRepository;
    private final PerfilMapper perfilMapper;
    private final IPrendaRepository iPrendaRepository;
    private final IValoracionesRepository iValoracionesRepository;

    public PerfilServicio(
            IPerfilRepository iPerfilRepository,
            PerfilMapper perfilMapper, IPrendaRepository iPrendaRepository, IValoracionesRepository iValoracionesRepository) {
        this.iPerfilRepository = iPerfilRepository;
        this.perfilMapper = perfilMapper;
        this.iPrendaRepository = iPrendaRepository;
        this.iValoracionesRepository = iValoracionesRepository;
    }

    // Obtener todos los perfiles
    public List<PerfilRequestDTO> getAll() {
        return perfilMapper.toDtoList(
                iPerfilRepository.findAll()
        );

    }

    // Obtener un perfil por ID

    public PerfilDetalleDTO getById(Integer id) {

        Perfil perfil = iPerfilRepository.findById(id)
                .orElseThrow(() -> new PerfilNoEncontrado(
                        "No existe un perfil con ID: " + id
                ));

        PerfilDetalleDTO dto = perfilMapper.toDetalleDTO(perfil);

        List<Prenda> prendas = iPrendaRepository.findByPerfil_IdAndEstadoNotIn(
                id,
                List.of(Estado.Borrador, Estado.Retirada)
        );

        List<PrendaPerfilDTO> listaPrendas = new ArrayList<>();

        for (Prenda prenda : prendas) {
            listaPrendas.add(perfilMapper.toPrendaPerfilDTO(prenda));
        }

        dto.setPrendas(listaPrendas);

        List<Valoraciones> valoraciones =
                iValoracionesRepository.findByValorado_Id(id);

        double suma = 0;

        for (Valoraciones valoracion : valoraciones) {
            suma += valoracion.getEstrellitas();
        }

        if (!valoraciones.isEmpty()) {
            dto.setReputacion(suma / valoraciones.size());
        } else {
            dto.setReputacion(0.0);
        }

        return dto;
    }

    // Crear un perfil
    @Transactional
    public PerfilRequestDTO create(PerfilRequestDTO dto) {
        Perfil perfil = perfilMapper.toEntity(dto);
        Perfil guardado = iPerfilRepository.save(perfil);

        return perfilMapper.toDto(guardado);
    }

    // Actualizar un perfil

    @Transactional
    public PerfilRequestDTO update(Integer id, PerfilRequestDTO dto) {

        Perfil perfil = iPerfilRepository.findById(id)
                .orElseThrow(() -> new PerfilNoEncontrado(
                        "No existe un perfil con ID: " + id
                ));

        perfil.setApellido1(dto.getApellido1());
        perfil.setApellido2(dto.getApellido2());
        perfil.setCiudad(dto.getCiudad());
        perfil.setNombre(dto.getNombre());
        perfil.setFechanacimiento(dto.getFechanacimiento());
        perfil.setTalla(dto.getTalla());
        perfil.setEmail(dto.getEmail());

        Perfil actualizado = iPerfilRepository.save(perfil);

        return perfilMapper.toDto(actualizado);
    }

    //Endpoint 9
    public List<PerfilRecomendadoDTO> getPerfilesAfines(Integer idPerfil) {

        List<PerfilRecomendado> resultados =
                iPerfilRepository.buscarPerfilesRecomendados(idPerfil);

        List<PerfilRecomendadoDTO> lista = new ArrayList<>();

        for (PerfilRecomendado resultado : resultados) {

            PerfilRecomendadoDTO dto = new PerfilRecomendadoDTO();

            dto.setId(resultado.getId());
            dto.setNombre(resultado.getNombre());
            dto.setApellido1(resultado.getApellido1());
            dto.setEstilosComunes(resultado.getEstilosComunes());
            dto.setReputacionMedia(resultado.getReputacionMedia());
            dto.setNumeroValoraciones(resultado.getNumeroValoraciones());

            lista.add(dto);
        }

        return lista;
    }


    // Eliminar un perfil

    @Transactional
    public void delete(Integer id) {
        if (!iPerfilRepository.existsById(id)) {
            throw new PerfilNoEncontrado(
                    "No existe un perfil con ID: " + id
            );
        }

        iPerfilRepository.deleteById(id);
    }







}

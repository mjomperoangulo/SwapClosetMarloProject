
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.ValoracionesRequestDTO;
import es.safareyes.swapclosetmarlo.errores.SolicitudNoValida;
import es.safareyes.swapclosetmarlo.errores.SolicitudesNoEncontrada;
import es.safareyes.swapclosetmarlo.errores.ValoracionesNoEncontrada;
import es.safareyes.swapclosetmarlo.mappers.ValoracionesMapper;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Solicitudes;
import es.safareyes.swapclosetmarlo.modelos.Valoraciones;
import es.safareyes.swapclosetmarlo.modelos.estadoSolicitud;
import es.safareyes.swapclosetmarlo.repositorios.ISolicitudesRepository;
import es.safareyes.swapclosetmarlo.repositorios.IValoracionesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ValoracionesServicio {

    private final IValoracionesRepository valoracionesRepository;
    private final ValoracionesMapper valoracionesMapper;
    private final ISolicitudesRepository solicitudesRepository;


    public ValoracionesServicio(
            IValoracionesRepository valoracionesRepository,
            ValoracionesMapper valoracionesMapper, ISolicitudesRepository solicitudesRepository) {
        this.valoracionesRepository = valoracionesRepository;
        this.valoracionesMapper = valoracionesMapper;
        this.solicitudesRepository = solicitudesRepository;
    }

    public List<ValoracionesRequestDTO> getAll() {
        return valoracionesMapper.toDTOList(
                valoracionesRepository.findAll()
        );
    }

    public ValoracionesRequestDTO getById(Integer id) {
        Valoraciones valoracion = valoracionesRepository.findById(id)
                .orElseThrow(() -> new ValoracionesNoEncontrada(
                        "No existe una valoración con ID: " + id
                ));

        return valoracionesMapper.toDTO(valoracion);
    }

    //RN-09 + cosas cambiadas en dto
    @Transactional
    public ValoracionesRequestDTO create(ValoracionesRequestDTO dto, Integer idSolicitud, Integer idPerfil) {

        Solicitudes solicitud = solicitudesRepository.findById(idSolicitud).orElseThrow(() -> new SolicitudesNoEncontrada("Solicitud no encontrada"));

        if(solicitud.getEstadoSolicitud() != estadoSolicitud.finalizada){
            throw new SolicitudNoValida("Solo se puede valorar una solicitud finalizada");
        }

        //Esto es super importante, porque tengo solicitudes antiguas que no tienen emisor y receptor, es una comprobacion que no esta mal meterla
        if(solicitud.getEmisor() == null || solicitud.getReceptor() == null){
            throw new SolicitudNoValida("La solicitud no tiene participantes");
        }

        Perfil valorador;
        Perfil valorado;

        if(solicitud.getEmisor().getId().equals(idPerfil)){
            valorador = solicitud.getEmisor();
            valorado = solicitud.getReceptor();
        } else if (solicitud.getReceptor().getId().equals(idPerfil)){
            valorador = solicitud.getReceptor();
            valorado = solicitud.getEmisor();
        }else{
            throw new SolicitudNoValida("No participas en esta solicitud");
        }

        if(valoracionesRepository.existsBySolicitud_IdAndValorador_Id(idSolicitud,idPerfil)){
            throw new SolicitudNoValida("Ya has valorado esta solicitud");
        }

        Valoraciones valoracion = valoracionesMapper.toEntity(dto);

        valoracion.setSolicitud(solicitud);
        valoracion.setValorador(valorador);
        valoracion.setValorado(valorado);
        valoracion.setFecha(new Date());

        Valoraciones guardada = valoracionesRepository.save(valoracion);


        return valoracionesMapper.toDTO(guardada);
    }

    @Transactional
    public ValoracionesRequestDTO update(
            Integer id, ValoracionesRequestDTO dto) {

        Valoraciones valoracion = valoracionesRepository.findById(id)
                .orElseThrow(() -> new ValoracionesNoEncontrada(
                        "No existe una valoración con ID: " + id
                ));

        valoracion.setComentario(dto.getComentario());
        valoracion.setEstrellitas(dto.getEstrellitas());
        valoracion.setFecha(dto.getFecha());

        Valoraciones actualizada = valoracionesRepository.save(valoracion);

        return valoracionesMapper.toDTO(actualizada);
    }

    @Transactional
    public void delete(Integer id) {
        if (!valoracionesRepository.existsById(id)) {
            throw new ValoracionesNoEncontrada(
                    "No existe una valoración con ID: " + id
            );
        }

        valoracionesRepository.deleteById(id);
    }
}

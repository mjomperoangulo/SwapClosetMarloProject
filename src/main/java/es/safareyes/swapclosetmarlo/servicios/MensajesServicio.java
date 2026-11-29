
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.MensajesRequestDTO;
import es.safareyes.swapclosetmarlo.errores.MensajesNoEncontrado;
import es.safareyes.swapclosetmarlo.errores.PerfilNoEncontrado;
import es.safareyes.swapclosetmarlo.errores.SolicitudNoValida;
import es.safareyes.swapclosetmarlo.errores.SolicitudesNoEncontrada;
import es.safareyes.swapclosetmarlo.mappers.MensajesMapper;
import es.safareyes.swapclosetmarlo.modelos.Mensajes;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Solicitudes;
import es.safareyes.swapclosetmarlo.modelos.estadoSolicitud;
import es.safareyes.swapclosetmarlo.repositorios.IMensajesRepository;

import es.safareyes.swapclosetmarlo.repositorios.IPerfilRepository;
import es.safareyes.swapclosetmarlo.repositorios.ISolicitudesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MensajesServicio {

    private final IMensajesRepository iMensajesRepository;
    private final MensajesMapper mensajesMapper;
    private final ISolicitudesRepository iSolicitudesRepository;
    private final IPerfilRepository iPerfilRepository;

    public MensajesServicio(
            IMensajesRepository iMensajesRepository,
            MensajesMapper mensajesMapper, ISolicitudesRepository iSolicitudesRepository, IPerfilRepository iPerfilRepository) {
        this.iMensajesRepository = iMensajesRepository;
        this.mensajesMapper = mensajesMapper;
        this.iSolicitudesRepository = iSolicitudesRepository;
        this.iPerfilRepository = iPerfilRepository;
    }

    // Obtener todos los mensajes
    public List<MensajesRequestDTO> getAll() {
        return mensajesMapper.toDtoList(
                iMensajesRepository.findAll()
        );
    }

    // Obtener un mensaje por ID
    public MensajesRequestDTO getById(Integer id) {
        Mensajes mensaje = iMensajesRepository.findById(id)
                .orElseThrow(() -> new MensajesNoEncontrado(
                        "No existe un mensaje con ID: " + id
                ));

        return mensajesMapper.toDTO(mensaje);
    }

    // Crear un mensaje (RN-08)
    @Transactional
    public MensajesRequestDTO create(MensajesRequestDTO dto, Integer idSolicitud, Integer idPerfil) {

        Solicitudes solicitud = iSolicitudesRepository.findById(idSolicitud).orElseThrow(() -> new SolicitudesNoEncontrada("Solicitud no encontrada"));

        if(!solicitud.getEmisor().getId().equals(idPerfil) &&
            !solicitud.getReceptor().getId().equals(idPerfil)){
            throw new SolicitudNoValida("No puedes participar en este chat");
        }

        Perfil perfil = iPerfilRepository.findById(idPerfil)
                .orElseThrow(() -> new PerfilNoEncontrado("Perfil no encontrado"));


        if (solicitud.getEstadoSolicitud() == estadoSolicitud.Rechazado ||
                solicitud.getEstadoSolicitud() == estadoSolicitud.Cancelada ||
                solicitud.getEstadoSolicitud() == estadoSolicitud.Caducada) {

            throw new SolicitudNoValida("No se puede escribir en el chat de esta solicitud");
        }


        Mensajes mensaje = mensajesMapper.toEntity(dto);

        mensaje.setSolicitud(solicitud);
        mensaje.getEmisores().add(perfil);

        Mensajes guardado = iMensajesRepository.save(mensaje);

        Perfil receptor;

        if (solicitud.getEmisor().getId().equals(idPerfil)) {
            receptor = solicitud.getReceptor();
        } else {
            receptor = solicitud.getEmisor();
        }

        mensaje.getReceptores().add(receptor);

        return mensajesMapper.toDTO(guardado);
    }


    //Obtener los mensajes de las solicitudes que queramos, mediante una lista.
    public Page<MensajesRequestDTO> getBySolicitud(
            Integer idSolicitud, Integer idPerfil, int pagina, int tamanio) {

        Solicitudes solicitud = iSolicitudesRepository.findById(idSolicitud)
                .orElseThrow(() -> new SolicitudesNoEncontrada("Solicitud no encontrada"));

        if (!solicitud.getEmisor().getId().equals(idPerfil) &&
                !solicitud.getReceptor().getId().equals(idPerfil)) {
            throw new SolicitudNoValida("No puedes participar en este chat");
        }

        Pageable pageable = PageRequest.of(pagina, tamanio);

        Page<Mensajes> mensajes = iMensajesRepository.buscarMensajesPorSolicitud(
                idSolicitud, pageable
        );

        return mensajes.map(mensajesMapper::toDTO);
    }

    // Actualizar un mensaje
    @Transactional
    public MensajesRequestDTO update(
            Integer id, MensajesRequestDTO dto) {

        Mensajes mensaje = iMensajesRepository.findById(id)
                .orElseThrow(() -> new MensajesNoEncontrado(
                        "No existe un mensaje con ID: " + id
                ));

        mensaje.setContenido(dto.getContenido());

        Mensajes actualizado = iMensajesRepository.save(mensaje);

        return mensajesMapper.toDTO(actualizado);
    }

    // Eliminar un mensaje
    @Transactional
    public void delete(Integer id) {
        if (!iMensajesRepository.existsById(id)) {
            throw new MensajesNoEncontrado(
                    "No existe un mensaje con ID: " + id
            );
        }

        iMensajesRepository.deleteById(id);
    }
}


package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.SolicitudesRequestDTO;
import es.safareyes.swapclosetmarlo.errores.*;
import es.safareyes.swapclosetmarlo.mappers.SolicitudesMapper;
import es.safareyes.swapclosetmarlo.modelos.*;
import es.safareyes.swapclosetmarlo.repositorios.IPerfilRepository;
import es.safareyes.swapclosetmarlo.repositorios.IPrendaRepository;
import es.safareyes.swapclosetmarlo.repositorios.ISolicitudesRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SolicitudesServicio {

    private final ISolicitudesRepository iSolicitudesRepository;
    private final SolicitudesMapper solicitudesMapper;
    private final IPrendaRepository iPrendaRepository;
    private final IPerfilRepository iPerfilRepository;

    public SolicitudesServicio(
            ISolicitudesRepository iSolicitudesRepository,
            SolicitudesMapper solicitudesMapper, IPrendaRepository iPrendaRepository, IPerfilRepository iPerfilRepository) {
        this.iSolicitudesRepository = iSolicitudesRepository;
        this.solicitudesMapper = solicitudesMapper;
        this.iPrendaRepository = iPrendaRepository;
        this.iPerfilRepository = iPerfilRepository;
    }

    // Obtener todas las solicitudes (Endpoint 11)
    public List<SolicitudesRequestDTO> getAll(String bandeja, String estado, Integer idPerfil) {

        List<Solicitudes> resultados;

        if (bandeja.equalsIgnoreCase("enviadas")) {
            resultados = iSolicitudesRepository.buscarSolicitudesEnviadas(idPerfil, estado);

        } else if (bandeja.equalsIgnoreCase("recibidas")) {
            resultados = iSolicitudesRepository.buscarSolicitudesRecibidas(idPerfil, estado);

        } else {
            throw new SolicitudNoValida("La bandeja debe ser enviadas o recibidas");
        }

        return solicitudesMapper.toDtoList(resultados);
    }

    // Obtener una solicitud por ID
    public SolicitudesRequestDTO getById(Integer id) {
        Solicitudes solicitud = iSolicitudesRepository.findById(id)
                .orElseThrow(() -> new SolicitudesNoEncontrada(
                        "No existe una solicitud con ID: " + id
                ));

        return solicitudesMapper.toDto(solicitud);
    }

    // Crear una solicitud
    @Transactional
    public SolicitudesRequestDTO create(Integer idPrenda,Integer idPerfil,SolicitudesRequestDTO dto) {
        Prenda prenda = iPrendaRepository.findById(idPrenda)
                .orElseThrow(() -> new PrendaNoEncontrada("No existe una prenda con id: " + idPrenda));

        Perfil perfil = iPerfilRepository.findById(idPerfil)
                .orElseThrow(() -> new PerfilNoEncontrado("No existe un perfil con id: " + idPerfil));

        //Comprobar que el estado tiene que ser disponible sino salta la excepcion
        if(prenda.getEstado() != Estado.disponible){
            throw new SolicitudNoValida("No se puede solicitar una prenda que no esta disponible");
        }

        //Comprobamos que no pueda solicitar su propia prenda
        if(prenda.getPerfil().getId().equals(perfil.getId())){
            throw new SolicitudNoValida("No puedes solicitar una prenda propia");
        }

        //Comprobacion de si es intercambio o prestamo y si no lo es manda una excepcion (RN-05)
        if(prenda.getTipo() != 1 && prenda.getTipo() !=2){
            throw new SolicitudNoValida("La modalidad de la prenda no admite este tipo de solicitud");
        }

        if(iSolicitudesRepository.existeSolicitudPendiente(idPrenda)){
            //Error 409 aplicacion
            throw new ConflictoSolicitud("Ya existe una solicitud que esta pendiente para esta prendwa");
        }


        //Si es prestamo (RN-05)
        if(prenda.getTipo() == 2){
            if(iSolicitudesRepository.contarPrestamosActivos(idPerfil) >= 3){
                throw new SolicitudNoValida("Has superado el maximo de 3 prestamos activos");
            }

            if(dto.getFechainicio() == null || dto.getFechafin() == null){
                throw new SolicitudNoValida("Las fechas son obligatorias en el prestamo");


            }


            LocalDate inicio = dto.getFechainicio().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            LocalDate fin = dto.getFechafin().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            LocalDate hoy = LocalDate.now();

            if(inicio.isBefore(hoy)){
                throw new SolicitudNoValida("La fecha de inicio no puede ser anterior a hoy");
            }

            if(!fin.isAfter(inicio)){
                throw new SolicitudNoValida("La fecha de fin debe ser posterior al inicio");
            }

            if(ChronoUnit.DAYS.between(inicio,fin) > 30){
                throw new SolicitudNoValida("Un préstamo no puede pasar los 30 dias");
            }

        }
        //Si la prenda es intercambio (RN-05)
        if(prenda.getTipo() == 1){

            if(dto.getIdPrendaOfrecida() == null){
                throw new SolicitudNoValida("Debes indicar una prenda para ofrecer");
            }

            if(dto.getIdPrendaOfrecida().equals(idPrenda)){
                throw new SolicitudNoValida("No puedes ofrecer la misma prenda que estas solicitando");
            }

            Prenda prendaOfrecida = iPrendaRepository.findById(dto.getIdPrendaOfrecida()).orElseThrow(() -> new PrendaNoEncontrada("No existe la prenda ofrecida"));



            if(!prendaOfrecida.getPerfil().getId().equals(perfil.getId())){
                throw new SolicitudNoValida("La prenda ofrecida no la tiene el usuario");

            }

            if (iSolicitudesRepository.existeSolicitudPendiente(dto.getIdPrendaOfrecida())) {
                throw new ConflictoSolicitud("La prenda ofrecida ya tiene una solicitud pendiente");
            }

            if(prendaOfrecida.getEstado() != Estado.disponible){
                throw new SolicitudNoValida("La prenda ofrecida no esta disponible");
            }



        }




        Solicitudes solicitud = solicitudesMapper.toEntity(dto);

        solicitud.setEstadoSolicitud(estadoSolicitud.Pendiente);

        solicitud.setEmisor(perfil);
        solicitud.setReceptor(prenda.getPerfil());

        Solicitudes guardada = iSolicitudesRepository.save(solicitud);

        iSolicitudesRepository.relacionarPrenda(idPrenda, guardada.getId());

        System.out.println("Solicitud creada: " + guardada.getId());
        System.out.println("Prenda relacionada: " + idPrenda);
        if(prenda.getTipo() == 1){
            System.out.println("Prenda ofrecida relacionada: " + dto.getIdPrendaOfrecida());
            iSolicitudesRepository.relacionarPrenda(dto.getIdPrendaOfrecida(), guardada.getId());
        }


        return solicitudesMapper.toDto(guardada);

    }

    // Actualizar una solicitud (RN-07)
    @Transactional
    public SolicitudesRequestDTO update(
            Integer id,Integer idPerfil, SolicitudesRequestDTO dto) {



        Solicitudes solicitud = iSolicitudesRepository.findById(id)
                .orElseThrow(() -> new SolicitudesNoEncontrada(
                        "No existe una solicitud con ID: " + id
                ));

        estadoSolicitud estadoActual = solicitud.getEstadoSolicitud();
        estadoSolicitud estadoNuevo = dto.getEstadoSolicitud();

        if(estadoNuevo == null){
            throw new SolicitudNoValida("Tienes que decir el nuevo estado");
        }

        if (estadoActual == estadoSolicitud.Pendiente) {

            if (estadoNuevo == estadoSolicitud.Aceptado
                    || estadoNuevo == estadoSolicitud.Rechazado) {

                if (!solicitud.getReceptor().getId().equals(idPerfil)) {
                    throw new SolicitudNoValida(
                            "Solo el propietario puede aceptar o rechazar"
                    );
                }

            } else if (estadoNuevo == estadoSolicitud.Cancelada) {

                if (!solicitud.getEmisor().getId().equals(idPerfil)) {
                    throw new SolicitudNoValida(
                            "Solo el solicitante puede cancelar"
                    );
                }

            } else {
                throw new SolicitudNoValida("Transición de estado no permitida");
            }

        } else if (estadoActual == estadoSolicitud.Aceptado
                || estadoActual == estadoSolicitud.Retrasada) {

            if (estadoNuevo != estadoSolicitud.finalizada) {
                throw new SolicitudNoValida("Transición de estado no permitida");
            }

            if (!solicitud.getReceptor().getId().equals(idPerfil)) {
                throw new SolicitudNoValida(
                        "Solo la propietaria puede finalizar la solicitud"
                );
            }

        } else {
            throw new SolicitudNoValida("Transición de estado no permitida");
        }

        solicitud.setFechainicio(dto.getFechainicio());
        solicitud.setFechafin(dto.getFechafin());
        solicitud.setEstadoSolicitud(dto.getEstadoSolicitud());


        if(dto.getEstadoSolicitud() == estadoSolicitud.Aceptado){
            List<Prenda> prendas = iPrendaRepository.buscarPrendasPorSolicitud(id);


            for(Prenda p : prendas){


                List<Solicitudes> pendientes = iSolicitudesRepository.buscarSolicitudesPendientes(p.getId());

                if (p.getTipo() == 1) {
                    p.setEstado(Estado.Reservada);
                } else if (p.getTipo() == 2) {
                    p.setEstado(Estado.prestada);
                }

                iPrendaRepository.save(p);

                for(Solicitudes s : pendientes){
                    if(!s.getId().equals(id)){
                        s.setEstadoSolicitud(estadoSolicitud.Rechazado);
                        iSolicitudesRepository.save(s);
                    }
                }


            }










        }else if(dto.getEstadoSolicitud() == estadoSolicitud.finalizada){
            List<Prenda> prendas = iPrendaRepository.buscarPrendasPorSolicitud(id);

            for(Prenda p : prendas){
                if(p.getTipo() == 1){
                    //La prenda que se ha solicitado pasa al emisor, basicamente cuando acaba el intercambio cambia de propietarios ambas cosas
                    if (p.getPerfil().getId().equals(solicitud.getReceptor().getId())) {
                        p.setPerfil(solicitud.getEmisor());
                    }

                    else if (p.getPerfil().getId().equals(solicitud.getEmisor().getId())) {
                        p.setPerfil(solicitud.getReceptor());
                    }
                }

                p.setEstado(Estado.disponible);

                iPrendaRepository.save(p);

            }
        }

        Solicitudes actualizada = iSolicitudesRepository.save(solicitud);

        return solicitudesMapper.toDto(actualizada);
    }

    // Eliminar una solicitud
    @Transactional
    public void delete(Integer id) {
        if (!iSolicitudesRepository.existsById(id)) {
            throw new SolicitudesNoEncontrada(
                    "No existe una solicitud con ID: " + id
            );
        }

        iSolicitudesRepository.deleteById(id);
    }

    // Hace el cambio de solicitudes aceptadas a retrasadas porque ya ha pasado el tiempo
    @Scheduled(fixedRate = 60000) //es para hacer una comprobacion cada 60 segundos cuyo estado sea aceptado y comprueba si su fechafin a pasado, si es asi lo cambia a retrasada
    @Transactional
    public void actualizarSolicitudesRetrasadas() {

        List<Solicitudes> solicitudes =
                iSolicitudesRepository.buscarSolicitudesRetrasadas(
                        estadoSolicitud.Aceptado
                );

        for (Solicitudes s : solicitudes) {
            s.setEstadoSolicitud(estadoSolicitud.Retrasada);
            iSolicitudesRepository.save(s);
        }
    }

    // Cada 7 dias cambia las solicitudes pendientes a caducadas.
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void actualizarSolicitudesCaducadas() {

        Date fechaLimite = new Date(System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000));

        List<Solicitudes> solicitudes =
                iSolicitudesRepository.buscarSolicitudesCaducadas(
                        estadoSolicitud.Pendiente,
                        fechaLimite
                );

        for (Solicitudes s : solicitudes) {
            s.setEstadoSolicitud(estadoSolicitud.Caducada);
            iSolicitudesRepository.save(s);
        }
    }


    // Para el uso de Patch creamos otro servicio
    @Transactional
    public SolicitudesRequestDTO cambiarEstado(
            Integer id, Integer idPerfil, SolicitudesRequestDTO dto) {

        Solicitudes solicitud = iSolicitudesRepository.findById(id)
                .orElseThrow(() -> new SolicitudesNoEncontrada(
                        "No existe una solicitud con ese ID"
                ));

        estadoSolicitud estadoActual = solicitud.getEstadoSolicitud();
        estadoSolicitud estadoNuevo = dto.getEstadoSolicitud();

        if (estadoNuevo == null) {
            throw new SolicitudNoValida("Debes indicar el nuevo estado");
        }

        if (estadoActual == estadoSolicitud.Pendiente) {

            if (estadoNuevo == estadoSolicitud.Aceptado
                    || estadoNuevo == estadoSolicitud.Rechazado) {

                if (!solicitud.getReceptor().getId().equals(idPerfil)) {
                    throw new SolicitudNoValida(
                            "Solo el propietario puede aceptar o rechazar"
                    );
                }

            } else if (estadoNuevo == estadoSolicitud.Cancelada) {

                if (!solicitud.getEmisor().getId().equals(idPerfil)) {
                    throw new SolicitudNoValida(
                            "Solo el solicitante puede cancelar"
                    );
                }

            } else {
                throw new SolicitudNoValida(
                        "Transición de estado no permitida"
                );
            }

        } else if (estadoActual == estadoSolicitud.Aceptado
                || estadoActual == estadoSolicitud.Retrasada) {

            if (estadoNuevo != estadoSolicitud.finalizada) {
                throw new SolicitudNoValida(
                        "Transición de estado no permitida"
                );
            }

            if (!solicitud.getReceptor().getId().equals(idPerfil)) {
                throw new SolicitudNoValida(
                        "Solo el propietario puede finalizar la solicitud"
                );
            }

        } else {
            throw new SolicitudNoValida(
                    "No se puede cambiar el estado de esta solicitud"
            );
        }

        // Si se acepta la solicitud
        if (estadoNuevo == estadoSolicitud.Aceptado) {

            List<Prenda> prendas =
                    iPrendaRepository.buscarPrendasPorSolicitud(id);

            for (Prenda prenda : prendas) {

                List<Solicitudes> pendientes =
                        iSolicitudesRepository.buscarSolicitudesPendientes(
                                prenda.getId()
                        );

                for (Solicitudes pendiente : pendientes) {

                    // No rechazar la propia solicitud
                    if (!pendiente.getId().equals(id)) {
                        pendiente.setEstadoSolicitud(estadoSolicitud.Rechazado);
                        iSolicitudesRepository.save(pendiente);
                    }
                }

                if (prenda.getTipo() == 1) {
                    prenda.setEstado(Estado.Reservada);
                } else if (prenda.getTipo() == 2) {
                    prenda.setEstado(Estado.prestada);
                }

                iPrendaRepository.save(prenda);
            }
        }

        // Si se finaliza la solicitud
        if (estadoNuevo == estadoSolicitud.finalizada) {

            List<Prenda> prendas =
                    iPrendaRepository.buscarPrendasPorSolicitud(id);

            for (Prenda prenda : prendas) {

                // En los intercambios se cambia la propiedad de las prendas
                if (prenda.getTipo() == 1) {

                    if (prenda.getPerfil().getId()
                            .equals(solicitud.getReceptor().getId())) {

                        prenda.setPerfil(solicitud.getEmisor());

                    } else if (prenda.getPerfil().getId()
                            .equals(solicitud.getEmisor().getId())) {

                        prenda.setPerfil(solicitud.getReceptor());
                    }
                }

                prenda.setEstado(Estado.disponible);
                iPrendaRepository.save(prenda);
            }
        }

        // Guardar el nuevo estado
        solicitud.setEstadoSolicitud(estadoNuevo);

        Solicitudes actualizada = iSolicitudesRepository.save(solicitud);

        return solicitudesMapper.toDto(actualizada);
    }








}

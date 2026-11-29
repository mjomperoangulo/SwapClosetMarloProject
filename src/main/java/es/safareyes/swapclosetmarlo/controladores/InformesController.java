package es.safareyes.swapclosetmarlo.controladores;

import es.safareyes.swapclosetmarlo.dtos.ActividadInformeDTO;
import es.safareyes.swapclosetmarlo.servicios.PrendaServicio;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/informes")
public class InformesController {

    private final PrendaServicio prendaServicio;

    public InformesController(PrendaServicio prendaServicio) {
        this.prendaServicio = prendaServicio;
    }

    // 16. Informe de actividad
    @GetMapping("/actividad")
    public List<ActividadInformeDTO> consultarActividad(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta) {

        return prendaServicio.consultarActividad(desde, hasta);
    }




}

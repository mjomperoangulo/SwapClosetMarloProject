package es.safareyes.swapclosetmarlo.controladores;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/informes")
public class InformesController {

    // 16. Informe de actividad
    @GetMapping("/actividad")
    public void getActividad(
            @RequestParam String desde,
            @RequestParam String hasta) {

    }
}


package es.safareyes.swapclosetmarlo.controladores;

import es.safareyes.swapclosetmarlo.dtos.SolicitudesRequestDTO;
import es.safareyes.swapclosetmarlo.servicios.SolicitudesServicio;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudesController {

    private final SolicitudesServicio solicitudesServicio;

    public SolicitudesController(SolicitudesServicio solicitudesServicio) {
        this.solicitudesServicio = solicitudesServicio;
    }


    @GetMapping
    public ResponseEntity<List<SolicitudesRequestDTO>> getAll(
            @RequestParam String bandeja,
            @RequestParam Integer idPerfil,
            @RequestParam(required = false) String estado) {

        return ResponseEntity.ok(
                solicitudesServicio.getAll(bandeja, estado, idPerfil)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudesRequestDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(solicitudesServicio.getById(id));
    }




    @PostMapping
    public ResponseEntity<SolicitudesRequestDTO> create(
            @RequestParam Integer idPrenda,
            @RequestParam Integer idPerfil,
            @Valid @RequestBody SolicitudesRequestDTO dto)  {
        return ResponseEntity.ok(solicitudesServicio.create(idPrenda,idPerfil,dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SolicitudesRequestDTO> update(
            @PathVariable Integer id,
            @RequestParam Integer idPerfil,
            @RequestBody SolicitudesRequestDTO dto) {
        return ResponseEntity.ok(solicitudesServicio.update(id,idPerfil, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        solicitudesServicio.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudesRequestDTO> updateEstado(
            @PathVariable Integer id,
            @RequestParam Integer idPerfil,
            @RequestBody SolicitudesRequestDTO dto){
        return ResponseEntity.ok(solicitudesServicio.cambiarEstado(id,idPerfil, dto));
    }



}


package es.safareyes.swapclosetmarlo.controladores;

import es.safareyes.swapclosetmarlo.dtos.MensajesRequestDTO;
import es.safareyes.swapclosetmarlo.servicios.MensajesServicio;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitud")
public class MensajesController {

    private final MensajesServicio mensajesServicio;

    public MensajesController(MensajesServicio mensajesServicio) {
        this.mensajesServicio = mensajesServicio;
    }

    // Obtener todos los mensajes
    @GetMapping
    public ResponseEntity<List<MensajesRequestDTO>> getAll() {
        return ResponseEntity.ok(mensajesServicio.getAll());
    }

    @GetMapping("/{idSolicitud}/mensajes")
    public ResponseEntity<Page<MensajesRequestDTO>> getAllSolicitud(
            @PathVariable Integer idSolicitud,
            @RequestParam Integer idPerfil,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanio) {

        return ResponseEntity.ok(
                mensajesServicio.getBySolicitud(idSolicitud, idPerfil, pagina, tamanio)
        );
    }
    // Obtener un mensaje por ID

    @GetMapping("/{id}")
    public ResponseEntity<MensajesRequestDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(mensajesServicio.getById(id));
    }

    // Crear un mensaje
    @PostMapping("/{idSolicitud}/mensajes")
    public ResponseEntity<MensajesRequestDTO> create(
            @Valid @RequestBody MensajesRequestDTO dto,
            @PathVariable Integer idSolicitud,
            @RequestParam Integer idPerfil) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mensajesServicio.create(dto,idSolicitud, idPerfil));
    }

    // Actualizar un mensaje
    @PutMapping("{id}")
    public ResponseEntity<MensajesRequestDTO> update(
            @PathVariable Integer id,
           @Valid @RequestBody MensajesRequestDTO dto) {
        return ResponseEntity.ok(
                mensajesServicio.update(id, dto)
        );
    }

    // Eliminar un mensaje
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        mensajesServicio.delete(id);
        return ResponseEntity.noContent().build();
    }


}

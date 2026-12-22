
package es.safareyes.swapclosetmarlo.controladores;

import es.safareyes.swapclosetmarlo.dtos.LoginUsuarioDTO;
import es.safareyes.swapclosetmarlo.dtos.RegistroUsuarioDTO;
import es.safareyes.swapclosetmarlo.dtos.TokenDTO;
import es.safareyes.swapclosetmarlo.dtos.UsuarioDTO;
import es.safareyes.swapclosetmarlo.modelos.Usuario;
import es.safareyes.swapclosetmarlo.servicios.UsuarioServicio;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@AllArgsConstructor
public class UsuarioController {

    private final UsuarioServicio usuarioServicio;

    @PostMapping("/registro")
    public void registrarUsuario(@Valid @RequestBody RegistroUsuarioDTO dto){
        usuarioServicio.registrarUsuario(dto);
    }

    @PostMapping("/login")
    public TokenDTO login(@Valid @RequestBody LoginUsuarioDTO dto){
        return usuarioServicio.login(dto);



    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> getAll() {
        return ResponseEntity.ok(usuarioServicio.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioServicio.getById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> getMe(Authentication authentication) {

        Usuario usuario = (Usuario) authentication.getPrincipal();

        return ResponseEntity.ok(usuarioServicio.getById(usuario.getId()));
    }



    @PostMapping
    public ResponseEntity<UsuarioDTO> create(
            @RequestBody RegistroUsuarioDTO dto) {
        return ResponseEntity.ok(usuarioServicio.create(dto));
    }

    @PutMapping("/me")
    public ResponseEntity<UsuarioDTO> update(
            @RequestParam Integer id,
            @RequestBody UsuarioDTO dto) {
        return ResponseEntity.ok(usuarioServicio.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        usuarioServicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}

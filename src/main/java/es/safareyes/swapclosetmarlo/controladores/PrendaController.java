package es.safareyes.swapclosetmarlo.controladores;


import es.safareyes.swapclosetmarlo.dtos.PrendaRequestDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaTarjetaDTO;
import es.safareyes.swapclosetmarlo.modelos.Estado;
import es.safareyes.swapclosetmarlo.repositorios.PrendaTarjetaView;
import es.safareyes.swapclosetmarlo.servicios.PrendaServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import es.safareyes.swapclosetmarlo.dtos.PrendaDetalleDTO;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/prendas")

public class PrendaController {
    private final PrendaServicio prendaServicio;

    public PrendaController(PrendaServicio prendaServicio) {
        this.prendaServicio = prendaServicio;
    }

    //Endpoint 1

    @GetMapping
    public Page<PrendaTarjetaDTO> getAll(
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String talla,
            @RequestParam(required = false) Estado estado,
            @RequestParam(required = false) Integer idEstilo,
            @RequestParam(required = false) String ciudad,
            @RequestParam(required = false) Integer tipo,
            @PageableDefault(size = 10) Pageable pageable) {

        return prendaServicio.buscarPrendas(idCategoria, talla, estado, idEstilo, ciudad, tipo, pageable);
    }

    // Endpoint 2
    @GetMapping("/{id}")
    public PrendaDetalleDTO getDetalle(@PathVariable Integer id) {
        return prendaServicio.getDetalleById(id);
    }

    //Endpoint 3
    @PostMapping
    public PrendaRequestDTO create(@RequestParam Integer idPerfil, @RequestParam Integer idCategoria, @Valid @RequestBody PrendaRequestDTO dto) {
        return prendaServicio.create(dto, idPerfil,idCategoria);


    }

    @PutMapping("/{id}")
    public PrendaRequestDTO update(
            @PathVariable Integer id,
            @RequestParam Integer idPerfil,
            @Valid @RequestBody PrendaRequestDTO dto){
        return prendaServicio.update(id,idPerfil, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Integer id,
            @RequestParam Integer idPerfil) {

        prendaServicio.delete(id, idPerfil);
    }






}
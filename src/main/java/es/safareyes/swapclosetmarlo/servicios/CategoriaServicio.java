
package es.safareyes.swapclosetmarlo.servicios;

import es.safareyes.swapclosetmarlo.dtos.CategoriaRequestDTO;
import es.safareyes.swapclosetmarlo.dtos.CategoriasConPrendasDTO;
import es.safareyes.swapclosetmarlo.errores.CategoriaNoEncontrada;
import es.safareyes.swapclosetmarlo.mappers.CategoriaMapper;
import es.safareyes.swapclosetmarlo.modelos.Categoria;
import es.safareyes.swapclosetmarlo.modelos.Estado;
import es.safareyes.swapclosetmarlo.repositorios.ICategoriaRepository;

import es.safareyes.swapclosetmarlo.repositorios.IPrendaRepository;
import es.safareyes.swapclosetmarlo.repositorios.PrendasPorCategorias;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaServicio {

    private final ICategoriaRepository iCategoriaRepository;
    private final CategoriaMapper categoriaMapper;
    private final IPrendaRepository iPrendaRepository;

    public CategoriaServicio(
            ICategoriaRepository iCategoriaRepository,
            CategoriaMapper categoriaMapper, IPrendaRepository iPrendaRepository) {
        this.iCategoriaRepository = iCategoriaRepository;
        this.categoriaMapper = categoriaMapper;
        this.iPrendaRepository = iPrendaRepository;
    }

    // Obtener todas las categorías (Endpoint 6)
    public List<CategoriasConPrendasDTO> getAll() {

        List<PrendasPorCategorias> resultados =
                iPrendaRepository.contarPrendasDisponiblesPorCategoria(Estado.disponible);

        List<CategoriasConPrendasDTO> lista = new ArrayList<>();

        for (PrendasPorCategorias resultado : resultados) {
            CategoriasConPrendasDTO dto = new CategoriasConPrendasDTO();

            dto.setId(resultado.getIdCategoria());
            dto.setNombre(resultado.getNombreCategoria());
            dto.setNumeroPrendas(resultado.getNumeroPrendas());

            lista.add(dto);
        }

        return lista;
    }

    // Obtener una categoría por ID
    public CategoriaRequestDTO getById(Integer id) {
        Categoria categoria = iCategoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontrada(
                        "No existe una categoría con ID: " + id
                ));

        return categoriaMapper.toDto(categoria);
    }

    // Crear una categoría
    @Transactional
    public CategoriaRequestDTO create(CategoriaRequestDTO dto) {
        Categoria categoria = categoriaMapper.toEntity(dto);
        Categoria guardada = iCategoriaRepository.save(categoria);

        return categoriaMapper.toDto(guardada);
    }

    // Actualizar una categoría
    @Transactional
    public CategoriaRequestDTO update(
            Integer id, CategoriaRequestDTO dto) {

        Categoria categoria = iCategoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNoEncontrada(
                        "No existe una categoría con ID: " + id
                ));

        categoria.setNombre(dto.getNombre());

        Categoria actualizada = iCategoriaRepository.save(categoria);

        return categoriaMapper.toDto(actualizada);
    }

    // Eliminar una categoría
    @Transactional
    public void delete(Integer id) {
        if (!iCategoriaRepository.existsById(id)) {
            throw new CategoriaNoEncontrada(
                    "No existe una categoría con ID: " + id
            );
        }

        iCategoriaRepository.deleteById(id);
    }
}

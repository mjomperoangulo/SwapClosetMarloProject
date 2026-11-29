package es.safareyes.swapclosetmarlo.mappers;
import es.safareyes.swapclosetmarlo.dtos.PerfilDetalleDTO;
import es.safareyes.swapclosetmarlo.dtos.PerfilRequestDTO;
import es.safareyes.swapclosetmarlo.dtos.PrendaPerfilDTO;
import es.safareyes.swapclosetmarlo.modelos.Prenda;
import org.mapstruct.Mapper;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import org.mapstruct.Mapping;

import java.util.List;


@Mapper(componentModel = "spring")
public interface PerfilMapper {
    PerfilRequestDTO toDto(Perfil perfil);
    Perfil toEntity(PerfilRequestDTO dto);


    List<PerfilRequestDTO> toDtoList(List<Perfil> all);

    @Mapping(source = "estilos", target = "estilos")
    PerfilDetalleDTO toDetalleDTO(Perfil perfil);

    PrendaPerfilDTO toPrendaPerfilDTO(Prenda prenda);
}


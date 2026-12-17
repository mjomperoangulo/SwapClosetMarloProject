
package es.safareyes.swapclosetmarlo.mappers;

import es.safareyes.swapclosetmarlo.dtos.*;
import es.safareyes.swapclosetmarlo.modelos.FotoPrenda;
import es.safareyes.swapclosetmarlo.modelos.Perfil;
import es.safareyes.swapclosetmarlo.modelos.Prenda;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PrendaMapper {

    PrendaRequestDTO toDTO(Prenda prenda);

    Prenda toEntity(PrendaRequestDTO dto);

    List<PrendaRequestDTO> toDtoList(List<Prenda> all);

    @Mapping(source="perfil",target="propietario")
    PrendaDetalleDTO toDetalleDTO(Prenda prenda);

    FotoPrendaResponseDTO toFotoDTO(FotoPrenda foto);

    PerfilDetalleDTO toPerfilDTO(Perfil perfil);

    PrendaResponseDTO toResponseDTO(Prenda prenda);



}

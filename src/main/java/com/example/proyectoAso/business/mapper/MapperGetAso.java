package com.example.proyectoAso.business.mapper;

import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.RequestDTO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MapperGetAso {

    // Mapeo de DAO a DTO (Respuesta hacia el cliente)
    @Mapping(source = "descripcion", target = "mensaje")
    @Mapping(source = "estadoProceso", target = "estado")
    ResponseDTO toDTO(ProyectoDAO dao);

}

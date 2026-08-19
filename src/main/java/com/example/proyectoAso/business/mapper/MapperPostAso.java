package com.example.proyectoAso.business.mapper;

import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.RequestDTO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Interfaz de mapeo entre objetos DTO y DAO utilizando MapStruct.
 * MapStruct genera automáticamente la implementación de esta interfaz durante la compilación
 * (no en tiempo de ejecución), lo que garantiza un rendimiento optimo al usar (getters y setters) sin recurrir a Reflection.
 */
@Mapper(componentModel = "spring")
public interface MapperPostAso {
    // Mapeo de DTO a DAO (Entrada del APX)
    @Mapping(source = "nombre", target = "nombreCliente")
    @Mapping(target = "idExterno", ignore = true) // Ignora campos que NO vengan en el RequestDTO
    @Mapping(target = "descripcion", ignore = true)
    @Mapping(target = "estadoProceso", ignore = true)
    ProyectoDAO toDAO(RequestDTO requestDTO);

    // Mapeo de DAO a DTO (Respuesta del APX)
    @Mapping(source = "descripcion", target = "mensaje")
    @Mapping(source = "estadoProceso", target = "estado")
    ResponseDTO toDTO(ProyectoDAO dao);
}

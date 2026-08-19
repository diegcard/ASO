package com.example.proyectoAso.business.mapper;

import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.RequestDTO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class MapperPostAsoTest {
    private MapperPostAso mapperPostAso;

    @BeforeEach
    void setUp() {
        mapperPostAso = Mappers.getMapper(MapperPostAso.class);
    }

    @Test
    void MapearRequestDTO_to_ProyectoDAO_successful() {
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setNombre("Carlos Felipe");

        ProyectoDAO daoResult = mapperPostAso.toDAO(requestDTO);

        assertNotNull(daoResult, "El objeto DAO resultante no debe ser nulo");
        assertEquals("Carlos Felipe", daoResult.getNombreCliente(), "El nombre debe mapearse a nombreCliente");
        assertNull(daoResult.getIdExterno(), "El idExterno debe ser nulo por estar ignorado");
        assertNull(daoResult.getDescripcion(), "La descripcion debe ser nula por estar ignorada");
        assertFalse(daoResult.isEstadoProceso(), "El estadoProceso debe mantener su valor por defecto");
    }

    @Test
    void ProyectoDAO_Null() {
        ProyectoDAO daoResult = mapperPostAso.toDAO(null);
        assertNull(daoResult, "Si el origen es nulo, la salida debe ser nula");
    }

    @Test
    void MapearProyectoDAO_to_ResponseDTO_successful() {
        ProyectoDAO dao = new ProyectoDAO();
        dao.setDescripcion("Operacion realizada con exito");
        dao.setEstadoProceso(true);

        ResponseDTO dtoResult = mapperPostAso.toDTO(dao);

        assertNotNull(dtoResult, "El objeto DTO resultante no debe ser nulo");
        assertEquals("Operacion realizada con exito", dtoResult.getMensaje(), "descripcion debe mapearse a mensaje");
        assertTrue(dtoResult.isEstado(), "estadoProceso debe mapearse a estado");
    }

    @Test
    void ResponseDTO_Null() {
        ResponseDTO dtoResult = mapperPostAso.toDTO(null);
        assertNull(dtoResult, "Si el origen es nulo, la salida debe ser nula");
    }
}
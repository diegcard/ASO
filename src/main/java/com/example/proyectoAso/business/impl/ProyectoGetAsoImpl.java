package com.example.proyectoAso.business.impl;

import com.example.proyectoAso.business.ProyectoGetAso;
import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import com.example.proyectoAso.business.mapper.MapperGetAso;
import org.springframework.stereotype.Service;

/**
 * Clase encargada de realizar el llamado al APX
 * En esta clase se implementa la logica necesaria, como la validacion de datos o el llamado a otras clases
 */
@Service
public class ProyectoGetAsoImpl implements ProyectoGetAso {

    private final MapperGetAso mapperGetAso;

    public ProyectoGetAsoImpl(MapperGetAso mapperGetAso) {
        this.mapperGetAso = mapperGetAso;
    }

    @Override
    public ResponseDTO informacionUsuario() {
        // 1. Simulación de llamado al servicio externo pasando el DAO
        ProyectoDAO daoRespuesta = servicioExternoSimulado();

        // 2. Mapeo de DAO a DTO para retornar la respuesta
        return mapperGetAso.toDTO(daoRespuesta);
    }

    private ProyectoDAO servicioExternoSimulado() {
        // Simula la respuesta procesada por un sistema externo
        ProyectoDAO dao = new ProyectoDAO();
        dao.setIdExterno("SMC1235");
        dao.setNombreCliente("Felipe");
        dao.setDescripcion("Buen dia Felipe, que tengas un buen dia");
        dao.setEstadoProceso(true);
        return dao;
    }

}

package com.example.proyectoAso.business.impl;

import com.example.proyectoAso.business.ProyectoPostAso;
import com.example.proyectoAso.business.dao.ProyectoDAO;
import com.example.proyectoAso.business.dto.RequestDTO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import com.example.proyectoAso.business.mapper.MapperPostAso;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Clase encargada de realizar el llamado al APX
 * En esta clase se implementa la logica necesaria, como la validacion de datos o el llamado a otras clases
 */
@Service
public class ProyectoPostAsoImpl implements ProyectoPostAso {

    private final MapperPostAso mapperPostAso;

    @Autowired
    public ProyectoPostAsoImpl(MapperPostAso mapperPostAso) {
        this.mapperPostAso = mapperPostAso;
    }

    @Override
    public ResponseDTO generarUsuario(RequestDTO request) {
        // 1. Mapeo de DTO a DAO
        ProyectoDAO daoEntrada = mapperPostAso.toDAO(request);

        // 2. Simulación de llamado al servicio externo pasando el DAO
        ProyectoDAO daoRespuesta = servicioExternoSimulado(daoEntrada);

        // 3. Mapeo de DAO a DTO para retornar la respuesta
        return mapperPostAso.toDTO(daoRespuesta);
    }

    private ProyectoDAO servicioExternoSimulado(ProyectoDAO dao) {
        // Simula la respuesta procesada por un sistema externo
        dao.setIdExterno("SMC1234");
        dao.setNombreCliente("Juan");
        dao.setDescripcion("El proceso finalizo con exito");
        dao.setEstadoProceso(true);
        return dao;
    }

}

package com.example.proyectoAso.business;

import com.example.proyectoAso.business.dto.ResponseDTO;

/**
 * Interfaz principal que sirve como fachada de la clase Business - GET
 * Esta clase hace el llamado al package IMPL y desde ese apartado se implementa la logica necesaria
 */
public interface ProyectoGetAso {
    ResponseDTO informacionUsuario();
}

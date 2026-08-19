package com.example.proyectoAso.business.dao;

/**
 * Dentro del package de DAO se espera almacenar los datos de entrada y de salida que tiene un APX
 * Para este ejemplo se simula con una unica clase para facilitar la explicacion
 * Tener en cuenta que esta carpeta y su contenido se genera con comandos del KERMIT el cual es una herramienta de MAVEN
 * Por ultimo es importante aclarar que en un caso real es necesario tener el XML de datos de entrada y de salida para crear este apartado
 */
public class ProyectoDAO {
    private String idExterno;
    private String nombreCliente;
    private String descripcion;
    private boolean estadoProceso;

    // Getters y Setters
    public String getIdExterno() {
        return idExterno;
    }

    public void setIdExterno(String idExterno) {
        this.idExterno = idExterno;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public boolean isEstadoProceso() {
        return estadoProceso;
    }

    public void setEstadoProceso(boolean estadoProceso) {
        this.estadoProceso = estadoProceso;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

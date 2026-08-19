package com.example.proyectoAso.business.dto;

/**
 * El objetivo de esta clase es almacenar los datos de entrada de nuestro servicio
 * Tener en cuenta que estas clases se crean con la ayuda de la metadata
 * En un ecenario real, la carpeta dto ya existira al momento de clonar el repositorio
 * En un ecenario real, no se deben tocar las clases dto existentes,
 * en caso de necesitar modificarlas se debe hacer el flujo de modifacion de Diseño y Construccion en JIRA
 */
public class RequestDTO {
    private String nombre;
    private String descripcion;

    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}

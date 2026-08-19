package com.example.proyectoAso.business.dto;

/**
 * El objetivo de esta clase es almacenar los datos de salida de nuestro servicio
 * Tener en cuenta que estas clases se crean con la ayuda de la metadata
 * En un ecenario real, la carpeta dto ya existira al momento de clonar el repositorio
 * En un ecenario real, no se deben tocar las clases dto existentes,
 * en caso de necesitar modificarlas se debe hacer el flujo de modifacion de Diseño y Construccion en JIRA
 */
public class ResponseDTO {
    private String mensaje;
    private boolean estado;

    public ResponseDTO() {
    }

    public ResponseDTO(String mensaje, boolean estado) {
        this.mensaje = mensaje;
        this.estado = estado;
    }

    // Getters y Setters
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}

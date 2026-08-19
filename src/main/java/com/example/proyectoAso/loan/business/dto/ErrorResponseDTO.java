package com.example.proyectoAso.loan.business.dto;

import java.util.List;

/**
 * Datos de salida para los casos de error. Todos los codigos 4xx y 5xx responden con esta estructura,
 * de modo que el consumidor siempre parsea el mismo contrato ante una falla.
 */
public class ErrorResponseDTO {

    private List<ErrorMessageDTO> messages;

    public ErrorResponseDTO() {
    }

    public ErrorResponseDTO(List<ErrorMessageDTO> messages) {
        this.messages = messages;
    }

    public List<ErrorMessageDTO> getMessages() { return messages; }
    public void setMessages(List<ErrorMessageDTO> messages) { this.messages = messages; }
}

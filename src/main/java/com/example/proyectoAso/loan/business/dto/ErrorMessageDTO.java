package com.example.proyectoAso.loan.business.dto;

/**
 * Un mensaje de error individual, siguiendo el formato corporativo de errores de BBVA.
 */
public class ErrorMessageDTO {

    private String code;
    private String message;
    private String level;
    private String type;

    public ErrorMessageDTO() {
    }

    public ErrorMessageDTO(String code, String message, String level, String type) {
        this.code = code;
        this.message = message;
        this.level = level;
        this.type = type;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}

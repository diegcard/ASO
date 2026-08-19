package com.example.proyectoAso.facade;

import com.example.proyectoAso.business.ProyectoGetAso;
import com.example.proyectoAso.business.ProyectoPostAso;
import com.example.proyectoAso.business.dto.RequestDTO;
import com.example.proyectoAso.business.dto.ResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Clase tipo Controller, que se encarga de generar el endpoint del servicio
 * Basandonos en el metodo y la uri que se ejecuta se hace un llamado diferente a la clase business
 */
@RestController
@RequestMapping("/api/v1/proyecto-aso")
public class ProyectoAso {

    private final ProyectoGetAso proyectoGetAso;
    private final ProyectoPostAso proyectoPostAso;

    @Autowired
    public ProyectoAso(ProyectoGetAso proyectoGetAso, ProyectoPostAso proyectoPostAso) {
        this.proyectoGetAso = proyectoGetAso;
        this.proyectoPostAso = proyectoPostAso;
    }

    // Endpoint GET: http://localhost:8080/api/v1/mi-servicio/get
    @GetMapping("/get")
    public ResponseEntity<ResponseDTO> ping() {
        ResponseDTO responseGet = proyectoGetAso.informacionUsuario();
        return ResponseEntity.ok(responseGet);
    }

    // Endpoint POST: http://localhost:8080/api/v1/mi-servicio/post
    @PostMapping("/post")
    public ResponseEntity<ResponseDTO> crearRegistro(@RequestBody RequestDTO request) {
        ResponseDTO response = proyectoPostAso.generarUsuario(request);
        return ResponseEntity.ok(response);
    }

}

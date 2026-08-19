package com.example.proyectoAso.loan.facade;

import com.example.proyectoAso.loan.business.LoanProductQueryAso;
import com.example.proyectoAso.loan.business.LoanSimulationAso;
import com.example.proyectoAso.loan.business.dto.LoanProductDTO;
import com.example.proyectoAso.loan.business.dto.SimulationRequestDTO;
import com.example.proyectoAso.loan.business.dto.SimulationResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Capa Facade del servicio ASO de simulacion de creditos.
 *
 * URI del servicio : /loan-products/v0
 * Categoria        : Product / Financing
 *
 * La Facade solo recibe la peticion, extrae los parametros y delega en la capa Business.
 * No contiene logica de negocio ni validaciones de reglas: eso vive en el Business.
 */
@RestController
@RequestMapping("/loan-products/v0")
public class LoanSimulatorAso {

    private final LoanProductQueryAso loanProductQueryAso;
    private final LoanSimulationAso loanSimulationAso;

    public LoanSimulatorAso(LoanProductQueryAso loanProductQueryAso, LoanSimulationAso loanSimulationAso) {
        this.loanProductQueryAso = loanProductQueryAso;
        this.loanSimulationAso = loanSimulationAso;
    }

    /**
     * GET /loan-products/v0
     * Lista el catalogo de productos de credito. Filtros opcionales por tipo y moneda.
     * Respuestas: 200.
     */
    @GetMapping
    public ResponseEntity<List<LoanProductDTO>> consultarCatalogo(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String currency) {

        List<LoanProductDTO> catalogo = loanProductQueryAso.consultarCatalogo(type, currency);
        return ResponseEntity.ok(catalogo);
    }

    /**
     * GET /loan-products/v0/{productId}
     * Detalle de un producto: tasa, rangos de monto y de plazo.
     * Respuestas: 200, 404.
     */
    @GetMapping("/{productId}")
    public ResponseEntity<LoanProductDTO> consultarProducto(@PathVariable String productId) {
        LoanProductDTO producto = loanProductQueryAso.consultarProducto(productId);
        return ResponseEntity.ok(producto);
    }

    /**
     * POST /loan-products/v0/{productId}/simulations
     * Ejecuta la simulacion del credito y la almacena.
     * Respuestas: 201, 400, 404, 422, 500.
     */
    @PostMapping("/{productId}/simulations")
    public ResponseEntity<SimulationResponseDTO> simularCredito(
            @PathVariable String productId,
            @RequestBody SimulationRequestDTO request,
            @RequestParam(required = false, defaultValue = "false") boolean includeSchedule) {

        SimulationResponseDTO simulacion = loanSimulationAso.simular(productId, request, includeSchedule);
        return ResponseEntity.status(HttpStatus.CREATED).body(simulacion);
    }

    /**
     * GET /loan-products/v0/simulations/{simulationId}
     * Recupera una simulacion generada antes. Demuestra la persistencia en el HashMap.
     * Respuestas: 200, 404.
     */
    @GetMapping("/simulations/{simulationId}")
    public ResponseEntity<SimulationResponseDTO> consultarSimulacion(
            @PathVariable String simulationId,
            @RequestParam(required = false, defaultValue = "false") boolean includeSchedule) {

        SimulationResponseDTO simulacion = loanSimulationAso.consultarSimulacion(simulationId, includeSchedule);
        return ResponseEntity.ok(simulacion);
    }
}

package com.example.proyectoAso.loan.business;

import com.example.proyectoAso.loan.business.dto.SimulationRequestDTO;
import com.example.proyectoAso.loan.business.dto.SimulationResponseDTO;

/**
 * Interfaz de la capa Business para la simulacion de creditos.
 */
public interface LoanSimulationAso {

    /**
     * Valida el request contra las reglas del producto, calcula la cuota y guarda el resultado.
     *
     * @param includeSchedule si es false, la tabla de amortizacion se calcula y se guarda,
     *                        pero no se devuelve en la respuesta.
     */
    SimulationResponseDTO simular(String productId, SimulationRequestDTO request, boolean includeSchedule);

    /**
     * Recupera una simulacion previamente generada. Lanza ResourceNotFoundException si no existe.
     */
    SimulationResponseDTO consultarSimulacion(String simulationId, boolean includeSchedule);
}

package com.example.proyectoAso.loan.business.repository;

import com.example.proyectoAso.loan.business.dao.SimulationDAO;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base de datos local de las simulaciones generadas.
 *
 * Este es el Map que demuestra la persistencia del ejercicio: el POST escribe en el,
 * el GET /simulations/{simulationId} lee de el. Al reiniciar el servicio queda vacio,
 * porque vive unicamente en memoria.
 */
@Repository
public class SimulationRepository {

    private final Map<String, SimulationDAO> simulations = new ConcurrentHashMap<>();

    public SimulationDAO guardar(SimulationDAO simulacion) {
        simulations.put(simulacion.getSimulationId(), simulacion);
        return simulacion;
    }

    public Optional<SimulationDAO> buscarPorId(String simulationId) {
        return Optional.ofNullable(simulations.get(simulationId));
    }

    public int cantidad() {
        return simulations.size();
    }
}

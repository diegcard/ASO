package com.example.proyectoAso.loan.business.mapper;

import com.example.proyectoAso.loan.business.dao.AmortizationRowDAO;
import com.example.proyectoAso.loan.business.dao.SimulationDAO;
import com.example.proyectoAso.loan.business.dto.AmortizationRowDTO;
import com.example.proyectoAso.loan.business.dto.SimulationResponseDTO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * Mapeo DAO -> DTO de la simulacion. MapStruct resuelve solo la lista anidada
 * de la tabla de amortizacion porque existe el metodo que mapea una fila.
 */
@Mapper(componentModel = "spring")
public interface SimulationMapper {

    SimulationResponseDTO toDTO(SimulationDAO dao);

    AmortizationRowDTO toRowDTO(AmortizationRowDAO dao);

    List<AmortizationRowDTO> toRowDTOList(List<AmortizationRowDAO> daos);
}

package com.example.proyectoAso.loan.business.mapper;

import com.example.proyectoAso.loan.business.dao.LoanProductDAO;
import com.example.proyectoAso.loan.business.dto.LoanProductDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapeo DAO -> DTO del catalogo. MapStruct genera la implementacion en tiempo de compilacion.
 * El booleano interno "active" no se expone tal cual: se traduce a un status legible,
 * que es lo que el contrato del DFT publica.
 */
@Mapper(componentModel = "spring")
public interface LoanProductMapper {

    @Mapping(target = "status", expression = "java(dao.isActive() ? \"ACTIVE\" : \"INACTIVE\")")
    LoanProductDTO toDTO(LoanProductDAO dao);

    List<LoanProductDTO> toDTOList(List<LoanProductDAO> daos);
}

package com.microservicelab.accounting.mapper;

import org.mapstruct.Mapper;

import com.microservicelab.accounting.dto.CuentaContableDTO;
import com.microservicelab.accounting.dto.DepartamentoDTO;
import com.microservicelab.accounting.dto.MovimientoResponseDTO;
import com.microservicelab.accounting.model.CuentaContable;
import com.microservicelab.accounting.model.Departamento;
import com.microservicelab.accounting.model.Movimiento;

@Mapper(componentModel = "cdi")
public interface AccountingMapper {

    DepartamentoDTO toDTO(Departamento entity);

    CuentaContableDTO toDTO(CuentaContable entity);

    MovimientoResponseDTO toResponseDTO(Movimiento entity, String numCuenta);
}

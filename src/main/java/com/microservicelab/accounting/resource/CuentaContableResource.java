package com.microservicelab.accounting.resource;

import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import com.microservicelab.accounting.dto.CuentaContableDTO;
import com.microservicelab.accounting.service.CuentaContableService;

@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Cuentas contables", description = "Catálogo de cuentas contables")
public class CuentaContableResource {

    private final CuentaContableService cuentaContableService;

    public CuentaContableResource(CuentaContableService cuentaContableService) {
        this.cuentaContableService = cuentaContableService;
    }

    @GET
    @Operation(summary = "Lista todas las cuentas contables")
    public List<CuentaContableDTO> listAll() {
        return cuentaContableService.listAll();
    }

    @GET
    @Path("/elegibles")
    @Operation(summary = "Cuentas de 12 dígitos", description = "Únicas elegibles para la creación de asientos")
    public List<CuentaContableDTO> listElegibles() {
        return cuentaContableService.listPara12Digitos();
    }
}

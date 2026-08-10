package com.microservicelab.accounting.resource;

import java.util.List;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import com.microservicelab.accounting.dto.DepartamentoDTO;
import com.microservicelab.accounting.service.DepartamentoService;

@Path("/departamentos")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Departamentos", description = "Catálogo de departamentos")
public class DepartamentoResource {

    private final DepartamentoService departamentoService;

    public DepartamentoResource(DepartamentoService departamentoService) {
        this.departamentoService = departamentoService;
    }

    @GET
    @Operation(summary = "Lista todos los departamentos")
    public List<DepartamentoDTO> listAll() {
        return departamentoService.listAll();
    }
}

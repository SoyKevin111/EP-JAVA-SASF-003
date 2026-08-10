package com.microservicelab.accounting.resource;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import com.microservicelab.accounting.dto.AsientoRequestDTO;
import com.microservicelab.accounting.dto.AsientoResponseDTO;
import com.microservicelab.accounting.service.AsientoService;

@Path("/asientos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Asientos", description = "Ingreso y consulta de asientos contables")
public class AsientoResource {

    private final AsientoService asientoService;

    public AsientoResource(AsientoService asientoService) {
        this.asientoService = asientoService;
    }

    @POST
    @Operation(summary = "Crea un asiento con sus movimientos",
            description = "Se guarda todo en una sola transacción; si el asiento no cuadra o falla algún dato, no persiste nada")
    public AsientoResponseDTO crear(@Valid AsientoRequestDTO dto) {
        return asientoService.crear(dto);
    }

    @GET
    @Operation(summary = "Consulta asientos", description = "Todos los filtros son opcionales")
    public List<AsientoResponseDTO> buscar(@QueryParam("fecha") LocalDate fecha, @QueryParam("dptoId") Long dptoId,
            @QueryParam("descripcion") String descripcion) {
        return asientoService.buscar(fecha, dptoId, descripcion);
    }

    @GET
    @Path("/{fecha}/{id}")
    @Operation(summary = "Detalle de un asiento con sus movimientos", description = "Para el detalle en la pantalla de consulta")
    public AsientoResponseDTO detalle(@PathParam("fecha") LocalDate fecha, @PathParam("id") Integer id) {
        return asientoService.detalle(id, fecha);
    }
}

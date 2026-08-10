package com.microservicelab.accounting.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AsientoExceptionMapper implements ExceptionMapper<AsientoException> {

    @Override
    public Response toResponse(AsientoException exception) {
        ApiError error = new ApiError(exception.getStatus().getReasonPhrase(),
                exception.getStatus().getStatusCode(), exception.getMessage());
        return Response.status(exception.getStatus()).entity(error).build();
    }
}

package com.microservicelab.accounting.handler;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import com.microservicelab.accounting.exception.ApiException;

@Provider
public class HandlerApiException implements ExceptionMapper<ApiException> {

    @Override
    public Response toResponse(ApiException exception) {
        Map<String, Object> response = new HashMap<>();

        response.put("title", "API Exception");
        response.put("status", exception.getStatus().getStatusCode());
        response.put("error", Objects.requireNonNullElse(exception.getMessage(), "message default"));

        return Response.status(exception.getStatus()).entity(response).build();
    }
}

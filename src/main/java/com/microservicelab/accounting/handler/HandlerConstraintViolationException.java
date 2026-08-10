package com.microservicelab.accounting.handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class HandlerConstraintViolationException implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<Map<String, String>> errors = exception.getConstraintViolations().stream().map(f -> {
            Map<String, String> field = new HashMap<>();
            field.put("field", f.getPropertyPath().toString()
                    .substring(f.getPropertyPath().toString().lastIndexOf('.') + 1));
            field.put("message", f.getMessage());
            return field;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("title", "Constraint Violation");
        response.put("status", 400);
        response.put("errors", errors);

        return Response.status(400).entity(response).build();
    }
}

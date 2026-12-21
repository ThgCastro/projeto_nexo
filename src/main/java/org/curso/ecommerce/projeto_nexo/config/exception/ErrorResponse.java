package org.curso.ecommerce.projeto_nexo.config.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String erro,
        String mensagem,
        Instant timestamp,
        Map<String, String> fields
) {
}

package org.curso.ecommerce.projeto_nexo.usuario.application.controller;

import com.svix.Webhook;
import com.svix.exceptions.EmptyWebhookSecretException;
import lombok.RequiredArgsConstructor;
import org.curso.ecommerce.projeto_nexo.usuario.application.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpHeaders;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webhooks/clerk")
public class ClerkWebhookController {

    @Value("${clerk.webhook.secret}")
    private String webhookSecret;

    private final UsuarioService usuarioService;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<Void> handleWerbhook(
            @RequestBody String payload,
            @RequestHeader("svix-id") String svixId,
            @RequestHeader("svix-timestamp") String svixTimestamp,
            @RequestHeader("svix-signature") String svixSignature
    ){
        try {
            HttpHeaders headers = HttpHeaders.of(
                    Map.of(
                            "svix-id", List.of(svixId),
                            "svix-timestamp", List.of(svixTimestamp),
                            "svix-signature", List.of(svixSignature)
                    ),
                    (k, v) -> true
            );
            Webhook webhook = new Webhook(webhookSecret);
            webhook.verify(payload, headers);
            JsonNode root = objectMapper.readTree(payload);
            String eventType = root.path("type").asText();

            if ("user.created".equals(eventType)) {
                JsonNode data = root.path("data");
                String clerkId = data.path("id").asText();
                String firstName = data.path("first_name").asText("");
                String lastName = data.path("last_name").asText("");
                String nome = (firstName + " " + lastName).trim();
                String email = data.path("email_addresses")
                        .path(0)
                        .path("email_address")
                        .asText();

                usuarioService.criarSeNaoExistir(clerkId, nome, email);
            }

            return ResponseEntity.ok().build();

        } catch (EmptyWebhookSecretException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }
}

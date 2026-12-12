package br.com.javastudieshub.mentoria;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class MentorPrompts {

    @McpPrompt(name = "mentor-arquitetura",
            description = "Ativa o modo mentor tecnico e arquiteto (somente leitura)")
    public GetPromptResult mentorArquitetura() {
        try {
            String texto = new ClassPathResource("prompts/mentor-arquitetura.md")
                    .getContentAsString(StandardCharsets.UTF_8);
            return GetPromptResult.builder(List.of(
                            new PromptMessage(Role.USER, TextContent.builder(texto).build())))
                    .description("Mentor de arquitetura")
                    .build();
        } catch (IOException e) {
            throw new UncheckedIOException("Prompt nao encontrado no jar", e);
        }
    }


}

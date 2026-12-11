package br.com.javastudieshub.mentoria;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MentorIaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MentorIaApplication.class, args);
    }

    /** Publica os metodos @Tool de ProjetoLeituraTools como ferramentas MCP. */
    @Bean
    public ToolCallbackProvider ferramentasDeLeitura(ProjetoLeituraTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}

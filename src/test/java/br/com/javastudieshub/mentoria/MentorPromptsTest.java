package br.com.javastudieshub.mentoria;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MentorPromptsTest {

    @Autowired
    private MentorPrompts mentorPrompts;

    @Test
    void testMentorArquitetura() {

        GetPromptResult result = mentorPrompts.mentorArquitetura();

        assertNotNull(result);
        assertEquals("Mentor de arquitetura", result.description());

        List<PromptMessage> messages = result.messages();

        assertNotNull(messages);
        assertEquals(1, messages.size());

        PromptMessage message = messages.get(0);

        assertEquals(Role.USER, message.role());
        assertNotNull(message.content());

        TextContent content = (TextContent) message.content();

        assertNotNull(content.text());
        assertFalse(content.text().isBlank());
    }
}
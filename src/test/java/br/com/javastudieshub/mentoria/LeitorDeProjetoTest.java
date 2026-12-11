package br.com.javastudieshub.mentoria;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorDeProjetoTest {

    private final LeitorDeProjeto leitor = new LeitorDeProjeto();

    @TempDir
    Path projeto;

    @Test
    void listaIgnorandoPastasPesadas() throws IOException {
        Files.createDirectories(projeto.resolve("target"));
        Files.writeString(projeto.resolve("pom.xml"), "<project/>");

        String arvore = leitor.listarArquivos(projeto.toString());

        assertTrue(arvore.contains("pom.xml"));
        assertFalse(arvore.contains("target"));
    }

    @Test
    void buscaDevolveArquivoELinha() throws IOException {
        Files.writeString(projeto.resolve("A.java"), "class A {\n  String Termo;\n}\n");

        assertTrue(leitor.buscarTexto(projeto.toString(), "termo").contains("A.java:2:"));
    }

    @Test
    void naoLeSegredos() throws IOException {
        Path env = Files.writeString(projeto.resolve(".env"), "SENHA=123");

        assertTrue(leitor.lerArquivo(env.toString(), 1).startsWith("Leitura bloqueada"));
        assertFalse(leitor.buscarTexto(projeto.toString(), "SENHA").contains("123"));
    }
}

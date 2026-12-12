
package br.com.javastudieshub.mentoria;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LeitorDeProjetoTest {

    @TempDir
    Path diretorioTemporario;

    private LeitorDeProjeto leitor;

    @BeforeEach
    void setUp() {
        leitor = new LeitorDeProjeto();
    }

    // =========================
    // LISTAR ARQUIVOS
    // =========================

    @Test
    void deveListarArquivosDoProjeto() throws IOException {
        Files.createDirectories(diretorioTemporario.resolve("src"));
        Files.createFile(diretorioTemporario.resolve("pom.xml"));
        Files.createFile(diretorioTemporario.resolve("src/Main.java"));

        String resultado = leitor.listarArquivos(
                diretorioTemporario.toString());

        assertTrue(resultado.contains("pom.xml"));
        assertTrue(resultado.contains("src/"));
        assertTrue(resultado.contains("Main.java"));
    }

    @Test
    void deveIgnorarPastasConfiguradas() throws IOException {
        Files.createDirectories(diretorioTemporario.resolve("target"));
        Files.createDirectories(diretorioTemporario.resolve("node_modules"));
        Files.createDirectories(diretorioTemporario.resolve("src"));

        Files.createFile(diretorioTemporario.resolve("target/build.txt"));
        Files.createFile(diretorioTemporario.resolve("node_modules/lib.js"));
        Files.createFile(diretorioTemporario.resolve("src/Main.java"));

        String resultado = leitor.listarArquivos(
                diretorioTemporario.toString());

        assertTrue(resultado.contains("src"));
        assertFalse(resultado.contains("target"));
        assertFalse(resultado.contains("node_modules"));
    }

    @Test
    void deveRetornarErroParaDiretorioInexistente() {
        String resultado = leitor.listarArquivos(
                diretorioTemporario.resolve("inexistente").toString());

        assertTrue(resultado.contains("Erro: pasta nao encontrada"));
    }

    @Test
    void deveRetornarErroParaCaminhoNulo() {
        String resultado = leitor.listarArquivos(null);

        assertTrue(resultado.contains("Erro: pasta nao encontrada"));
    }

    @Test
    void deveRetornarErroParaCaminhoEmBranco() {
        String resultado = leitor.listarArquivos(" ");

        assertTrue(resultado.contains("Erro: pasta nao encontrada"));
    }

    @Test
    void deveOrdenarPastasAntesDosArquivos() throws IOException {
        Files.createFile(diretorioTemporario.resolve("z.txt"));
        Files.createDirectories(diretorioTemporario.resolve("abc"));

        String resultado = leitor.listarArquivos(
                diretorioTemporario.toString());

        assertTrue(resultado.indexOf("abc/") < resultado.indexOf("z.txt"));
    }

    // =========================
    // LER ARQUIVO
    // =========================

    @Test
    void deveLerArquivoComConteudo() throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Primeira linha\nSegunda linha");

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("1: Primeira linha"));
        assertTrue(resultado.contains("2: Segunda linha"));
    }

    @Test
    void deveLerArquivoAPartirDaLinhaInformada() throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo,
                "Linha 1\nLinha 2\nLinha 3");

        String resultado = leitor.lerArquivo(arquivo.toString(), 2);

        assertTrue(resultado.contains("2: Linha 2"));
        assertTrue(resultado.contains("3: Linha 3"));
        assertFalse(resultado.contains("1: Linha 1"));
    }

    @Test
    void deveConsiderarLinhaInicialMenorQueUmComoUm() throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Linha 1\nLinha 2");

        String resultado = leitor.lerArquivo(arquivo.toString(), 0);

        assertTrue(resultado.contains("1: Linha 1"));
    }

    @Test
    void deveRetornarErroQuandoLinhaInicialExcedeQuantidade()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Linha 1\nLinha 2");

        String resultado = leitor.lerArquivo(arquivo.toString(), 10);

        assertTrue(resultado.contains(
                "Erro: o arquivo tem apenas 2 linhas"));
    }

    @Test
    void deveRetornarErroParaArquivoInexistente() {
        String resultado = leitor.lerArquivo(
                diretorioTemporario.resolve("inexistente.txt").toString(), 1);

        assertTrue(resultado.contains("Erro: arquivo nao encontrado"));
    }

    @Test
    void deveIdentificarArquivoVazio() throws IOException {
        Path arquivo = diretorioTemporario.resolve("vazio.txt");

        Files.createFile(arquivo);

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertEquals("(arquivo vazio)", resultado);
    }

    @Test
    void deveBloquearArquivoEnv() throws IOException {
        Path arquivo = diretorioTemporario.resolve(".env");

        Files.writeString(arquivo, "PASSWORD=123");

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("Leitura bloqueada"));
        assertFalse(resultado.contains("PASSWORD"));
    }

    @Test
    void deveBloquearArquivoComExtensaoDeChavePrivada()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("certificado.pem");

        Files.writeString(arquivo, "CHAVE PRIVADA");

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("Leitura bloqueada"));
        assertFalse(resultado.contains("CHAVE PRIVADA"));
    }

    @Test
    void deveBloquearArquivoComExtensaoKeystore()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("certificado.jks");

        Files.writeString(arquivo, "DADOS SECRETOS");

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("Leitura bloqueada"));
    }

    @Test
    void deveBloquearArquivoMaiorQueUmMb() throws IOException {
        Path arquivo = diretorioTemporario.resolve("grande.txt");

        Files.write(arquivo, new byte[1_000_001]);

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("arquivo maior que 1 MB"));
    }

    @Test
    void deveIdentificarArquivoBinario() throws IOException {
        Path arquivo = diretorioTemporario.resolve("binario.dat");

        Files.write(arquivo, new byte[]{65, 0, 66, 0});

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("arquivo binario"));
    }

    @Test
    void deveRemoverBomUtf8() throws IOException {
        Path arquivo = diretorioTemporario.resolve("bom.txt");

        Files.write(arquivo, new byte[]{
                (byte) 0xEF, (byte) 0xBB, (byte) 0xBF,
                65, 66, 67
        });

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("1: ABC"));
        assertFalse(resultado.contains("\uFEFF"));
    }

    @Test
    void deveCortarLinhaMuitoGrande() throws IOException {
        Path arquivo = diretorioTemporario.resolve("linha.txt");

        String linha = "A".repeat(600);
        Files.writeString(arquivo, linha);

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("..."));
        assertFalse(resultado.contains("A".repeat(600)));
    }

    @Test
    void deveLimitarQuantidadeDeCaracteresDaLeitura()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("muitas-linhas.txt");

        String conteudo = ("A".repeat(400) + "\n").repeat(30);
        Files.writeString(arquivo, conteudo);

        String resultado = leitor.lerArquivo(arquivo.toString(), 1);

        assertTrue(resultado.contains("... cortado."));
        assertTrue(resultado.contains("linhaInicial="));
        assertTrue(resultado.length() < 15_000);
    }

    // =========================
    // BUSCAR TEXTO
    // =========================

    @Test
    void deveEncontrarTermoNoProjeto() throws IOException {
        Path arquivo = diretorioTemporario.resolve("Main.java");

        Files.writeString(arquivo,
                "public class Main {\n"
                        + "    String framework = \"SpringBoot\";\n"
                        + "}");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "SpringBoot");

        assertTrue(resultado.contains("Main.java:2"));
        assertTrue(resultado.contains("SpringBoot"));
    }

    @Test
    void deveBuscarSemDiferenciarMaiusculas()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "spring framework");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "SPRING");

        assertTrue(resultado.contains("teste.txt:1"));
    }

    @Test
    void deveRetornarMensagemQuandoNaoEncontrarTermo()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Java");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "Python");

        assertTrue(resultado.contains("Nenhuma ocorrencia"));
    }

    @Test
    void deveRetornarErroQuandoTermoForNulo() {
        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), null);

        assertEquals("Erro: informe o termo a buscar.", resultado);
    }

    @Test
    void deveRetornarErroQuandoTermoEstiverEmBranco() {
        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), " ");

        assertEquals("Erro: informe o termo a buscar.", resultado);
    }

    @Test
    void deveIgnorarPastasNaBusca() throws IOException {
        Files.createDirectories(diretorioTemporario.resolve("target"));

        Files.writeString(
                diretorioTemporario.resolve("target/arquivo.txt"),
                "TERMOSECRETO");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "TERMOSECRETO");

        assertTrue(resultado.contains("Nenhuma ocorrencia"));
    }

    @Test
    void deveIgnorarArquivosSecretosNaBusca() throws IOException {
        Path arquivo = diretorioTemporario.resolve(".env");

        Files.writeString(arquivo, "TOKEN_SUPERSECRETO");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "TOKEN_SUPERSECRETO");

        assertTrue(resultado.contains("Nenhuma ocorrencia"));
    }

    @Test
    void deveIgnorarArquivosBinariosNaBusca() throws IOException {
        Path arquivo = diretorioTemporario.resolve("binario.dat");

        Files.write(arquivo, new byte[]{65, 0, 66});

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "A");

        assertTrue(resultado.contains("Nenhuma ocorrencia"));
    }

    @Test
    void deveRetornarErroParaDiretorioInexistenteNaBusca() {
        String resultado = leitor.buscarTexto(
                diretorioTemporario.resolve("inexistente").toString(),
                "Java");

        assertTrue(resultado.contains("Erro: pasta nao encontrada"));
    }

    @Test
    void deveCortarLinhasMuitoGrandesNaBusca()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("linha.txt");

        Files.writeString(arquivo, "X".repeat(200) + "TERMO");

        String resultado = leitor.buscarTexto(
                diretorioTemporario.toString(), "TERMO");

        assertTrue(resultado.contains("..."));
        assertTrue(resultado.length() < 250);
    }

    // =========================
    // RESOLUCAO DE CAMINHOS
    // =========================

    @Test
    void deveAceitarCaminhoComAspas() throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Conteudo");

        String caminhoComAspas = "\"" + arquivo + "\"";

        String resultado = leitor.lerArquivo(caminhoComAspas, 1);

        assertTrue(resultado.contains("1: Conteudo"));
    }

    @Test
    void deveAceitarCaminhoRelativoConvertidoParaAbsoluto()
            throws IOException {
        Path arquivo = diretorioTemporario.resolve("teste.txt");

        Files.writeString(arquivo, "Conteudo");

        String resultado = leitor.lerArquivo(
                arquivo.toAbsolutePath().toString(), 1);

        assertTrue(resultado.contains("1: Conteudo"));
    }
}

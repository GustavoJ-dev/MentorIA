package br.com.javastudieshub.mentoria;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Leitura de projetos. Esta classe nunca escreve, move ou apaga nada.
 * Os limites existem porque um modelo local pequeno tem pouco contexto.
 */
@Component
public class LeitorDeProjeto {

    static final int MAX_ITENS_ARVORE = 300;
    static final int MAX_PROFUNDIDADE = 12;
    static final int MAX_CARACTERES_LEITURA = 8_000;
    static final int MAX_RESULTADOS_BUSCA = 40;
    static final int MAX_ARQUIVOS_BUSCA = 5_000;
    static final long MAX_BYTES_ARQUIVO = 1_000_000;

    private static final Set<String> PASTAS_IGNORADAS = Set.of(
            ".git", "node_modules", "target", ".idea", "build", "out", "dist",
            ".gradle", ".mvn", "venv", ".venv", "__pycache__", "bin", "obj");

    private static final Set<String> EXTENSOES_SECRETAS = Set.of(
            ".pem", ".key", ".p12", ".pfx", ".jks", ".keystore");

    public String listarArquivos(String diretorioBase) {
        Path raiz = resolver(diretorioBase);
        if (raiz == null || !Files.isDirectory(raiz)) {
            return "Erro: pasta nao encontrada: " + diretorioBase + ". Informe o caminho absoluto do projeto.";
        }
        StringBuilder saida = new StringBuilder("Estrutura de " + raiz + "\n");
        int[] total = {0};
        montarArvore(raiz, 0, saida, total);
        if (total[0] > MAX_ITENS_ARVORE) {
            saida.append("... lista cortada em ").append(MAX_ITENS_ARVORE)
                 .append(" itens. Liste uma subpasta para ver o restante.\n");
        }
        return saida.toString();
    }

    private void montarArvore(Path pasta, int nivel, StringBuilder saida, int[] total) {
        if (nivel >= MAX_PROFUNDIDADE) {
            return;
        }
        List<Path> filhos;
        try (Stream<Path> itens = Files.list(pasta)) {
            filhos = itens.sorted(Comparator
                    .comparing((Path p) -> !Files.isDirectory(p))
                    .thenComparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .toList();
        } catch (IOException e) {
            saida.append("  ".repeat(nivel)).append("(sem permissao de leitura)\n");
            return;
        }
        for (Path filho : filhos) {
            boolean ehPasta = Files.isDirectory(filho, LinkOption.NOFOLLOW_LINKS);
            String nome = filho.getFileName().toString();
            if (ehPasta && PASTAS_IGNORADAS.contains(nome)) {
                continue;
            }
            if (++total[0] > MAX_ITENS_ARVORE) {
                return;
            }
            saida.append("  ".repeat(nivel)).append(nome).append(ehPasta ? "/" : "").append('\n');
            if (ehPasta) {
                montarArvore(filho, nivel + 1, saida, total);
            }
        }
    }

    public String lerArquivo(String caminhoArquivo, int linhaInicial) {
        Path arquivo = resolver(caminhoArquivo);
        if (arquivo == null || !Files.isRegularFile(arquivo)) {
            return "Erro: arquivo nao encontrado: " + caminhoArquivo;
        }
        try {
            // toRealPath segue links, para o bloqueio valer sobre o arquivo de verdade
            if (ehSensivel(arquivo) || ehSensivel(arquivo.toRealPath())) {
                return "Leitura bloqueada: o arquivo pode conter senhas ou chaves.";
            }
            if (Files.size(arquivo) > MAX_BYTES_ARQUIVO) {
                return "Erro: arquivo maior que 1 MB. Use a busca por texto.";
            }
            String texto = decodificar(Files.readAllBytes(arquivo));
            if (texto == null) {
                return "Erro: arquivo binario, nao e possivel ler como texto.";
            }
            List<String> linhas = texto.lines().toList();
            if (linhas.isEmpty()) {
                return "(arquivo vazio)";
            }
            int inicio = Math.max(linhaInicial, 1);
            if (inicio > linhas.size()) {
                return "Erro: o arquivo tem apenas " + linhas.size() + " linhas.";
            }
            StringBuilder saida = new StringBuilder("Arquivo: " + arquivo + "\n");
            for (int i = inicio; i <= linhas.size(); i++) {
                String linha = i + ": " + cortar(linhas.get(i - 1), 500) + "\n";
                if (saida.length() + linha.length() > MAX_CARACTERES_LEITURA) {
                    saida.append("... cortado. Para continuar, leia com linhaInicial=").append(i).append('\n');
                    break;
                }
                saida.append(linha);
            }
            return saida.toString();
        } catch (IOException e) {
            return "Erro ao ler o arquivo: " + e.getMessage();
        }
    }

    public String buscarTexto(String diretorioBase, String termo) {
        Path raiz = resolver(diretorioBase);
        if (raiz == null || !Files.isDirectory(raiz)) {
            return "Erro: pasta nao encontrada: " + diretorioBase;
        }
        if (termo == null || termo.isBlank()) {
            return "Erro: informe o termo a buscar.";
        }
        String alvo = termo.toLowerCase(Locale.ROOT);
        List<String> achados = new ArrayList<>();
        int[] visitados = {0};
        try {
            Files.walkFileTree(raiz, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    boolean ignorar = !dir.equals(raiz)
                            && PASTAS_IGNORADAS.contains(dir.getFileName().toString());
                    return ignorar ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path arquivo, BasicFileAttributes attrs) {
                    if (!attrs.isRegularFile() || attrs.size() > MAX_BYTES_ARQUIVO || ehSensivel(arquivo)) {
                        return FileVisitResult.CONTINUE;
                    }
                    if (++visitados[0] > MAX_ARQUIVOS_BUSCA) {
                        return FileVisitResult.TERMINATE;
                    }
                    procurarNoArquivo(raiz, arquivo, alvo, achados);
                    return achados.size() >= MAX_RESULTADOS_BUSCA
                            ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path arquivo, IOException e) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            return "Erro na busca: " + e.getMessage();
        }
        String aviso = achados.size() >= MAX_RESULTADOS_BUSCA || visitados[0] > MAX_ARQUIVOS_BUSCA
                ? "\n... busca interrompida no limite. Use um termo ou pasta mais especificos." : "";
        return achados.isEmpty()
                ? "Nenhuma ocorrencia de '" + termo + "'." + aviso
                : String.join("\n", achados) + aviso;
    }

    private void procurarNoArquivo(Path raiz, Path arquivo, String alvo, List<String> achados) {
        try {
            String texto = decodificar(Files.readAllBytes(arquivo));
            if (texto == null) {
                return;
            }
            List<String> linhas = texto.lines().toList();
            for (int i = 0; i < linhas.size() && achados.size() < MAX_RESULTADOS_BUSCA; i++) {
                if (linhas.get(i).toLowerCase(Locale.ROOT).contains(alvo)) {
                    achados.add(raiz.relativize(arquivo) + ":" + (i + 1) + ": "
                            + cortar(linhas.get(i).strip(), 160));
                }
            }
        } catch (IOException ignorado) {
            // arquivo ilegivel nao interrompe a busca
        }
    }

    private static Path resolver(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            return null;
        }
        try {
            // modelos pequenos as vezes mandam o caminho entre aspas
            String limpo = caminho.strip().replaceAll("^[\"']+|[\"']+$", "");
            return Path.of(limpo).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            return null;
        }
    }

    private static boolean ehSensivel(Path arquivo) {
        String nome = arquivo.getFileName().toString().toLowerCase(Locale.ROOT);
        if (nome.equals(".env") || nome.startsWith(".env.") || nome.startsWith("id_rsa")
                || nome.startsWith("id_ed25519")) {
            return true;
        }
        return EXTENSOES_SECRETAS.stream().anyMatch(nome::endsWith);
    }

    /** UTF-8, com ISO-8859-1 como alternativa. Devolve null para binarios. */
    private static String decodificar(byte[] bytes) {
        for (byte b : bytes) {
            if (b == 0) {
                return null;
            }
        }
        try {
            String texto = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            return texto.startsWith("﻿") ? texto.substring(1) : texto;
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.ISO_8859_1);
        }
    }

    private static String cortar(String texto, int max) {
        return texto.length() <= max ? texto : texto.substring(0, max) + "...";
    }
}

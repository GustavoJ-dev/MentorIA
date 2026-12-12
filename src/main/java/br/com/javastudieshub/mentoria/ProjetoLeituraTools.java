package br.com.javastudieshub.mentoria;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Ferramentas expostas ao modelo. Todas somente leitura.
 */
@Component
public class ProjetoLeituraTools {

    private final LeitorDeProjeto leitor;

    public ProjetoLeituraTools(LeitorDeProjeto leitor) {

        this.leitor = leitor;
    }

    @Tool(description = "Lista a arvore de pastas e arquivos de um projeto. Use primeiro, para conhecer a estrutura.")
    public String listarArquivos(
            @ToolParam(description = "Caminho ABSOLUTO da pasta do projeto") String diretorioBase) {
        return leitor.listarArquivos(diretorioBase);
    }

    @Tool(description = "Le um arquivo de texto ou codigo e devolve o conteudo com numeros de linha.")
    public String lerArquivo(
            @ToolParam(description = "Caminho ABSOLUTO do arquivo") String caminhoArquivo,
            @ToolParam(description = "Linha inicial, para continuar a leitura de arquivos grandes", required = false)
            Integer linhaInicial) {
        return leitor.lerArquivo(caminhoArquivo, linhaInicial == null ? 1 : linhaInicial);
    }

    @Tool(description = "Busca um termo, classe ou configuracao em todos os arquivos de texto do projeto.")
    public String buscarTextoNoProjeto(
            @ToolParam(description = "Caminho ABSOLUTO da pasta do projeto") String diretorioBase,
            @ToolParam(description = "Texto a procurar, sem diferenciar maiusculas de minusculas") String termo) {
        return leitor.buscarTexto(diretorioBase, termo);
    }
}

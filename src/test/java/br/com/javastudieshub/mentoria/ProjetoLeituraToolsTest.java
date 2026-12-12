package br.com.javastudieshub.mentoria;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetoLeituraToolsTest {

    @Mock
    private LeitorDeProjeto leitor;

    @InjectMocks
    private ProjetoLeituraTools tools;

    @Test
    void deveListarArquivosDoProjeto() {
        String diretorio = "/projeto";
        String esperado = "src\npom.xml";

        when(leitor.listarArquivos(diretorio))
                .thenReturn(esperado);

        String resultado = tools.listarArquivos(diretorio);

        assertEquals(esperado, resultado);
        verify(leitor).listarArquivos(diretorio);
    }

    @Test
    void deveLerArquivoComLinhaInicialInformada() {
        String caminho = "/projeto/src/Main.java";
        String esperado = "1: public class Main {}";

        when(leitor.lerArquivo(caminho, 10))
                .thenReturn(esperado);

        String resultado = tools.lerArquivo(caminho, 10);

        assertEquals(esperado, resultado);
        verify(leitor).lerArquivo(caminho, 10);
    }

    @Test
    void deveUsarLinhaUmQuandoLinhaInicialForNula() {
        String caminho = "/projeto/src/Main.java";
        String esperado = "1: public class Main {}";

        when(leitor.lerArquivo(caminho, 1))
                .thenReturn(esperado);

        String resultado = tools.lerArquivo(caminho, null);

        assertEquals(esperado, resultado);
        verify(leitor).lerArquivo(caminho, 1);
    }

    @Test
    void deveBuscarTextoNoProjeto() {
        String diretorio = "/projeto";
        String termo = "SpringBoot";
        String esperado = "Main.java:10";

        when(leitor.buscarTexto(diretorio, termo))
                .thenReturn(esperado);

        String resultado =
                tools.buscarTextoNoProjeto(diretorio, termo);

        assertEquals(esperado, resultado);
        verify(leitor).buscarTexto(diretorio, termo);
    }

    @Test
    void devePropagarExcecaoAoListarArquivos() {
        String diretorio = "/projeto";

        when(leitor.listarArquivos(diretorio))
                .thenThrow(new RuntimeException("Erro de leitura"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> tools.listarArquivos(diretorio)
        );

        assertEquals("Erro de leitura", exception.getMessage());
    }
}

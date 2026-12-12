# 🧠 MentorIA — Agente Arquiteto & Mentor Técnico (MCP Server)

Servidor **MCP (Model Context Protocol)** desenvolvido em **Java 21**, **Spring Boot** e **Spring AI** que atua como um **Engenheiro de Software Principal e Mentor Técnico** diretamente dentro da sua IDE.

Diferente de assistentes que escrevem código pronto para copiar e colar, o **MentorIA** opera estritamente em **modo somente leitura e orientação**: ele inspeciona a estrutura e os arquivos do seu projeto, diagnostica problemas, explica o *porquê* das decisões arquiteturais e ensina o passo a passo e as melhores práticas para **você mesmo** implementar a solução.

---

## ✨ Funcionalidades e Ferramentas (`@Tool` e `@McpPrompt`)

O servidor expõe ferramentas seguras de leitura via transporte **STDIO**:

| Recurso MCP | Tipo | Descrição |
| :--- | :--- | :--- |
| `listarArquivos` | Tool | Mapeia a árvore de diretórios e arquivos do projeto, ignorando pastas pesadas (`.git`, `node_modules`, `target`, `.idea`). |
| `lerArquivo` | Tool | Lê o conteúdo de arquivos de código ou configuração com numeração de linhas e paginação segura. |
| `buscarTextoNoProjeto` | Tool | Busca ocorrências de classes, erros ou configurações em todo o repositório. |
| `mentor-arquitetura` | Prompt | System Prompt estruturado em 4 etapas: *Diagnóstico*, *Plano de Ação*, *Boas Práticas* e *Termos para Pesquisa*. |

> **🔒 Segurança por padrão:** O servidor não possui permissões de escrita, exclusão ou execução de comandos no terminal, e bloqueia automaticamente a leitura de arquivos sensíveis como `.env`, chaves privadas e keystores.

---

## 🛠️ Pré-requisitos

* **Java 21+** (JDK dedicado ou configurado no ambiente)
* **Maven 3.9+** (ou o Maven integrado da sua IDE)
* **Ollama** instalado localmente (para rodar o modelo 100% gratuito e offline)
* **IDE compatível com MCP** (IntelliJ IDEA ou VS Code com a extensão **Continue**)

---

## 🔄 Integração Contínua (GitHub Actions)

O projeto possui um workflow de **CI (Continuous Integration)** em [`.github/workflows/ci.yml`](./.github/workflows/ci.yml), executado automaticamente em:

- **Push** para a branch `master`;
- **Pull Requests** direcionados à branch `master`;
- Execução manual pela aba **Actions** do GitHub (*Run workflow*).

O pipeline roda em um ambiente Ubuntu hospedado pelo GitHub e realiza:

1. Checkout do código do repositório;
2. Configuração do **Temurin JDK 21**;
3. Cache das dependências Maven;
4. Execução de `mvn --batch-mode --no-transfer-progress clean verify`, compilando o projeto e executando os testes.

Essa etapa ajuda a identificar erros de compilação e testes quebrados antes de integrar alterações. O projeto utiliza CI para validação; **não há etapa de deploy ou publicação de imagem/container**, pois isso não faz parte do fluxo atual.

---

## 🚀 Passo a Passo de Instalação e Configuração

### 1. Instalar o Ollama e baixar o modelo local
Instale o [Ollama](https://ollama.com) e baixe o modelo otimizado para código e uso de ferramentas:

```bash
ollama pull qwen2.5-coder:7b
```
*(Alternativa recomendada caso queira chamadas de ferramentas ainda mais nativas: `ollama pull llama3.1:8b`).*

---

### 2. Clonar o repositório e gerar o `.jar`
Clone este projeto e compile o pacote executável:

```bash
git clone https://github.com/GustavoJ-dev/MentorIA.git
cd MentorIA
mvn clean package
```

O arquivo final será gerado em:
`target/MentorIA.jar`

> **💡 Dica para quem usa múltiplas versões de Java na máquina:** Você não precisa alterar sua variável global `JAVA_HOME`. Basta compilar o projeto apontando o SDK para o JDK 21 na sua IDE e referenciar o caminho absoluto do `java.exe` (Java 21) na configuração do Continue.

---

### 3. Configurar na IDE (Extensão Continue)
1. Instale a extensão **Continue** no **IntelliJ IDEA** ou **VS Code**.
2. Abra o arquivo de configuração global do Continue (`%USERPROFILE%\\.continue\\config.yaml` no Windows ou `~/.continue/config.yaml` no Linux/Mac).
3. Copie o conteúdo do arquivo [`continue-config.example.yaml`](./continue-config.example.yaml) deste repositório e substitua os caminhos pelos diretórios reais da sua máquina:
    * `command`: caminho absoluto para o `java.exe` do seu JDK 21.
    * `args`: caminho absoluto para o `MentorIA.jar` dentro da pasta `target`.
4. Salve o arquivo (`Ctrl + S`).
5. No painel do Continue, abra o menu **Tools**:
    * Verifique se o servidor **MentorIA** aparece com status ativo (**bolinha verde**) e com `3 Tools` e `1 Prompt`.
    * Em **Built-in Tools**, marque como **`Excluded`** as ferramentas nativas de edição de arquivos e terminal para garantir que o agente atue exclusivamente como mentor.

---

## 💬 Como Usar no Dia a Dia

1. No painel do Continue, selecione o modo **Agent** (canto inferior esquerdo da caixa de mensagem).
2. Digite **`/`** no chat e selecione o prompt **`mentor-arquitetura`**.
3. Envie sua dúvida informando o caminho do projeto que deseja analisar:

```text
/mentor-arquitetura Analise a estrutura em C:\\meus-projetos\\minha-api e me guie passo a passo sobre como implementar autenticação JWT seguindo as melhores práticas.
```

---

## 🔧 Solução de Problemas Comuns (Troubleshooting)

* **O modelo escreve um JSON no chat em vez de executar a ferramenta (`{"name": ...}`):**
    1. No painel do Continue, acesse **Settings** (engrenagem).
    2. Ative a opção **`System Message Tools`** (ou *Experimental: System Message Tools*).
    3. Se preferir, teste também o modelo `llama3.1:8b` no Ollama.
* **Servidor MCP falhou ao conectar:**
    * Verifique se você rodou `mvn clean package` e se o caminho do `MentorIA.jar` no `config.yaml` está escrito exatamente igual ao arquivo na pasta `target` (sem extensões duplicadas).
    * Consulte os logs internos do servidor em `%USERPROFILE%\\.mentoria\\mentoria.log`.
* **Lentidão ou alto consumo de RAM:**
    * O modelo `qwen2.5-coder:7b` utiliza cerca de 4,7 GB de RAM apenas durante o processamento e é descarregado automaticamente após 5 minutos de inatividade. Em máquinas com 8 GB de RAM, reduza `contextLength` para `4096` no `config.yaml` ou utilize o modelo `llama3.2:3b`.

---

## 📄 Licença

Este projeto é distribuído sob a licença MIT. Sinta-se à vontade para clonar, adaptar o prompt em `src/main/resources/prompts/mentor-arquitetura.md` e evoluir suas próprias ferramentas de estudo.

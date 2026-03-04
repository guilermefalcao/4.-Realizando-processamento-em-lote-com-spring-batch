# 📚 Spring Batch - Conceitos e Arquitetura

## 🎯 Objetivo do Projeto

Processar um arquivo CSV contendo dados de compras de ingressos e importar para o banco de dados MySQL utilizando Spring Batch.

---

## 🏗️ Arquitetura do Spring Batch

```
┌─────────────────────────────────────────────────────────────┐
│                      JobLauncher                            │
│              (Dispara a execução do Job)                    │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                         Job                                 │
│           (Processo completo de importação)                 │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                    Step 1, Step 2, Step N                   │
│              (Etapas do processamento)                      │
│                                                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │ ItemReader   │→ │ItemProcessor │→ │ ItemWriter   │    │
│  │ (Lê CSV)     │  │(Transforma)  │  │(Grava no BD) │    │
│  └──────────────┘  └──────────────┘  └──────────────┘    │
└─────────────────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                    JobRepository                            │
│        (Máquina de estados - armazena metadados)            │
│  - Duração da execução                                      │
│  - Status (STARTED, COMPLETED, FAILED)                      │
│  - Erros de leitura/escrita                                 │
│  - Quantidade de registros processados                      │
└─────────────────────────────────────────────────────────────┘
```

---

## 📖 Conceitos Fundamentais

### 1. **Job**
- Representa o **processo completo** de processamento em lote
- Pode conter **um ou vários Steps**
- Exemplo: "Importação de Ingressos"

### 2. **Step**
- Representa uma **etapa** dentro do Job
- Cada Step contém:
  - **ItemReader**: Lê os dados da origem (CSV, banco, API, etc)
  - **ItemProcessor**: Processa/transforma os dados (opcional)
  - **ItemWriter**: Escreve os dados no destino (banco, arquivo, etc)

### 3. **Chunk (Pedaço)**
- **O que é?** Estratégia de processamento em lotes menores
- **Como funciona?**
  - Lê N registros (ex: 10 registros)
  - Processa esses N registros
  - Escreve esses N registros de uma vez
  - Faz commit da transação
  - Repete até processar todos os dados

**Exemplo:**
```
Arquivo com 100 registros + Chunk size = 10

Ciclo 1: Lê 10 → Processa 10 → Escreve 10 → Commit
Ciclo 2: Lê 10 → Processa 10 → Escreve 10 → Commit
...
Ciclo 10: Lê 10 → Processa 10 → Escreve 10 → Commit
```

**Vantagens:**
- ✅ Melhor performance (menos commits)
- ✅ Controle de memória (não carrega tudo de uma vez)
- ✅ Recuperação de falhas (pode retomar do último chunk)

### 4. **ItemReader**
- **Responsabilidade**: Ler dados da origem
- **Tipos comuns**:
  - `FlatFileItemReader` - Arquivos CSV, TXT
  - `JdbcCursorItemReader` - Banco de dados
  - `JsonItemReader` - Arquivos JSON

### 5. **ItemProcessor**
- **Responsabilidade**: Transformar/validar dados
- **Opcional**: Pode ser omitido se não houver transformação
- **Exemplo**: Converter String para LocalDate, validar CPF, etc

### 6. **ItemWriter**
- **Responsabilidade**: Escrever dados no destino
- **Tipos comuns**:
  - `JpaItemWriter` - Banco de dados via JPA
  - `JdbcBatchItemWriter` - Banco de dados via JDBC
  - `FlatFileItemWriter` - Arquivos

### 7. **JobLauncher**
- **Responsabilidade**: Disparar a execução do Job
- Pode ser executado:
  - Automaticamente na inicialização
  - Via endpoint REST
  - Via scheduler (agendamento)

### 8. **JobRepository**
- **Responsabilidade**: Armazenar metadados das execuções
- **Funciona como uma "máquina de estados"**
- **Armazena**:
  - Status da execução (STARTED, COMPLETED, FAILED)
  - Duração da execução
  - Quantidade de registros lidos/escritos
  - Erros ocorridos
  - Parâmetros utilizados

**Tabelas do JobRepository:**
- `batch_job_instance` - Instâncias únicas de jobs
- `batch_job_execution` - Execuções dos jobs
- `batch_job_execution_params` - Parâmetros das execuções
- `batch_step_execution` - Execuções dos steps
- `batch_job_execution_context` - Contexto de execução

---

## 🗂️ Estrutura do Projeto

```
src/main/java/br/com/alura/codetickets/
├── CodeticketApplication.java          # Classe principal
├── Importacao.java                     # Entidade JPA (tabela importacao)
└── ImportacaoJobConfiguration.java     # Configuração do Job
```

---

## 📋 Fluxo de Processamento

### Nosso Caso de Uso: Importação de Ingressos

**Origem:** Arquivo `files/dados.csv`
```
CPF;Nome;Data Nascimento;Evento;Data Evento;Tipo Ingresso;Valor
123.456.789-00;João Silva;1985-04-23;Roberto Carlos;2024-09-15;Pista;120.50
```

**Destino:** Tabela `importacao` no MySQL

**Processo:**
1. **ItemReader** lê cada linha do CSV
2. **ItemProcessor** converte String → Objeto Importacao
3. **ItemWriter** salva no banco de dados
4. **JobRepository** registra o progresso

---

## 🔧 Componentes Criados

### 1. **Importacao.java** ✅
- Entidade JPA que representa a tabela `importacao`
- Mapeia os campos do CSV para colunas do banco
- Anotações: `@Entity`, `@Table`, `@Id`, `@GeneratedValue`
- **Campos**:
  - `id` (Long) - Chave primária auto incremento
  - `cpf` (String) - CPF do cliente
  - `cliente` (String) - Nome do cliente
  - `nascimento` (LocalDate) - Data de nascimento
  - `evento` (String) - Nome do evento
  - `data` (LocalDate) - Data do evento
  - `tipoIngresso` (String) - Tipo do ingresso (Pista, Camarote, etc)
  - `valor` (Double) - Valor do ingresso
  - `horaImportacao` (LocalDateTime) - Data e hora da importação
- **Constraint de Unicidade**: `@UniqueConstraint(columnNames = {"cpf", "evento", "data", "tipo_ingresso"})`
  - Evita duplicação de compras idênticas
  - Permite que o mesmo cliente compre múltiplos ingressos diferentes

### 2. **CodeticketApplication.java** ✅
- Classe principal do Spring Boot
- Inicializa o contexto da aplicação
- Anotação: `@SpringBootApplication`

### 3. **ImportacaoJobConfiguration.java** ✅
- Classe de configuração do Job de importação
- Anotação: `@Configuration`
- **Beans configurados**:

#### 3.1. **job()** - Configuração do Job
```java
@Bean
public Job job(Step passoInicial, JobRepository jobRepository)
```
- Nome: "geracao-tickets"
- Usa `RunIdIncrementer()` para gerar ID único em cada execução
- Inicia com o Step "passoInicial"

#### 3.2. **passoInicial()** - Configuração do Step
```java
@Bean
public Step passoInicial(ItemReader, ItemProcessor, ItemWriter, JobRepository)
```
- **Chunk size**: 200 registros
- **Fluxo**: Reader → Processor → Writer → Commit
- Processa 200 registros por vez para otimizar performance

#### 3.3. **reader()** - ItemReader (FlatFileItemReader)
```java
@Bean
public ItemReader<Importacao> reader()
```
- Lê arquivo `files/dados.csv`
- **Delimitador**: ponto e vírgula (`;`)
- **Comentários**: linhas iniciadas com `--` são ignoradas
- **Colunas**: cpf, cliente, nascimento, evento, data, tipoIngresso, valor
- Usa `ImportacaoMapper` customizado para conversão

#### 3.4. **processor()** - ItemProcessor
```java
@Bean
public ItemProcessor<Importacao, Importacao> processor()
```
- Adiciona `horaImportacao` com `LocalDateTime.now()`
- Registra data e hora exata da importação de cada registro

#### 3.5. **writer()** - ItemWriter (JdbcBatchItemWriter)
```java
@Bean
public ItemWriter<Importacao> writer(DataSource dataSource)
```
- Usa **INSERT IGNORE** para evitar duplicação
- **Named Parameters**: `:cpf`, `:cliente`, `:nascimento`, etc
- Mapeamento automático via `BeanPropertyItemSqlParameterSourceProvider`
- **`.assertUpdates(false)`**: Permite INSERT IGNORE sem erro quando não insere (duplicata)
- Executa inserções em lote (batch) para melhor performance

### 4. **ImportacaoProcessor.java** ✅ (Nova classe)
- Implementa `ItemProcessor<Importacao, Importacao>`
- Calcula taxa administrativa baseada no tipo de ingresso
- **Regras de Negócio**:
  - VIP: R$ 130,00
  - Camarote: R$ 80,00
  - Outros (Pista, Pista Premium, Arquibancada): R$ 50,00
- Usa `equalsIgnoreCase()` para comparação case-insensitive
- Executado entre o reader e o writer para cada registro

### 5. **ImportacaoMapper.java** ✅
- Implementa `FieldSetMapper<Importacao>`
- Converte cada linha do CSV em objeto `Importacao`
- **Conversões realizadas**:
  - String → LocalDate (nascimento e data do evento)
  - String → Double (valor)
  - Formatação de datas: `DateTimeFormatter.ofPattern("yyyy-MM-dd")`
- Define `horaImportacao` com `LocalDateTime.now()`

### 6. **DataSourceConfig.java** ✅
- Classe de configuração do DataSource e TransactionManager
- Anotação: `@Configuration`
- **Beans configurados**:

#### 5.1. **dataSource()** - Configuração do DataSource
```java
@Bean
@Primary
public DataSource dataSource()
```
- Cria `HikariDataSource` (pool de conexões)
- Lê configurações do `application.properties`:
  - `spring.datasource.url`
  - `spring.datasource.username`
  - `spring.datasource.password`
  - `spring.datasource.driver-class-name`
- Anotação `@Primary` define como DataSource padrão

#### 5.2. **transactionManager()** - Configuração do TransactionManager
```java
@Bean
@Primary
public PlatformTransactionManager transactionManager(DataSource dataSource)
```
- Cria `DataSourceTransactionManager`
- Gerencia transações do Spring Batch (commits e rollbacks)
- Necessário para processamento em chunks

### 7. **ImportacaoController.java** ✅ (Nova classe)
- Controller REST para gerenciar importação via HTTP
- Anotação: `@Controller`
- **Endpoints configurados**:

#### 7.1. **GET /importar** - Disparo via API
```java
@GetMapping("/importar")
@ResponseBody
public String importarArquivo() throws Exception
```
- Dispara job manualmente via URL
- Retorna mensagem de sucesso/erro em texto
- Usa `JobParametersBuilder` com timestamp para garantir unicidade

#### 7.2. **GET /** - Página inicial
```java
@GetMapping("/")
public String index(Model model)
```
- Interface web para gerenciar importações
- Lista arquivos pendentes (pasta `files/`)
- Lista arquivos importados (pasta `imported-files/`)
- Botão para executar importação

#### 7.3. **POST /executar-importacao** - Execução via botão
```java
@PostMapping("/executar-importacao")
public String executarImportacao() throws Exception
```
- Executa job via botão na interface web
- Redireciona para página inicial após execução

#### 7.4. **GET /consultar-ingressos** - Consulta de dados
```java
@GetMapping("/consultar-ingressos")
public String consultarIngressos(Model model)
```
- Exibe todos os registros da tabela `importacao`
- Tabela completa com formatação e badges coloridos

### 8. **ImportacaoRepository.java** ✅ (Nova interface)
- Interface JPA para acesso aos dados
- Extends `JpaRepository<Importacao, Long>`
- Métodos herdados automaticamente:
  - `findAll()` - Busca todos os registros
  - `findById()` - Busca por ID
  - `save()` - Salva registro
  - `delete()` - Deleta registro

### 9. **Tasklet de Movimentação de Arquivos** ✅
- Implementada no `ImportacaoJobConfiguration`
- **moverArquivosTasklet()** - Bean Tasklet
- **moverArquivosStep()** - Step que executa a Tasklet

#### Responsabilidades da Tasklet:
- Criar pasta `imported-files/` se não existir
- Listar todos os arquivos `.csv` da pasta `files/`
- Mover cada arquivo para `imported-files/`
- Adicionar timestamp no nome: `arquivo_20260304_103015.csv`
- Registrar logs de sucesso/erro
- Exibir resumo da operação

#### Fluxo da Tasklet:
```java
1. Verifica/cria pasta destino
2. Lista arquivos .csv
3. Para cada arquivo:
   ├─ Gera timestamp
   ├─ Cria novo nome com timestamp
   ├─ Move arquivo (Files.move)
   └─ Registra log
4. Exibe resumo (sucessos/erros)
5. Retorna RepeatStatus.FINISHED
```

### 10. **MultiResourceItemReader** ✅
- Implementado inline no `ImportacaoJobConfiguration`
- Usa `@StepScope` para criação dinâmica
- **Funcionalidades**:
  - Lista TODOS os arquivos `.csv` da pasta `files/`
  - Processa múltiplos arquivos sequencialmente
  - Criado dinamicamente a cada execução (evita erro de arquivo não encontrado)
  - Usa `FlatFileItemReader` como delegate

### 11. **Interface Web (Thymeleaf)** ✅

#### 11.1. **index.html** - Página inicial
- Design moderno com gradiente roxo
- Cards para arquivos pendentes e importados
- Botão "IMPORTAR ARQUIVOS AGORA"
- Botão "CONSULTAR INGRESSOS" (aparece após importação)
- Badges com contadores
- Responsivo (grid adaptativo)

#### 11.2. **consultar-ingressos.html** - Página de consulta
- Tabela completa com todos os ingressos
- Colunas: ID, CPF, Cliente, Nascimento, Evento, Data, Tipo, Valor, Taxa, Importado em
- Badges coloridos por tipo:
  - 🟡 VIP (dourado)
  - 🔴 Camarote (vermelho)
  - 🔵 Pista (azul)
  - ⚪ Outros (cinza)
- Formatação de datas (dd/MM/yyyy)
- Formatação de valores (R$ 100,00)
- Card de estatísticas
- Botão "Voltar"
- Estado vazio se não houver dados

---

## 🎯 Implementação Completa - Atualizada

### ✅ Funcionalidades Implementadas

1. **Leitura de Múltiplos CSV** - MultiResourceItemReader com @StepScope
2. **Processamento com Regras de Negócio** - ImportacaoProcessor calcula taxa administrativa
3. **Escrita no Banco** - JdbcBatchItemWriter com INSERT IGNORE
4. **Prevenção de Duplicatas** - Constraint única + INSERT IGNORE + assertUpdates(false)
5. **Processamento em Chunks** - 200 registros por vez
6. **Gerenciamento de Transações** - DataSourceTransactionManager
7. **Mapeamento Customizado** - Conversão manual de tipos com formatação de datas
8. **Movimentação de Arquivos** - Tasklet move arquivos processados com timestamp
9. **Disparo Manual via HTTP** - Endpoints REST para controle do job
10. **Interface Web** - Páginas HTML para gerenciar e visualizar importações
11. **Consulta de Dados** - Repository JPA para acesso aos dados importados

### 📊 Fluxo Completo de Execução - Atualizado

```
1. Usuário acessa http://localhost:8080/
   ↓
2. Interface web exibe arquivos pendentes e importados
   ↓
3. Usuário clica em "IMPORTAR ARQUIVOS AGORA"
   ↓
4. Controller dispara JobLauncher com parâmetros únicos
   ↓
5. Job "geracao-tickets" inicia com 2 Steps:
   ↓
   Step 1: passo-inicial (Chunk-oriented)
   ├─ MultiResourceItemReader lista arquivos .csv dinamicamente
   ├─ Para cada arquivo:
   │  ├─ Lê 200 linhas (chunk)
   │  ├─ ImportacaoProcessor calcula taxa administrativa
   │  ├─ JdbcBatchItemWriter executa INSERT IGNORE em lote
   │  └─ TransactionManager faz commit
   └─ Repete até processar todos os arquivos
   ↓
   Step 2: mover-arquivos (Tasklet)
   ├─ Cria pasta imported-files/ se não existir
   ├─ Lista arquivos .csv da pasta files/
   ├─ Move cada arquivo com timestamp
   └─ Exibe resumo da operação
   ↓
6. JobRepository registra status COMPLETED
   ↓
7. Página recarrega mostrando arquivos movidos
   ↓
8. Usuário clica em "CONSULTAR INGRESSOS"
   ↓
9. Repository busca todos os registros do banco
   ↓
10. Página exibe tabela formatada com badges coloridos
```

### 🔄 Fluxo de Steps no Job

```
Job: geracao-tickets
├─ Step 1: passo-inicial (Chunk-oriented)
│  ├─ ItemReader: MultiResourceItemReader
│  │  └─ Delegate: FlatFileItemReader
│  ├─ ItemProcessor: ImportacaoProcessor
│  │  └─ Calcula taxaAdm baseado em tipoIngresso
│  └─ ItemWriter: JdbcBatchItemWriter
│     └─ INSERT IGNORE com assertUpdates(false)
│
└─ Step 2: mover-arquivos (Tasklet)
   └─ moverArquivosTasklet
      ├─ Cria pasta destino
      ├─ Lista arquivos .csv
      ├─ Move com timestamp
      └─ Exibe resumo
```

### 🛡️ Prevenção de Duplicatas

**Problema**: Executar o programa múltiplas vezes duplicava os dados

**Solução Implementada**:
1. **Constraint de Chave Única Composta**:
   - CPF + Evento + Data + Tipo de Ingresso = Compra única
   - Permite múltiplas compras diferentes do mesmo cliente
   - Bloqueia apenas compras idênticas

2. **INSERT IGNORE**:
   - Ignora silenciosamente registros duplicados
   - Não gera erro, apenas pula o registro
   - Continua processando os demais

3. **assertUpdates(false)**:
   - Desabilita validação de linhas afetadas
   - Permite que INSERT IGNORE retorne 0 linhas sem erro

**Exemplos de Comportamento**:

✅ **PERMITIDO** (compras diferentes):
```
123.456.789-00 | Roberto Carlos | 2024-09-15 | Pista    | 120.50 ✓
123.456.789-00 | Roberto Carlos | 2024-09-15 | Camarote | 350.00 ✓
123.456.789-00 | Ivete Sangalo  | 2024-10-20 | Pista    | 100.00 ✓
```

❌ **BLOQUEADO** (compra idêntica):
```
123.456.789-00 | Roberto Carlos | 2024-09-15 | Pista | 120.50 ✓ (1ª vez)
123.456.789-00 | Roberto Carlos | 2024-09-15 | Pista | 120.50 ✗ (duplicata)
```

---

## 🐛 Problemas Resolvidos

### 1. **Spring Boot 4.0.3 → 3.3.0**
- **Problema**: API incompatível com Spring Batch
- **Solução**: Downgrade para versão 3.3.0

### 2. **horaImportacao só mostrava data**
- **Problema**: Campo definido como `LocalDate`
- **Solução**: Alterado para `LocalDateTime`

### 3. **Duplicação de dados**
- **Problema**: Executar múltiplas vezes duplicava registros
- **Solução**: Constraint única + INSERT IGNORE + assertUpdates(false)

### 4. **EmptyResultDataAccessException**
- **Problema**: INSERT IGNORE retorna 0 linhas afetadas
- **Solução**: Adicionar `.assertUpdates(false)` no writer

### 5. **Arquivo não encontrado após primeira execução**
- **Problema**: Reader criado no startup lista arquivos que são movidos durante execução
- **Solução**: Usar `@StepScope` no reader para criação dinâmica a cada execução

### 6. **Erro de sintaxe Thymeleaf em expressões ternárias**
- **Problema**: Múltiplas expressões ternárias em linhas separadas
- **Solução**: Usar `#strings.toLowerCase()` e parênteses para aninhamento correto

---

## 🎓 Aprendizados das Aulas

### Aula 1: Configuração Inicial e ItemWriter
1. ✅ A importância de definir um **ItemWriter** no Spring Batch para escrita de dados no banco
2. ✅ A necessidade de configurar um **DataSource** para conectar o ItemWriter ao banco de dados
3. ✅ Como criar a classe **DataSourceConfig** para centralizar as configurações de DataSource e TransactionManager
4. ✅ Como configurar e utilizar um **FieldSetMapper** para personalizar a criação do objeto Importacao
5. ✅ Como executar a aplicação e testar o processamento em lote, identificando e corrigindo bugs nas configurações
6. ✅ Como prevenir duplicação de dados usando **constraint única** + **INSERT IGNORE**
7. ✅ Como usar **assertUpdates(false)** para permitir INSERT IGNORE sem erros

### Aula 2: ItemProcessor e Tasklet
1. ✅ A importância de **testar o job** antes de colocar o projeto em produção, para garantir a persistência correta dos dados
2. ✅ O conceito de **ItemProcessor** no Spring Batch e sua implementação em uma classe para processar dados antes de gravá-los
3. ✅ Como implementar regras de negócio no processor (cálculo de taxa administrativa)
4. ✅ Como implementar uma **Tasklet** para executar tarefas simples, como mover arquivos, e integrá-la ao job
5. ✅ Como criar um **endpoint REST** no projeto para disparar o Job via requisição HTTP
6. ✅ Como usar `@StepScope` para criar beans dinamicamente a cada execução
7. ✅ Como processar **múltiplos arquivos** usando `MultiResourceItemReader`

### Aula 3: Interface Web e Consulta de Dados
1. ✅ Como criar uma **interface web** com Thymeleaf para gerenciar importações
2. ✅ Como usar **Spring Data JPA** para consultar dados importados
3. ✅ Como criar **endpoints REST** para diferentes funcionalidades (importar, consultar)
4. ✅ Como formatar dados na view (datas, valores monetários)
5. ✅ Como usar **badges coloridos** para categorizar dados visualmente
6. ✅ Como implementar **estado vazio** em interfaces web
7. ✅ Como integrar **múltiplos Steps** em um Job (chunk-oriented + tasklet)

---

## 📚 Referências

- [Spring Batch Documentation](https://docs.spring.io/spring-batch/docs/current/reference/html/)
- [Spring Batch - Chunk-Oriented Processing](https://docs.spring.io/spring-batch/docs/current/reference/html/step.html#chunkOrientedProcessing)
- [JdbcBatchItemWriter](https://docs.spring.io/spring-batch/docs/current/api/org/springframework/batch/item/database/JdbcBatchItemWriter.html)
- [FlatFileItemReader](https://docs.spring.io/spring-batch/docs/current/api/org/springframework/batch/item/file/FlatFileItemReader.html)

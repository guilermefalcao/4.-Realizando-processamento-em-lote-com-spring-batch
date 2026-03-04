# Curso Alura - Realizando Processamento em Lote com Spring Batch

## 📋 Sobre o Projeto

Projeto do curso da Alura focado em processamento em lote (batch processing) utilizando Spring Batch. O sistema é voltado para um site de venda de ingressos, onde será implementado o processamento em lote para:

- Emissão de tickets
- Processamento de grandes volumes de dados
- Coleta e envio de dados de vendas do dia

## 🎯 Objetivo

Aprender a utilizar o Spring Batch para processar grandes volumes de dados de forma eficiente, aplicando conceitos de processamento em lote em um cenário real de venda de ingressos.

## 🛠️ Tecnologias e Versões

### Java
- **Versão Utilizada**: Java 17.0.12 ✅
- **Versão Recomendada pelo Curso**: Java 21
- **Status**: Java 17 é compatível e funcional para o projeto

### Spring Boot
- **Versão**: 4.0.3
- **Framework**: Spring Batch + Spring Data JPA + Spring Web

### Banco de Dados
- **Banco Utilizado**: MySQL 8.0.41 ✅
- **Recomendado pelo Curso**: PostgreSQL
- **Porta**: 3306
- **Database**: codetickets_db
- **Ferramenta de Gerenciamento**: DBeaver

### Dependências do Projeto (spring.io)

Ao criar o projeto no [Spring Initializr](https://start.spring.io/), selecione:

1. **Spring Batch** - Processamento em lote
2. **Spring Data JPA** - Persistência de dados
3. **Spring Web** - Servidor web (mantém aplicação rodando)
4. **MySQL Driver** - Conector MySQL (`mysql-connector-j`)
5. **PostgreSQL Driver** (opcional) - Caso queira usar PostgreSQL

## 📝 Configuração do Ambiente

### 1. Banco de Dados MySQL

```sql
CREATE DATABASE codetickets_db;
```

### 2. Configuração application.properties

```properties
spring.application.name=codeticket

# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/codetickets_db
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Spring Batch
spring.batch.jdbc.initialize-schema=always
spring.batch.job.enabled=false
spring.sql.init.mode=always
```

### 3. Tabelas do Spring Batch Criadas

O Spring Batch cria automaticamente 9 tabelas de controle:

- `batch_job_instance` - Instâncias únicas de jobs
- `batch_job_execution` - Execuções dos jobs
- `batch_job_execution_params` - Parâmetros das execuções
- `batch_job_execution_context` - Contexto de execução do job
- `batch_step_execution` - Execuções dos steps
- `batch_step_execution_context` - Contexto de execução dos steps
- `batch_job_seq` - Sequência para IDs de jobs
- `batch_job_execution_seq` - Sequência para IDs de execuções
- `batch_step_execution_seq` - Sequência para IDs de steps

## 🚀 Como Executar

### Via Terminal (PowerShell)

```powershell
.\mvnw spring-boot:run
```

### Via VS Code

1. Abra `CodeticketApplication.java`
2. Pressione **F5** ou clique no ícone ▶️
3. A aplicação rodará na porta 8080

### Parar a Aplicação

Pressione **Ctrl + C** no terminal

## 📚 Conceitos Abordados

- Processamento em lote (Batch Processing)
- Spring Batch Framework
- Jobs e Steps
- Readers, Processors e Writers
- Gerenciamento de transações em lote
- Tratamento de grandes volumes de dados
- Integração com banco de dados relacional

## 🔧 Alterações Realizadas

### 1. Dependências Adicionadas
- `spring-boot-starter-web` - Para manter a aplicação rodando

### 2. Arquivos Criados
- `.vscode/launch.json` - Configuração de debug no VS Code
- `src/main/resources/schema.sql` - Script SQL para criar tabelas do Spring Batch
- `.env` - Variáveis de ambiente (não versionado)

### 3. Configurações
- `application.properties` - Configurado para MySQL com credenciais
- `.gitignore` - Adicionado `.env` para não versionar credenciais
- `spring.sql.init.mode=always` - Executa schema.sql automaticamente
- `spring.batch.job.enabled=false` - Desabilita execução automática de jobs

## ⚠️ Observações Importantes

1. **Credenciais no Código**: As credenciais estão fixas no `application.properties` para facilitar o desenvolvimento local. Em produção, use variáveis de ambiente.

2. **Compatibilidade MySQL**: O projeto foi adaptado para usar MySQL ao invés de PostgreSQL. Ambos são totalmente compatíveis com Spring Batch.

3. **Java 17 vs Java 21**: O curso recomenda Java 21, mas o projeto funciona perfeitamente com Java 17.

4. **Spring Boot 4.0.3**: Versão mais recente com algumas mudanças de API em relação a versões anteriores.

## 📦 Estrutura do Projeto

```
4. Realizando processamento em lote com spring batch/
├── files/
│   └── dados.csv
├── src/
│   ├── main/
│   │   ├── java/br/com/alura/demo/
│   │   │   └── CodeticketApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── schema.sql
│   └── test/
├── .vscode/
│   └── launch.json
├── .env
├── .gitignore
├── pom.xml
└── README.md
```

## 📄 Arquivo CSV de Dados

O arquivo `files/dados.csv` contém os dados de importação de compras de ingressos com o formato:

```
CPF;Nome;Data Nascimento;Evento;Data Evento;Tipo Ingresso;Valor
```

**Exemplo:**
```
123.456.789-00;João Silva;1985-04-23;Roberto Carlos;2024-09-15;Pista;120.50
```

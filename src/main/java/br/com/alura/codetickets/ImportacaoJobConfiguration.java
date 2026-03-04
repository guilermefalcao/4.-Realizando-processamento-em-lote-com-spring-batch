package br.com.alura.codetickets;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.MultiResourceItemReader;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Classe de configuração do Job de importação de ingressos.
 * 
 * Responsável por definir:
 * - Job: Processo completo de importação
 * - Steps: Etapas do job (importação e movimentação de arquivos)
 * - ItemReader: Lê os dados do arquivo CSV
 * - ItemProcessor: Processa/transforma os dados
 * - ItemWriter: Escreve os dados no banco de dados
 * - Tasklet: Move arquivos processados para pasta de destino
 */
@Configuration
public class ImportacaoJobConfiguration {

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * Configura o Job de geração de tickets.
     * 
     * Fluxo do Job:
     * 1. passoInicial - Lê CSV, processa e grava no banco
     * 2. moverArquivosStep - Move arquivo processado para pasta imported-files
     * 
     * Se o passoInicial falhar, o moverArquivosStep NÃO será executado.
     * 
     * @param passoInicial - Step de importação dos dados
     * @param moverArquivosStep - Step de movimentação do arquivo
     * @param jobRepository - Repositório que armazena metadados das execuções
     * @return Job configurado e pronto para execução
     */
    @Bean
    public Job job(Step passoInicial, Step moverArquivosStep, JobRepository jobRepository) {
        return new JobBuilder("geracao-tickets", jobRepository)
                .start(passoInicial)              // 1º: Importa dados do CSV
                .next(moverArquivosStep)          // 2º: Move arquivo para pasta de processados
                .incrementer(new RunIdIncrementer())
                .build();
    }

    /**
     * Configura o Step (passo) de processamento.
     * 
     * Este Step realiza o processamento em chunks (lotes):
     * 1. Lê 200 registros do CSV (reader)
     * 2. Processa os 200 registros (processor) - calcula taxa administrativa
     * 3. Escreve os 200 registros no banco (writer)
     * 4. Faz commit da transação
     * 5. Repete até processar todos os registros
     * 
     * @param reader - Responsável por ler os dados do arquivo CSV
     * @param processor - Responsável por calcular taxa administrativa
     * @param writer - Responsável por escrever os dados no banco de dados
     * @param jobRepository - Repositório que armazena metadados das execuções
     * @return Step configurado
     */
    @Bean
    public Step passoInicial(ItemReader<Importacao> reader,
                             ImportacaoProcessor processor,
                             ItemWriter<Importacao> writer, 
                             JobRepository jobRepository) {
        return new StepBuilder("passo-inicial", jobRepository)
                .<Importacao, Importacao>chunk(200, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    /**
     * Configura o ImportacaoProcessor customizado.
     * 
     * Este processor é responsável por:
     * - Calcular a taxa administrativa baseada no tipo de ingresso
     * - Aplicar regras de negócio durante o processamento
     * 
     * Regras de Taxa:
     * - VIP: R$ 130,00
     * - Camarote: R$ 80,00
     * - Outros: R$ 50,00
     * 
     * @return ImportacaoProcessor configurado
     */
    @Bean
    public ImportacaoProcessor processor() {
        return new ImportacaoProcessor();
    }

    /**
     * Configura o ItemReader para ler TODOS os arquivos CSV da pasta files/.
     * 
     * @StepScope garante que o reader é criado dinamicamente a cada execução,
     * listando os arquivos que existem no momento da execução.
     * 
     * Usa MultiResourceItemReader para processar múltiplos arquivos.
     * 
     * @return ItemReader configurado para ler todos os arquivos CSV
     */
    @Bean
    @StepScope
    public ItemReader<Importacao> reader() {
        // Lista todos os arquivos CSV da pasta files/ no momento da execução
        File pastaFiles = new File("files");
        File[] arquivosCsv = pastaFiles.listFiles((dir, name) -> name.endsWith(".csv"));
        
        // Converte File[] para Resource[]
        Resource[] resources;
        if (arquivosCsv != null && arquivosCsv.length > 0) {
            resources = Arrays.stream(arquivosCsv)
                    .map(FileSystemResource::new)
                    .toArray(Resource[]::new);
        } else {
            resources = new Resource[0];
        }
        
        // Cria o MultiResourceItemReader
        MultiResourceItemReader<Importacao> multiReader = new MultiResourceItemReader<>();
        multiReader.setResources(resources);
        multiReader.setDelegate(createDelegate());
        
        return multiReader;
    }
    
    /**
     * Cria o FlatFileItemReader delegate para processar cada arquivo CSV.
     * 
     * @return FlatFileItemReader configurado
     */
    private FlatFileItemReader<Importacao> createDelegate() {
        FlatFileItemReader<Importacao> reader = new FlatFileItemReader<>();
        reader.setLinesToSkip(1);  // Pula linha de comentário
        reader.setLineMapper((line, lineNumber) -> {
            // Ignora linhas de comentário
            if (line.startsWith("--")) {
                return null;
            }
            
            // Divide a linha pelos delimitadores
            String[] campos = line.split(";");
            
            // Cria objeto Importacao
            Importacao importacao = new Importacao();
            importacao.setCpf(campos[0]);
            importacao.setCliente(campos[1]);
            importacao.setNascimento(LocalDate.parse(campos[2]));
            importacao.setEvento(campos[3]);
            importacao.setData(LocalDate.parse(campos[4]));
            importacao.setTipoIngresso(campos[5]);
            importacao.setValor(Double.parseDouble(campos[6]));
            importacao.setHoraImportacao(LocalDateTime.now());
            
            return importacao;
        });
        
        return reader;
    }

    /**
     * Configura o ItemWriter para gravar os dados no banco de dados.
     * 
     * O JdbcBatchItemWriter executa INSERT em lote (batch) para melhor performance.
     * Ao invés de executar 200 INSERTs individuais, executa 1 batch com 200 registros.
     * 
     * Named Parameters (:cpf, :cliente, :taxaAdm, etc) são mapeados automaticamente
     * para os getters do objeto Importacao (getCpf(), getCliente(), getTaxaAdm(), etc).
     * 
     * @param dataSource - Conexão com o banco de dados (injetada automaticamente pelo Spring)
     * @return ItemWriter configurado para inserir na tabela importacao
     */
    @Bean
    public ItemWriter<Importacao> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Importacao>()
                .dataSource(dataSource)
                .sql("INSERT IGNORE INTO importacao (cpf, cliente, nascimento, evento, data, tipo_ingresso, valor, hora_importacao, taxa_adm) " +
                     "VALUES (:cpf, :cliente, :nascimento, :evento, :data, :tipoIngresso, :valor, :horaImportacao, :taxaAdm)")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .assertUpdates(false)
                .build();
    }

    /**
     * Configura o Step de movimentação de arquivos.
     * 
     * Este Step é executado APÓS o sucesso da importação.
     * Move o arquivo CSV processado da pasta "files" para "imported-files".
     * 
     * Se o passoInicial falhar, este Step NÃO será executado.
     * 
     * @param moverArquivosTasklet - Tasklet que realiza a movimentação
     * @param jobRepository - Repositório de metadados
     * @return Step configurado
     */
    @Bean
    public Step moverArquivosStep(Tasklet moverArquivosTasklet, JobRepository jobRepository) {
        return new StepBuilder("mover-arquivos", jobRepository)
                .tasklet(moverArquivosTasklet, transactionManager)
                .build();
    }

    /**
     * Configura a Tasklet de movimentação de arquivos.
     * 
     * Tasklet é uma tarefa simples e única (diferente de chunk que processa em lotes).
     * 
     * Responsabilidades:
     * - Criar pasta "imported-files" se não existir
     * - Mover arquivos .csv da pasta "files" para "imported-files"
     * - Adicionar timestamp no nome do arquivo (ex: dados_20260304_103015.csv)
     * - Registrar logs de sucesso ou erro
     * 
     * @return Tasklet configurada
     */
    @Bean
    public Tasklet moverArquivosTasklet() {
        return (StepContribution contribution, ChunkContext chunkContext) -> {
            // Define pastas de origem e destino
            File pastaOrigem = new File("files");
            File pastaDestino = new File("imported-files");
            
            // Cria pasta de destino se não existir
            if (!pastaDestino.exists()) {
                boolean criada = pastaDestino.mkdirs();
                if (criada) {
                    System.out.println("✅ Pasta 'imported-files' criada com sucesso!");
                } else {
                    System.err.println("❌ Erro ao criar pasta 'imported-files'");
                    return RepeatStatus.FINISHED;
                }
            }
            
            // Lista todos os arquivos .csv da pasta origem
            File[] arquivos = pastaOrigem.listFiles((dir, name) -> name.endsWith(".csv"));
            
            // Verifica se encontrou arquivos
            if (arquivos == null || arquivos.length == 0) {
                System.out.println("⚠️  Nenhum arquivo CSV encontrado para mover.");
                return RepeatStatus.FINISHED;
            }
            
            // Formata data/hora para adicionar ao nome do arquivo
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
            String timestamp = LocalDateTime.now().format(formatter);
            
            // Move cada arquivo encontrado
            int sucessos = 0;
            int erros = 0;
            
            for (File arquivo : arquivos) {
                try {
                    // Cria novo nome com timestamp: dados_20260304_103015.csv
                    String nomeOriginal = arquivo.getName();
                    String nomeBase = nomeOriginal.substring(0, nomeOriginal.lastIndexOf('.'));
                    String extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf('.'));
                    String novoNome = nomeBase + "_" + timestamp + extensao;
                    
                    File destino = new File(pastaDestino, novoNome);
                    
                    // Move o arquivo (substitui se já existir)
                    Files.move(arquivo.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    
                    System.out.println("✅ Arquivo movido com sucesso: " + nomeOriginal + " → " + novoNome);
                    System.out.println("📅 Data/Hora do processamento: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                    sucessos++;
                    
                } catch (IOException e) {
                    System.err.println("❌ Erro ao mover arquivo " + arquivo.getName() + ": " + e.getMessage());
                    erros++;
                }
            }
            
            // Resumo da operação
            System.out.println("\n📊 Resumo da movimentação:");
            System.out.println("   ✅ Sucessos: " + sucessos);
            System.out.println("   ❌ Erros: " + erros);
            
            // Retorna FINISHED para indicar que a tasklet foi concluída
            return RepeatStatus.FINISHED;
        };
    }
}

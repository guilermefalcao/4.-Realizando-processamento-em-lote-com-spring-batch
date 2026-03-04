package br.com.alura.codetickets;

import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.MultiResourceItemReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.Arrays;

/**
 * Factory para criar ItemReader que processa múltiplos arquivos CSV.
 * 
 * Permite processar TODOS os arquivos .csv da pasta files/
 * ao invés de apenas um arquivo específico.
 */
public class MultiCsvItemReaderFactory {

    /**
     * Cria um MultiResourceItemReader que processa todos os arquivos CSV da pasta files/.
     * 
     * Funcionamento:
     * 1. Lista todos os arquivos .csv da pasta files/
     * 2. Para cada arquivo, cria um FlatFileItemReader
     * 3. Processa todos os arquivos sequencialmente
     * 
     * @return MultiResourceItemReader configurado
     */
    public static MultiResourceItemReader<Importacao> createReader() {
        // Lista todos os arquivos CSV da pasta files/
        File pastaFiles = new File("files");
        File[] arquivosCsv = pastaFiles.listFiles((dir, name) -> name.endsWith(".csv"));
        
        // Converte File[] para Resource[]
        Resource[] resources;
        if (arquivosCsv != null && arquivosCsv.length > 0) {
            resources = Arrays.stream(arquivosCsv)
                    .map(FileSystemResource::new)
                    .toArray(Resource[]::new);
        } else {
            // Se não houver arquivos, cria array vazio
            resources = new Resource[0];
        }
        
        // Cria o MultiResourceItemReader
        MultiResourceItemReader<Importacao> multiReader = new MultiResourceItemReader<>();
        multiReader.setResources(resources);
        multiReader.setDelegate(createDelegate());
        
        return multiReader;
    }
    
    /**
     * Cria o FlatFileItemReader delegate que será usado para cada arquivo.
     * 
     * @return FlatFileItemReader configurado
     */
    private static FlatFileItemReader<Importacao> createDelegate() {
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
            importacao.setNascimento(java.time.LocalDate.parse(campos[2]));
            importacao.setEvento(campos[3]);
            importacao.setData(java.time.LocalDate.parse(campos[4]));
            importacao.setTipoIngresso(campos[5]);
            importacao.setValor(Double.parseDouble(campos[6]));
            importacao.setHoraImportacao(java.time.LocalDateTime.now());
            
            return importacao;
        });
        
        return reader;
    }
}

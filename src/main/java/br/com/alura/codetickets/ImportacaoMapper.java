package br.com.alura.codetickets;

import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Mapper customizado para converter cada linha do CSV em um objeto Importacao.
 * 
 * Implementa FieldSetMapper para ter controle total sobre como os dados
 * são mapeados do arquivo CSV para o objeto Java.
 * 
 * Útil quando:
 * - Precisa fazer conversões customizadas (ex: formatar datas)
 * - Precisa validar dados durante a leitura
 * - O mapeamento automático não atende às necessidades
 */
public class ImportacaoMapper implements FieldSetMapper<Importacao> {

    /**
     * Formatador para datas no formato yyyy-MM-dd (ex: 2024-09-15)
     * Usado para converter strings de data do CSV em LocalDate
     */
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Formatador para data/hora no formato yyyy-MM-dd HH:mm:ss (ex: 2024-09-15 14:30:00)
     * Reservado para uso futuro se necessário
     */
    private DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Mapeia um FieldSet (linha do CSV) para um objeto Importacao.
     * 
     * Este método é chamado pelo Spring Batch para cada linha lida do arquivo CSV.
     * 
     * Processo:
     * 1. Cria um novo objeto Importacao
     * 2. Lê cada campo do FieldSet usando o nome da coluna
     * 3. Converte os tipos quando necessário (String → LocalDate, String → Double)
     * 4. Define a data/hora atual de importação
     * 5. Retorna o objeto preenchido
     * 
     * @param fieldSet - Representa uma linha do CSV com acesso aos campos por nome
     * @return Objeto Importacao preenchido com os dados da linha
     * @throws BindException - Se houver erro ao mapear os campos
     */
    @Override
    public Importacao mapFieldSet(FieldSet fieldSet) throws BindException {
        Importacao importacao = new Importacao();
        
        // Lê campos String diretamente
        importacao.setCpf(fieldSet.readString("cpf"));
        importacao.setCliente(fieldSet.readString("cliente"));
        
        // Converte String → LocalDate usando o formatador
        importacao.setNascimento(LocalDate.parse(fieldSet.readString("nascimento"), dateFormatter));
        
        // Lê campo String
        importacao.setEvento(fieldSet.readString("evento"));
        
        // Converte String → LocalDate usando o formatador
        importacao.setData(LocalDate.parse(fieldSet.readString("data"), dateFormatter));
        
        // Lê campo String
        importacao.setTipoIngresso(fieldSet.readString("tipoIngresso"));
        
        // Lê campo numérico diretamente como Double
        importacao.setValor(fieldSet.readDouble("valor"));
        
        // Define a data/hora atual da importação (não vem do CSV)
        importacao.setHoraImportacao(LocalDateTime.now());
        
        return importacao;
    }
}

package br.com.alura.codetickets;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Classe de configuração da fonte de dados (DataSource).
 * 
 * Responsável por criar e configurar a conexão com o banco de dados MySQL.
 * O DataSource é usado por:
 * - Spring Batch (para armazenar metadados nas tabelas batch_*)
 * - JPA/Hibernate (para persistir a entidade Importacao)
 * - ItemWriter (para inserir os dados processados)
 */
@Configuration
public class DataSourceConfig {

    /**
     * Configura o DataSource principal da aplicação.
     * 
     * @Primary - Indica que este é o DataSource padrão quando houver múltiplas fontes de dados.
     * 
     * @ConfigurationProperties("spring.datasource") - Lê as configurações do application.properties:
     *   - spring.datasource.url=jdbc:mysql://localhost:3306/codetickets_db
     *   - spring.datasource.username=root
     *   - spring.datasource.password=123456
     *   - spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
     * 
     * O DataSourceBuilder cria automaticamente um pool de conexões (HikariCP por padrão)
     * para gerenciar as conexões com o banco de forma eficiente.
     * 
     * @return DataSource configurado com as propriedades do application.properties
     */
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * Configura o gerenciador de transações da aplicação.
     * 
     * O PlatformTransactionManager é responsável por:
     * - Iniciar transações (BEGIN)
     * - Confirmar transações (COMMIT)
     * - Reverter transações em caso de erro (ROLLBACK)
     * 
     * No Spring Batch, ele controla as transações de cada chunk:
     * - Lê 200 registros
     * - Processa 200 registros
     * - Escreve 200 registros
     * - Faz COMMIT (se tudo OK) ou ROLLBACK (se houver erro)
     * 
     * @Qualifier("dataSource") - Especifica qual bean DataSource deve ser injetado.
     *                            Necessário quando há múltiplos beans do mesmo tipo.
     * 
     * @param dataSource - Fonte de dados configurada no método dataSource()
     * @return PlatformTransactionManager configurado para gerenciar transações
     */
    @Bean
    public PlatformTransactionManager transactionManager(@Qualifier("dataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }



}

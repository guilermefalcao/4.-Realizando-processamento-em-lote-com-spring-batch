package br.com.alura.codetickets;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository para acessar dados da tabela importacao.
 * 
 * Spring Data JPA cria automaticamente os métodos de consulta.
 */
@Repository
public interface ImportacaoRepository extends JpaRepository<Importacao, Long> {
    // Métodos herdados automaticamente:
    // - findAll() - Busca todos os registros
    // - findById() - Busca por ID
    // - save() - Salva registro
    // - delete() - Deleta registro
}

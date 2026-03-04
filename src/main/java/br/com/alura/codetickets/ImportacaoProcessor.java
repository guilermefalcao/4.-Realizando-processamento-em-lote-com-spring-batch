package br.com.alura.codetickets;

import org.springframework.batch.item.ItemProcessor;

/**
 * Processor customizado para processar cada registro de importação.
 * 
 * Responsabilidades:
 * - Calcular e definir a taxa administrativa baseada no tipo de ingresso
 * - Aplicar regras de negócio durante o processamento
 * 
 * Regras de Taxa Administrativa:
 * - VIP: R$ 130,00
 * - Camarote: R$ 80,00
 * - Outros (Pista, etc): R$ 50,00
 */
public class ImportacaoProcessor implements ItemProcessor<Importacao, Importacao> {

    /**
     * Processa cada item lido do CSV antes de ser escrito no banco.
     * 
     * Este método é chamado para cada registro individualmente, permitindo:
     * - Transformar dados
     * - Aplicar validações
     * - Enriquecer informações
     * - Filtrar registros (retornando null)
     * 
     * @param item - Objeto Importacao lido do CSV
     * @return Objeto Importacao processado (ou null para ignorar o registro)
     * @throws Exception - Qualquer exceção durante o processamento
     */
    @Override
    public Importacao process(Importacao item) throws Exception {
        // Obtém o tipo de ingresso e verifica qual taxa administrativa aplicar
        String tipoIngresso = item.getTipoIngresso();
        
        // Verifica se é ingresso VIP (ignora maiúsculas/minúsculas)
        if (tipoIngresso.equalsIgnoreCase("vip")) {
            item.setTaxaAdm(130.0);  // Taxa VIP: R$ 130,00
        } 
        // Verifica se é ingresso Camarote
        else if (tipoIngresso.equalsIgnoreCase("camarote")) {
            item.setTaxaAdm(80.0);   // Taxa Camarote: R$ 80,00
        } 
        // Qualquer outro tipo (Pista, etc)
        else {
            item.setTaxaAdm(50.0);   // Taxa padrão: R$ 50,00
        }
        
        // Retorna o item processado com a taxa administrativa definida
        return item;
    }
}

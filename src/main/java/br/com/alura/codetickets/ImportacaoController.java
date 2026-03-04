package br.com.alura.codetickets;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Controller REST para gerenciar importação de arquivos CSV.
 * 
 * Endpoints:
 * - GET /importar - Dispara a importação do job manualmente
 * - GET / - Página inicial com interface web
 * - POST /executar-importacao - Executa importação via botão
 */
@Controller
public class ImportacaoController {

    /**
     * JobLauncher é responsável por disparar a execução de Jobs.
     * Permite executar jobs manualmente ao invés de automaticamente na inicialização.
     */
    @Autowired
    private JobLauncher jobLauncher;

    /**
     * Referência ao Job configurado (geracao-tickets).
     * Será executado quando o endpoint for chamado.
     */
    @Autowired
    private Job job;

    /**
     * Repository para consultar dados da tabela importacao.
     */
    @Autowired
    private ImportacaoRepository importacaoRepository;

    /**
     * Endpoint para disparar a importação via navegador ou API.
     * 
     * Acesso: http://localhost:8080/importar
     * 
     * JobParameters com timestamp garante que cada execução seja única,
     * permitindo múltiplas execuções do mesmo job.
     * 
     * @return Mensagem de sucesso ou erro
     * @throws Exception - Exceções durante a execução do job
     */
    @GetMapping("/importar")
    @ResponseBody
    public String importarArquivo() throws Exception {
        try {
            // Cria parâmetros únicos para cada execução usando timestamp
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())  // Garante unicidade
                    .toJobParameters();
            
            // Dispara a execução do job
            jobLauncher.run(job, jobParameters);
            
            return "✅ Importação executada com sucesso! Verifique os logs no console.";
            
        } catch (Exception e) {
            return "❌ Erro ao executar importação: " + e.getMessage();
        }
    }

    /**
     * Página inicial com interface web para gerenciar importações.
     * 
     * Acesso: http://localhost:8080/
     * 
     * Exibe:
     * - Lista de arquivos pendentes (pasta files/)
     * - Lista de arquivos importados (pasta imported-files/)
     * - Botão para executar importação
     * 
     * @param model - Model do Spring MVC para passar dados para a view
     * @return Nome da view HTML
     */
    @GetMapping("/")
    public String index(Model model) {
        // Lista arquivos pendentes na pasta files/
        File pastaFiles = new File("files");
        List<String> arquivosPendentes = new ArrayList<>();
        if (pastaFiles.exists() && pastaFiles.isDirectory()) {
            File[] arquivos = pastaFiles.listFiles((dir, name) -> name.endsWith(".csv"));
            if (arquivos != null) {
                Arrays.stream(arquivos)
                      .forEach(f -> arquivosPendentes.add(f.getName()));
            }
        }
        
        // Lista arquivos importados na pasta imported-files/
        File pastaImportados = new File("imported-files");
        List<String> arquivosImportados = new ArrayList<>();
        if (pastaImportados.exists() && pastaImportados.isDirectory()) {
            File[] arquivos = pastaImportados.listFiles((dir, name) -> name.endsWith(".csv"));
            if (arquivos != null) {
                Arrays.stream(arquivos)
                      .sorted((f1, f2) -> Long.compare(f2.lastModified(), f1.lastModified()))  // Mais recentes primeiro
                      .forEach(f -> {
                          String dataModificacao = LocalDateTime.ofInstant(
                              java.time.Instant.ofEpochMilli(f.lastModified()),
                              java.time.ZoneId.systemDefault()
                          ).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
                          arquivosImportados.add(f.getName() + " - " + dataModificacao);
                      });
            }
        }
        
        // Passa dados para a view
        model.addAttribute("arquivosPendentes", arquivosPendentes);
        model.addAttribute("arquivosImportados", arquivosImportados);
        
        return "index";  // Retorna a view index.html
    }

    /**
     * Endpoint para executar importação via botão na interface web.
     * 
     * Acesso: POST http://localhost:8080/executar-importacao
     * 
     * @return Redireciona para a página inicial após execução
     * @throws Exception - Exceções durante a execução do job
     */
    @PostMapping("/executar-importacao")
    public String executarImportacao() throws Exception {
        // Cria parâmetros únicos para cada execução
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();
        
        // Dispara a execução do job
        jobLauncher.run(job, jobParameters);
        
        // Redireciona para a página inicial
        return "redirect:/";
    }

    /**
     * Página de consulta de ingressos importados.
     * 
     * Acesso: http://localhost:8080/consultar-ingressos
     * 
     * Exibe todos os registros da tabela importacao.
     * 
     * @param model - Model do Spring MVC para passar dados para a view
     * @return Nome da view HTML
     */
    @GetMapping("/consultar-ingressos")
    public String consultarIngressos(Model model) {
        // Busca todos os registros da tabela importacao
        List<Importacao> ingressos = importacaoRepository.findAll();
        
        // Passa dados para a view
        model.addAttribute("ingressos", ingressos);
        model.addAttribute("total", ingressos.size());
        
        return "consultar-ingressos";  // Retorna a view consultar-ingressos.html
    }
}

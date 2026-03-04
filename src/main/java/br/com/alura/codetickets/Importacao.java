package br.com.alura.codetickets;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade que representa a tabela de importação de compras de ingressos.
 * Cada registro corresponde a uma linha do arquivo CSV processado.
 */
@Entity
@Table(name = "importacao",
       uniqueConstraints = @UniqueConstraint(columnNames = {"cpf", "evento", "data", "tipo_ingresso"}))
public class Importacao {

    // ID gerado automaticamente pelo banco de dados
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CPF do cliente que comprou o ingresso
    private String cpf;

    // Nome do cliente
    private String cliente;

    // Data de nascimento do cliente
    private LocalDate nascimento;

    // Nome do evento/show
    private String evento;

    // Data do evento/show
    private LocalDate data;

    // Tipo do ingresso (Pista, Camarote, VIP, etc)
    private String tipoIngresso;

    // Valor pago pelo ingresso
    private Double valor;

    // Data e hora em que o registro foi importado
    private LocalDateTime horaImportacao;

    // Taxa administrativa cobrada de acordo com o tipo de ingresso
    private Double taxaAdm;

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public LocalDate getNascimento() {
        return nascimento;
    }

    public void setNascimento(LocalDate nascimento) {
        this.nascimento = nascimento;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getTipoIngresso() {
        return tipoIngresso;
    }

    public void setTipoIngresso(String tipoIngresso) {
        this.tipoIngresso = tipoIngresso;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public LocalDateTime getHoraImportacao() {
        return horaImportacao;
    }

    public void setHoraImportacao(LocalDateTime horaImportacao) {
        this.horaImportacao = horaImportacao;
    }

    public Double getTaxaAdm() {
        return taxaAdm;
    }

    public void setTaxaAdm(Double taxaAdm) {
        this.taxaAdm = taxaAdm;
    }
}

package model;

import exception.SaldoInsuficienteException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Conta {

    private static int sequencia = 1000;

    private final String numero;
    private final String titular;
    private final String cpf;
    private final TipoConta tipo;
    private BigDecimal saldo;
    private String chavePix;

    private final List<Transacao> historico;
    private final List<Investimento> investimentos;

    public Conta(String titular, String cpf, TipoConta tipo, BigDecimal depositoInicial, String chavePix) {
        this.numero = gerarNumero();
        this.titular = titular;
        this.cpf = cpf;
        this.tipo = tipo;
        this.saldo = BigDecimal.ZERO;
        this.chavePix = chavePix;
        this.historico = new ArrayList<>();
        this.investimentos = new ArrayList<>();

        if (depositoInicial != null && depositoInicial.compareTo(BigDecimal.ZERO) > 0) {
            this.depositar(depositoInicial, "Depósito inicial");
        }
    }

    private static String gerarNumero() {
        int num = ++sequencia;
        int digito = num % 9 + 1;
        return num + "-" + digito;
    }

    // Operações -------------------------------------------------------------------------------------------------------

    public void depositar(BigDecimal valor, String descricao) {
        validarValorPositivo(valor);
        saldo = saldo.add(valor);
        historico.add(new Transacao(TipoTransacao.DEPOSITO, valor, descricao));
    }

    public void sacar(BigDecimal valor, String descricao) {
        validarValorPositivo(valor);
        if (valor.compareTo(saldo) > 0) {
            throw new SaldoInsuficienteException(
                    String.format("Saldo insuficiente. Disponível: R$ %.2f | Solicitado: R$ %.2f",
                            saldo, valor));
        }
        saldo = saldo.subtract(valor);
        historico.add(new Transacao(TipoTransacao.SAQUE, valor, descricao));
    }

    public void registrarPixEnviado(BigDecimal valor, String destinatario, String descricao) {
        historico.add(new Transacao(TipoTransacao.PIX_ENVIADO, valor,
                descricao + " -> " + destinatario));
    }

    public void registrarPixRecebido(BigDecimal valor, String remetente, String descricao) {
        saldo = saldo.add(valor);
        historico.add(new Transacao(TipoTransacao.PIX_RECEBIDO, valor,
                descricao + " <- " + remetente));
    }

    public void aplicarInvestimento(Investimento inv) {
        sacar(inv.getPrincipal(), "Aplicação em " + inv.getTipo()
            + " (" + inv.getTaxaAnual() + "% a.a., " + inv.getPrazoMeses() + " meses)");
        historico.add(new Transacao(TipoTransacao.INVESTIMENTO, inv.getPrincipal(),
                "ID #" + inv.getId() + " - " + inv.getTipo()));
        investimentos.add(inv);
    }

    // Getters ---------------------------------------------------------------------------------------------------------

    public String getNumero() { return numero; }
    public String getTitular() { return titular; }
    public String getCpf() { return cpf; }
    public TipoConta getTipo() { return tipo; }
    public BigDecimal getSaldo() { return saldo; }
    public String getChavePix() { return chavePix; }

    public List<Transacao> getHistorico() { return Collections.unmodifiableList(historico); }
    public List<Investimento> getInvestimentos() { return Collections.unmodifiableList(investimentos); }

    public void setChavePix(String chavePix) { this.chavePix = chavePix; }

    // Utilitários -----------------------------------------------------------------------------------------------------

    private void validarValorPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo.");
        }
    }

    public void imprimirExtrato() {
        String linha = "--".repeat(95);
        System.out.println("\n" + linha);
        System.out.printf("EXTRATO | Ag. 0001 | CC %s | %s | %s%n",
                numero, titular, tipo.getDescricao());
        System.out.printf("CPF: %s%s%n", cpf, chavePix != null && !chavePix.isEmpty() ? "   | Chave PIX: " + chavePix : "");
        System.out.println(linha);
        if (historico.isEmpty()) {
            System.out.println("Nenhuma transação registrada.");
        } else {
            historico.forEach(t -> System.out.println(" " + t));
        }
        System.out.println(linha);
        System.out.printf("SALDO ATUAL: R$ %.2f%n\n", saldo);
        System.out.println(linha);
    }

    @Override
    public String toString() {
        return String.format("  %-20s | N° %-8s | %-18s | Saldo: R$ %10.2f%s",
                titular, numero, tipo.getDescricao(), saldo,
                chavePix != null && !chavePix.isEmpty() ? " | PIX: " + chavePix : "");
    }
}

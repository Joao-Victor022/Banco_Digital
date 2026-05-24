package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Investimento {

    private static int contador = 1;

    private final int id;
    private final String tipo;
    private final BigDecimal principal;
    private final double taxaAnual;
    private final int prazoMeses;
    private final LocalDate dataInicio;
    private final BigDecimal rendimentoProjetado;

    public Investimento(String tipo, BigDecimal principal, double taxaAnual, int prazoMeses) {
        this.id = contador++;
        this.tipo = tipo;
        this.principal = principal;
        this.taxaAnual = taxaAnual;
        this.prazoMeses = prazoMeses;
        this.dataInicio = LocalDate.now();
        this.rendimentoProjetado = calcularRendimento(principal, taxaAnual, prazoMeses);
    }

    private static BigDecimal calcularRendimento(BigDecimal principal, double taxaAnual, int meses) {
        double taxaMensal = taxaAnual / 100.0 / 12.0;
        double montante = principal.doubleValue() * Math.pow(1 + taxaMensal, meses);
        BigDecimal montamteBD = BigDecimal.valueOf(montante).setScale(2, RoundingMode.HALF_UP);
        return montamteBD.subtract(principal);
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public BigDecimal getPrincipal() { return  principal; }
    public double getTaxaAnual() { return taxaAnual; }
    public int getPrazoMeses() { return prazoMeses; }
    public LocalDate getDataInicio() { return dataInicio; }
    public BigDecimal getRendimentoProjetado() { return rendimentoProjetado; }
    public BigDecimal getMontanteFinal() { return principal.add(rendimentoProjetado); }

    @Override
    public String toString() {
        return String.format(
                "ID %-3d | %-16s | Principal: R$ %10.2f | Taxa: %5.1f%% a.a." +
                 "| Prazo: %2d meses | REnd. Proj.: R$ %10.2f | Total: R$ %10.2f",
                id, tipo, principal, taxaAnual, prazoMeses, rendimentoProjetado, getMontanteFinal());
    }
}

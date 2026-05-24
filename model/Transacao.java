package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transacao {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final TipoTransacao tipo;
    private final BigDecimal valor;
    private final String descricao;
    private final LocalDateTime dataHora;

    public Transacao(TipoTransacao tipo, BigDecimal valor, String descricao) {
        this.tipo = tipo;
        this.valor = valor;
        this.descricao = descricao;
        this.dataHora = LocalDateTime.now();
    }

    public TipoTransacao getTipo() { return tipo; }
    public BigDecimal getValor() { return valor; }
    public String getDescricao() { return descricao; }
    public LocalDateTime getDataHora() { return dataHora; }

    @Override
    public String toString() {
        String sinal = (tipo == TipoTransacao.DEPOSITO
                        || tipo == TipoTransacao.PIX_RECEBIDO
                        || tipo == TipoTransacao.RENDIMENTO) ? "+" : "-";
        return String.format("[%s] %-15s %sR$ %10.2f | %s",
                dataHora.format(FORMATTER),
                tipo.getDescricao(),
                sinal,
                valor,
                descricao);
    }
}

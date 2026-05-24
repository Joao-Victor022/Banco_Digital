package model;

public enum TipoTransacao {
    DEPOSITO("Depósito"),
    SAQUE("Saque"),
    PIX_ENVIADO("PIX Enviado"),
    PIX_RECEBIDO("PIX Recebido"),
    INVESTIMENTO("Investimento"),
    RENDIMENTO("Rendimento");

    private final String descricao;

    TipoTransacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

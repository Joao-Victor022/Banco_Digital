package model;

public enum TipoConta {
    CORRENTE("Conta corrente"),
    POUPANCA("Conta Poupança"),
    UNIVERSITARIA("Conta Universitária");

    private final String descricao;

    TipoConta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

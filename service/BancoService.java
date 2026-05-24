package service;

import exception.ContaNaoEncontradaException;
import exception.PixException;
import model.*;

import java.awt.image.PixelGrabber;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class BancoService {

    private final Map<String, Conta>  contasPorNumero = new LinkedHashMap<>();
    private final Map<String, Conta> contasPorPix = new HashMap<>();

    // Contas ----------------------------------------------------------------------------------------------------------

    public Conta criarConta(String titular, String cpf, TipoConta tipo, BigDecimal depositoInicial, String chavePix) {
        if (titular == null || titular.isBlank())
            throw new IllegalArgumentException("Nome do titular é obrigatório.");
        if (cpf == null || cpf.isBlank())
            throw new IllegalArgumentException("CPF é obrigatório.");
        if (chavePix != null && !chavePix.isBlank() && contasPorPix.containsKey(chavePix))
            throw new PixException("Chave PIX '" + chavePix + "' já está cadastrada.");

        Conta conta = new Conta(titular, cpf, tipo, depositoInicial, chavePix);
        contasPorNumero.put(conta.getNumero(), conta);

        if (chavePix != null && !chavePix.isBlank())
            contasPorPix.put(chavePix, conta);

        return conta;
    }

    public Conta buscarPorNumero(String numero) {
        Conta c = contasPorNumero.get(numero);
        if (c == null)
            throw new ContaNaoEncontradaException("Conta n° " + numero + " não encontrada.");
        return c;
    }

    public Optional<Conta> buscarPorPix(String chave) {
        return Optional.ofNullable(contasPorPix.get(chave));
    }

    public List<Conta> listarContas() {
        return new ArrayList<>(contasPorNumero.values());
    }

    public void cadastrarChavePix(String numeroConta, String chave) {
        if (chave == null || chave.isBlank())
            throw new PixException("Chave PIX inválida.");
        if (contasPorPix.containsKey(chave))
            throw new PixException("Chave PIX '" + chave + "' já está em uso.");
        Conta conta = buscarPorNumero(numeroConta);
        conta.setChavePix(chave);
        contasPorPix.put(chave, conta);
    }

    // Operações básicas -----------------------------------------------------------------------------------------------

    public void depositar(String numeroConta, BigDecimal valor, String descricao) {
        buscarPorNumero(numeroConta).depositar(valor, descricao != null && !descricao.isBlank() ? descricao : "Depósito");
    }

    public void sacar(String numeroConta, BigDecimal valor, String descricao) {
        buscarPorNumero(numeroConta).sacar(valor, descricao != null && !descricao.isBlank() ? descricao : "Saque");
    }

    // PIX -------------------------------------------------------------------------------------------------------------

    public void enviarPix(String numeroOrigem, String chavePix, BigDecimal valor, String descricao) {
        Conta origem = buscarPorNumero(numeroOrigem);
        Conta destino = buscarPorPix(chavePix)
                .orElseThrow(() -> new PixException("Chave PIX '" + chavePix + "' não encontrada."));

        if (origem.getNumero().equals(destino.getNumero()))
            throw new PixException("Não é permitido fazer PIX para a própria conta.");

        String desc = descricao != null && !descricao.isBlank() ? descricao : "Transferência PIX";

        origem.sacar(valor, "PIX enviado para " + destino.getTitular());
        origem.registrarPixEnviado(valor, destino.getTitular(), desc);

        destino.registrarPixRecebido(valor, origem.getTitular(), desc);
    }

    // Transferência ---------------------------------------------------------------------------------------------------

    public Investimento criarInvestimento(String numeroConta, String tipo, BigDecimal valor, double taxaAnual, int prazoMeses) {
        if (tipo == null || tipo.isBlank())
            throw new IllegalArgumentException("Tipo de investimento é obrigatório.");
        if (taxaAnual <= 0)
            throw new IllegalArgumentException("Taxa anual deve ser positiva.");
        if (prazoMeses <= 0)
            throw new IllegalArgumentException("Prazo deve ser positivo.");

        Conta conta = buscarPorNumero(numeroConta);
        Investimento inv = new Investimento(tipo, valor, taxaAnual, prazoMeses);
        conta.aplicarInvestimento(inv);
        return inv;
    }

    // Relatórios ------------------------------------------------------------------------------------------------------

    public void imprimirExtrato(String numeroConta) {
        buscarPorNumero(numeroConta).imprimirExtrato();
    }

    public void imprimirHistoricoGeral(TipoTransacao filtro) {
        String linha = "--".repeat(95);
        String titulo = filtro == null ? "HISTÓRICO GERAL" : "HISTÓRICO - " + filtro.getDescricao().toUpperCase();
        System.out.println("\n" + linha);
        System.out.println(" " + titulo);
        System.out.println(linha);

        boolean alguma = false;
        for (Conta conta : contasPorNumero.values()) {
            List<Transacao> txs = conta.getHistorico().stream()
                    .filter(t -> filtro == null || t.getTipo() == filtro)
                    .collect(Collectors.toList());
            if (!txs.isEmpty()) {
                System.out.println(" >> " + conta.getTitular() + " (N° " + conta.getNumero() + ")");
                txs.forEach(t -> System.out.println("   " + t));
                alguma = true;
            }
        }
        if (!alguma) System.out.println("Nenhuma transação encontrada.");
        System.out.println(linha);
    }

    public void imprimirResumo() {
        String linha = "=".repeat(95);
        BigDecimal totalSaldo = contasPorNumero.values().stream()
                .map(Conta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInvestido = contasPorNumero.values().stream()
                .flatMap(c -> c.getInvestimentos().stream())
                .map(Investimento::getPrincipal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRendimento = contasPorNumero.values().stream()
                .flatMap(c -> c.getInvestimentos().stream())
                .map(Investimento::getRendimentoProjetado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalTransacoes = contasPorNumero.values().stream()
                .mapToLong(c -> c.getHistorico().size())
                .sum();

        System.out.println("\n" + linha);
        System.out.println("    BANCODIGITAL - RESUMO GERAL");
        System.out.println(linha);
        System.out.printf("    %-30s %d%n",    "Total de contas:", contasPorNumero.size());
        System.out.printf("    %-30s R$ %.2f%n", "Salvo total em contas:", totalSaldo);
        System.out.printf("    %-30s R$ %.2f%n", "Total investido:", totalInvestido);
        System.out.printf("    %-30s R$ %.2f%n", "Rendimento projetado:", totalRendimento);
        System.out.printf("    %-30s R$ %.2f%n", "Patrimônio total:", totalSaldo.add(totalInvestido));
        System.out.printf("    %-30s %d%n",     "Total de transações:", totalTransacoes);
        System.out.println(linha);
        System.out.println("CONTAS");
        System.out.println("--".repeat(95));
        if (contasPorNumero.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
        } else {
            contasPorNumero.values().forEach(c -> System.out.println(c));
        }
        System.out.println(linha);
    }

    public void imprimirCarteira(String numeroConta) {
        Conta conta = buscarPorNumero(numeroConta);
        String linha = "--".repeat(95);
        System.out.println("\n" + linha);
        System.out.println("CARTEIRA DE INVESTIMENTOS - " + conta.getTitular());
        System.out.println(linha);
        if (conta.getInvestimentos().isEmpty()) {
            System.out.println("Nenhum investimento cadastrado.");
        } else {
            conta.getInvestimentos().forEach(i -> System.out.println(i));
            BigDecimal totalPrincipal = conta.getInvestimentos().stream()
                    .map(Investimento::getPrincipal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalRend = conta.getInvestimentos().stream()
                    .map(Investimento::getRendimentoProjetado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println(linha);
            System.out.printf("Total investido:     R$ %.2f%n", totalPrincipal);
            System.out.printf("Total rendimento projetado:     R$ %.2f%n", totalRend);
            System.out.printf("Montante final projetado:    R$ %.2f%n", totalPrincipal.add(totalRend));
        }
        System.out.println(linha);
    }

    public Map<String, Conta> getContasPorPix() {
        return Collections.unmodifiableMap(contasPorPix);
    }

}

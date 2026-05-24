package util;

import exception.ContaNaoEncontradaException;
import exception.SaldoInsuficienteException;
import model.Conta;
import model.Investimento;
import model.TipoConta;
import model.TipoTransacao;
import service.BancoService;

import java.math.BigDecimal;
import java.sql.SQLOutput;
import java.util.List;
import java.util.Scanner;

public class Menu {

    private final BancoService banco;
    private final Scanner sc;

    public Menu(BancoService banco) {
        this.banco = banco;
        this.sc = new Scanner(System.in);
    }

    public void iniciar() {
        cabecalho();
        int opcao;
        do {
            menuPrincipal();
            opcao = lerInt("Opção");
            System.out.println();
            switch (opcao) {
                case 1 -> criarConta();
                case 2 -> listarContas();
                case 3 -> depositar();
                case 4 -> sacar();
                case 5 -> menuPix();
                case 6 -> criarInvestimento();
                case 7 -> verExtrato();
                case 8 -> verCarteira();
                case 9 -> verHistoricoGeral();
                case 10 -> banco.imprimirResumo();
                case 0 -> System.out.println("Obrigado por usar o BancoDigital. Até logo!");
                default -> System.out.println("[!] Opção inválida.");
            }
        } while (opcao != 0);
    }

    // Menus -----------------------------------------------------------------------------------------------------------

    private void cabecalho() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("|           B A N C O D I G I T A L        |");
        System.out.println("|           Sistema Bancário Digital       |");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private void menuPrincipal() {
        System.out.println("===========================================");
        System.out.println("|                                         |");
        System.out.println("|-----------------------------------------|");
        System.out.println("|   1. Criar conta                        |");
        System.out.println("|   2. Listar contas                      |");
        System.out.println("|   3. Depositar                          |");
        System.out.println("|   4. Sacar                              |");
        System.out.println("|   5. PIX                                |");
        System.out.println("|   6. Criar investimento                 |");
        System.out.println("|   7. Ver extrato                        |");
        System.out.println("|   8. Ver carteira de investimentos      |");
        System.out.println("|   9. Histórico geral de investimentos   |");
        System.out.println("|   10. Resumo do banco                   |");
        System.out.println("|   0. Sair                               |");
        System.out.println("|-----------------------------------------|");
    }

    private void menuPix() {
        System.out.println("-- PIX ------------------------------------");
        System.out.println("    1. Enviar PIX");
        System.out.println("    2. Cadastrar chave PIX");
        System.out.println("    3. Listar chaves PIX cadastradas");
        System.out.println("    0. Sair");
        int op = lerInt("opção");
        switch (op) {
            case 1 -> enviarPix();
            case 2 -> cadastrarChavePix();
            case 3 -> listarChavePix();
        }
    }

    // Operações -------------------------------------------------------------------------------------------------------

    private void criarConta() {
        System.out.println("-- CRIAR CONTA -----------------------------");
        String titular = lerString("Nome do título");
        String cpf = lerString("CPF");
        System.out.println("Tipo: 1=Corrente    2=Poupança    3=Universitária");
        int tipoOp = lerInt("Tipo");
        TipoConta tipo = switch (tipoOp) {
            case 2 -> TipoConta.POUPANCA;
            case 3 -> TipoConta.UNIVERSITARIA;
            default -> TipoConta.CORRENTE;
        };
        BigDecimal deposito = lerDecimal("Depósito inicial (0 para nenhum)");
        String chavePix = lerStringOpcional("Chave PIX (Enter para pular)");
        try {
            Conta c = banco.criarConta(titular, cpf, tipo,
                    deposito.compareTo(BigDecimal.ZERO) > 0 ? deposito : null, chavePix);
            System.out.printf("[✓] Conta criada com sucesso! N° %s%n", c.getNumero());
        } catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void listarContas() {
        List<Conta> contas = banco.listarContas();
        System.out.println("-- CONTAS CADASTRADAS ------------------------");
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada."); return; }
        contas.forEach(c -> System.out.println(c));
    }

    public void depositar() {
        System.out.println("-- DEPÓSITO ------------------------------------");
        String numero = lerString("Número da conta");
        BigDecimal valor = lerDecimal("Valor (R$)");
        String desc = lerStringOpcional("Descrição (Enter para padrão)");
        try {
            banco.depositar(numero, valor, desc.isBlank() ? "Depósito" : desc);
            BigDecimal novo = banco.buscarPorNumero(numero).getSaldo();
            System.out.printf("[✓] Depósito de R$ %.2f realizado. Novo saldo: R$ %.2f%n", valor, novo);
        } catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void sacar() {
        System.out.println("-- SAQUE ----------------------------------------");
        String numero = lerString("Número da conta");
        BigDecimal valor = lerDecimal("Valor (R$)");
        String desc = lerStringOpcional("Descrição (Enter para padrão)");
        try {
            banco.sacar(numero, valor, desc.isBlank() ? "Saque" : desc);
            BigDecimal novo = banco.buscarPorNumero(numero).getSaldo();
            System.out.printf("[✓] Saque de R$ %.2f realizado. Novo saldo: R$ %.2f%n", valor, novo);
        } catch (SaldoInsuficienteException | ContaNaoEncontradaException e) {
            erro(e.getMessage());
        }
    }

    private void enviarPix() {
        System.out.println("-- ENVIAR PIX -----------------------------------");
        String numero = lerString("Número da conta origem");
        String chavePix = lerString("Chave PIX do destinatário");
        BigDecimal val = lerDecimal("Valor (R$)");
        String desc = lerStringOpcional("Descrição (Enter para padrão)");
        try {
            banco.enviarPix(numero, chavePix, val, desc.isBlank() ? "Transferência PIX" : desc);
            BigDecimal novo = banco.buscarPorNumero(numero).getSaldo();
            System.out.printf("[✓] PIX de R$ %.2f enviado. Saldo restante: R$ %.2f%n", val, novo);
        } catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void cadastrarChavePix() {
        System.out.println("-- CADASTRAR CHAVE PIX ---------------------------");
        String numero = lerString("Número daz conta");
        String chave = lerString("Nova chave PIX (CPF, e-mail ou telefone)");
        try {
            banco.cadastrarChavePix(numero, chave);
            System.out.println("[✓] Chave PIX cadastrada com sucesso.");
        } catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void listarChavePix() {
        System.out.println("-- CHAVES PIX CADASTRADAS --------------------------");
        var mapa = banco.getContasPorPix();
        if (mapa.isEmpty()) {
            System.out.println("Nenhuma chave PIX cadastrada."); return; }
        mapa.forEach((chave, conta) -> System.out.printf("%-30s -> %s (N° %s)%n", chave, conta.getTitular(), conta.getNumero()));
    }

    private void criarInvestimento() {
        System.out.println("-- CRIAR INVESTIMENTO -------------------------------");
        System.out.println("Tipos disponíveis: CDB | LCI | LCA | Tesouro Direto | Ações | FII");
        String numero = lerString("Número da conta");
        String tipo = lerString("Tipo de investimento");
        BigDecimal val = lerDecimal("Valor a investir (R$)");
        double taxa = lerDouble("Taxa anual (%)");
        int prazo = lerInt("Prazo (meses)");
        try {
            Investimento inv = banco.criarInvestimento(numero, tipo, val, taxa, prazo);
            System.out.printf("[✓] Investimento criado! Rendimento projetado: R$ %.2f | Total:. R$ %.2f",
            inv.getRendimentoProjetado(), inv.getMontanteFinal());
        } catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void verExtrato() {
        System.out.println("-- EXTRATO ------------------------------------------");
        String numero = lerString("Número da conta");
        try {
            banco.imprimirExtrato(numero);
        } catch (ContaNaoEncontradaException e) {
            erro(e.getMessage());
        }
    }

    private void verCarteira() {
        System.out.println("-- CARTEIRA ------------------------------------------");
        String numero = lerString("Número da conta");
        try {
            banco.imprimirExtrato(numero);
        } catch (ContaNaoEncontradaException e) {
            erro(e.getMessage());
        }
    }

    private void verHistoricoGeral() {
        System.out.println("-- HISTÓRICO GERAL -------------------------------------");
        System.out.println("Filtrar por tipo? 0=Todos | 1=Depósito | 2=Saque | 3=PIX Enviado");
        System.out.println("                   4=PIX Recebido | 5=Investimento | 6=Rendimento");
        int op = lerInt("Opção");
        TipoTransacao filtro = switch (op) {
            case 1 -> TipoTransacao.DEPOSITO;
            case 2 -> TipoTransacao.SAQUE;
            case 3 -> TipoTransacao.PIX_ENVIADO;
            case 4 -> TipoTransacao.PIX_RECEBIDO;
            case 5 -> TipoTransacao.INVESTIMENTO;
            case 6 -> TipoTransacao.RENDIMENTO;
            default -> null;
        };
        banco.imprimirHistoricoGeral(filtro);
    }

    // Leitura ---------------------------------------------------------------------------------------------------------

    private String lerString(String prompt) {
        System.out.print(" " + prompt + ": ");
        return sc.nextLine().trim();
    }

    private String lerStringOpcional(String prompt) {
        System.out.print(" " + prompt + ": ");
        return sc.nextLine().trim();
    }

    private int lerInt(String prompt) {
        while (true) {
            System.out.print(" " + prompt + ": ");
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("[!] Digite um número inteiro."); }
        }
    }

    private double lerDouble(String prompt) {
        while (true) {
            System.out.print(" " + prompt + ": ");
            try { return Double.parseDouble(sc.nextLine().trim().replace(",",".")); }
            catch (NumberFormatException e) { System.out.println("[!] Digite um número válido."); }
        }
    }

    private BigDecimal lerDecimal(String prompt) {
        while (true) {
            System.out.print(" " + prompt + ": ");
            try {
                String raw = sc.nextLine().trim().replace(",",".");
                BigDecimal v = new BigDecimal(raw);
                if (v.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
                return v;
            } catch (NumberFormatException e) {
                System.out.println("[!] Digite um valor númerico positivo.");
            }
        }
    }

    private void erro(String msg) {
        System.out.println("[X] ERRO: " + msg);
    }
}

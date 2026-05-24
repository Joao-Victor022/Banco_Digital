import model.TipoConta;
import service.BancoService;
import util.Menu;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        BancoService banco = new BancoService();

        System.out.println("\n======================================================");
        System.out.println("                   BANCO DIGITAL                      ");
        System.out.println("======================================================");

        // 1. Criar contas
        System.out.println("\n[1] Criando contas...");
        var maria = banco.criarConta("Maria Oliveira", "111.222.333-44", TipoConta.CORRENTE, new BigDecimal("5000.00"), "maria@email.com");
        var carlos = banco.criarConta("Carlos Souza", "555.666.777-88", TipoConta.POUPANCA, new BigDecimal("8000.00"), "11987654321");
        var ana = banco.criarConta("Ana Lima", "999.000.111-22", TipoConta.UNIVERSITARIA, new BigDecimal("1500.00"), "999.000.111-22");

        System.out.printf("✓ %s - N° %s%n", maria.getTitular(), maria.getNumero());
        System.out.printf("✓ %s - N° %s%n", carlos.getTitular(), carlos.getNumero());
        System.out.printf("✓ %s - N° %s%n", ana.getTitular(), ana.getNumero());

        // 2. Depósito e Saque
        System.out.println("\n[2] Depósito e Saque...");
        banco.depositar(maria.getNumero(), new BigDecimal("2500.00"), "Salário");
        banco.sacar(carlos.getNumero(), new BigDecimal("1200.00"), "Pagamentp aluguel");
        System.out.println("✓ Depósito de R$ 2.500.00 na conta de Maria");
        System.out.println("✓ Saque de R$ 1.200.00 na conta de Carlos");

        // 3. PIX
        System.out.println("\n[3] Transferências PIX...");
        banco.enviarPix(maria.getNumero(), "11987654321", new BigDecimal("800.00"), "Reembolso jantar");
        banco.enviarPix(carlos.getNumero(), "999.000.111-22", new BigDecimal("300.00"), "Presente universitário");
        System.out.println("✓ Maria enviou R$ 800.00 (PIX) para carlos.");
        System.out.println("✓ Carlos enviou R$ 300.00 (PIX) para Ana.");

        // 4. Investimentos
        System.out.println("\n[4] Criando investimentos...");
        var inv1 = banco.criarInvestimento(carlos.getNumero(), "CDB", new BigDecimal("3000.00"), 13.5, 24);
        var inv2 = banco.criarInvestimento(maria.getNumero(), "Tesouro Direto", new BigDecimal("1500.00"), 11.8, 36);
        var inv3 = banco.criarInvestimento(ana.getNumero(), "LCI", new BigDecimal("500.00"), 10.5, 12);
        System.out.printf("✓ CDB de R$ 3.000 - rendimento projetado: R$ %.2f%n", inv1.getRendimentoProjetado());
        System.out.printf("✓ Tesouro de R$ 1.500 - rendimento projetado: R$ %.2f%n", inv2.getRendimentoProjetado());
        System.out.printf("✓ LCI de R$ 500 - rendimento projetado: R$ %.2f%n", inv3.getRendimentoProjetado());

        // 5. Relatórios
        banco.imprimirResumo();
        banco.imprimirExtrato(maria.getNumero());
        banco.imprimirCarteira(carlos.getNumero());
        banco.imprimirHistoricoGeral(null);

        // 6. Menu interativo
        System.out.println("\n=========================================================");
        System.out.println("                    Iniciando menu interativo              ");
        System.out.println("===========================================================");
        new Menu(banco).iniciar();
    }
}
# BancoDigital — Sistema Bancário em Java
## Como executar 
java -jar BancoDigital.jar

Requer Java 17+. Ao iniciar, roda uma demo automática e abre o menu interativo.

## Estrutura do projeto
src/main/java/br/com/claudiobank/
├── Main.java                          
├── model/
│   ├── Conta.java                     
│   ├── Transacao.java                 
│   ├── Investimento.java              
│   ├── TipoConta.java                 
│   └── TipoTransacao.java             
├── service/
│   └── BancoService.java              
├── util/
│   └── Menu.java                      
└── exception/
├── SaldoInsuficienteException.java
├── ContaNaoEncontradaException.java
└── PixException.java

 ## Funcionalidades
### Módulo             |         Funcionalidades

- Contas             |        Criar (Corrente/Poupança/Universitária), listar, consultar saldo

- Depósito           |        Depositar com descrição personalizada

- Saque              |        Sacar com validação de saldo insuficiente

- PIX                |        Enviar, receber, cadastrar chave, listar chaves

- Investimento       |        CDB, LCI, LCA, Tesouro Direto, Ações, FII com cálculo de juros compostos

- Extrato            |        Histórico completo por conta

- Carteira           |        Resumo de investimentos com rendimento projetado por conta

- Relatórios         |        Histórico geral (com filtro por tipo), resumo consolidado do banco

## Regras de negócio

- Saldo nunca pode ficar negativo (lança SaldoInsuficienteException)
- Chave PIX deve ser única no banco (PixException)
- PIX para a própria conta é bloqueado
- Conta de destino do PIX deve ter a chave cadastrada
- Rendimento calculado com juros compostos mensais: M = P × (1 + i/12)^n
- Valor investido é debitado imediatamente do saldo
- Todas as operações geram registro imutável no histórico


## Exemplo de saída — Extrato

EXTRATO  |  Ag. 0001  |  CC 1001-3  |  Maria Oliveira  |  Conta Corrente
CPF: 111.222.333-44   |  Chave PIX: maria@email.com

- [21/05/2026 10:00:00] Depósito        +R$    5000.00  |  Depósito inicial

- [21/05/2026 10:00:01] Depósito        +R$    2500.00  |  Salário

- [21/05/2026 10:00:02] Saque           -R$     800.00  |  PIX enviado para Carlos Souza

- [21/05/2026 10:00:02] PIX Enviado     -R$     800.00  |  Reembolso jantar → Carlos Souza

- [21/05/2026 10:00:03] Saque           -R$    1500.00  |  Aplicação em Tesouro Direto

- [21/05/2026 10:00:03] Investimento    -R$    1500.00  |  ID #2 — Tesouro Direto

SALDO ATUAL:  R$ 5200.00


## Tecnologias

- Java 17+ (compatível com Java 21)
- Zero dependências externas — apenas a JDK padrão
- BigDecimal para precisão monetária
- LocalDateTime para timestamps
- Exceções customizadas para erros de domínio
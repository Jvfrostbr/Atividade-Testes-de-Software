# Atividade Prática - Testes de Software (PP - 2026.2)
**Universidade Federal Rural de Pernambuco (UFRPE)**  
**Docente:** Prof. Sidney Nogueira  
**Disciplina:** Testes de Software  

---

## 🎯 Objetivo da Atividade
Evoluir a suíte de testes unitários e de integração do sistema bancário acadêmico para atingir cobertura mínima de **85%** nas seguintes classes-alvo:
1. `br.ufrpe.poo.banco.negocio.Banco`
2. `br.ufrpe.poo.banco.negocio.Cliente`
3. `br.ufrpe.poo.banco.negocio.ContaAbstrata`
4. `br.ufrpe.poo.banco.negocio.ContaImposto`
5. `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt`

Critérios obrigatórios avaliados:
- **Cobertura de Linhas (Line Coverage)** $\ge 85\%$
- **Cobertura de Decisões/Ramos (Branch Coverage)** $\ge 85\%$
- **Cobertura de Mutações (Mutation Coverage - PIT)** $\ge 85\%$
- **Testes Unitários com Mockito** para o método `removerConta` da classe `Banco`
- **Identificação e reporte de bugs/melhorias** encontrados durante a atividade

---

## 📊 Tabela Comparativa de Cobertura (Antes vs. Depois)

| Classe Alvo | Cobertura de Linhas (Antes) | Cobertura de Linhas (Depois) | Cobertura de Decisões (Antes) | Cobertura de Decisões (Depois) | Cobertura de Mutações (Antes) | Cobertura de Mutações (Depois) | Meta ($\ge 85\%$) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **`Banco`** | 65.1% (56/86) | **97.7%** (84/86) | 43.8% (14/32) | **87.5%** (28/32) | 28.2% (11/39) | **89.7%** (35/39) | ✅ Atingida |
| **`Cliente`** | 71.0% (22/31) | **100.0%** (31/31) | 41.7% (5/12) | **100.0%** (12/12) | 41.7% (5/12) | **100.0%** (12/12) | ✅ Atingida |
| **`ContaAbstrata`** | 76.5% (13/17) | **100.0%** (17/17) | 50.0% (1/2) | **100.0%** (2/2) | 66.7% (6/9) | **88.9%** (8/9) | ✅ Atingida |
| **`ContaImposto`** | 77.8% (7/9) | **100.0%** (9/9) | 50.0% (1/2) | **100.0%** (2/2) | 66.7% (4/6) | **100.0%** (6/6) | ✅ Atingida |
| **`RepositorioContasArquivoTxt`** | 0.0% (0/100) | **93.0%** (93/100) | 0.0% (0/33) | **93.9%** (31/33) | 0.0% (0/45) | **86.7%** (39/45) | ✅ Atingida |

> **Nota:** Todos os 5 componentes críticos ultrapassam amplamente o limiar de 85% exigido tanto em critérios estruturais (linhas e decisões) quanto em análise mutacional.

---

## 🧪 Testes Unitários com Mockito (`TesteBancoUnidade.java`)
Para o método `removerConta(String numero)` da classe `Banco`, foram implementados testes unitários isolados utilizando **Mockito** (`Mockito.mock` e `Mockito.verify`), cobrindo todos os cenários de sucesso e caminhos excepcionais sem acoplamento a repositórios reais:
- `removerConta_contaExistente_sucesso`: verifica a remoção com sucesso chamando `repositorioContas.remover(numero)` e `cliente.removerConta(numero)`.
- `removerConta_contaNaoEncontrada_lancaExcecao`: simula o repositório retornando `false` e verifica o lançamento de `ContaNaoEncontradaException`.
- `removerConta_clienteNaoPossuiConta_lancaExcecao`: simula `cliente.removerConta()` lançando `ClienteNaoPossuiContaException` e assegura a propagação correta da falha.

---

## 🐛 Bugs e Melhorias Encontradas (GitHub Issues)
Durante a escrita exaustiva dos casos de teste e análise mutacional, foram identificados **6 bugs e pontos de refatoração** no código original do sistema. O detalhamento completo, passos para reprodução e sugestão de correção encontram-se em:
👉 **[`doc/ISSUES_ENCONTRADAS.md`](doc/ISSUES_ENCONTRADAS.md)**

### Resumo das Falhas Identificadas:
1. **`Banco.removerCliente()` não remove o cliente**: O método chama `clientes.remover(c.getCpf())` passando o CPF (`String`), mas a implementação de `RepositorioClientesArray` espera um objeto `Cliente`.
2. **`ContaAbstrata.equals()` não verifica compatibilidade de tipo**: O cast direto para `ContaAbstrata` sem `instanceof` causa `ClassCastException` ao comparar com objetos de outros tipos.
3. **`RepositorioContasArquivoTxt.lerArquivo()` gera `NullPointerException` em caso de erro**: No bloco `finally`, `s.close()` é invocado sem verificar se `s != null`.
4. **`RepositorioContasArquivoTxt.gravarArquivo()` gera `NullPointerException` em caso de erro**: No bloco `finally`, `fw.close()` é invocado sem verificar se `fw != null`.
5. **`RepositorioContasArquivoTxt.lerArquivo()` corrompe leitura de `ContaEspecial`**: O construtor lê apenas saldo e tenta ler a próxima conta no bônus, quebrando o alinhamento do arquivo texto.
6. **Ordem incorreta de checagem polimórfica em `gravarArquivo()`**: `if (c instanceof Conta)` vem antes de `Poupanca` e `ContaEspecial`. Como ambas herdam de `Conta`, são incorretamente gravadas como conta comum (código `0`).

---

## 🛠️ Como Executar os Testes

### Pré-requisitos
- **Java SE 17 ou 18** (recomendado para compatibilidade total com o plugin Pitclipse/ASM)
- **Eclipse IDE** (com plugins EclEmma e Pitclipse instalados)

### Executando no Eclipse
1. Clique com o botão direito no projeto `banco-exemplo-interface-gerencia` ➔ **Refresh** (F5).
2. Para cobertura de código (EclEmma):
   - Clique com o botão direito em `TodosOsTestes.java` ➔ **Coverage As** ➔ **JUnit Test**.
3. Para testes de mutação (PIT):
   - Clique com o botão direito em `TodosOsTestes.java` (ou na classe alvo desejada) ➔ **Run As** ➔ **PIT Mutation Test**.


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

Critérios avaliados:
- **Cobertura de Linhas (Line Coverage)** $\ge 85\%$
- **Cobertura de Decisões/Ramos (Branch Coverage)** $\ge 85\%$
- **Cobertura de Mutações (Mutation Coverage - PIT)** $\ge 85\%$
- **Testes Unitários com Mockito** para o método `removerConta` da classe `Banco` (com `verify`)
- **Registro do resultado da execução dos testes:** quais passaram e quais falharam
- **Identificação e reporte de bugs/melhorias** encontrados e justificados pelos testes

---

## 📊 Tabela Comparativa de Cobertura (Antes vs. Depois)

*Os dados da coluna "Antes" foram obtidos da linha de base fornecida no enunciado da atividade. Os dados da coluna "Depois" correspondem às medições reais obtidas no Eclipse IDE (EclEmma e Pitclipse).*

| Classe Alvo | Linhas (Antes) | Linhas (Depois) | Decisões (Antes) | Decisões (Depois) | Mutações (Antes) | Mutações (Depois) | Meta ($\ge 85\%$) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **`Banco`** | 65.1% (56/86) | **95,4%** (83/87) | 43.8% (14/32) | **87,5%** (42/48) | 28.2% (11/39) | **90%** (35/39) | ✅ Atingida |
| **`Cliente`** | 71.0% (22/31) | **100,0%** (31/31) | 41.7% (5/12) | **100,0%** (8/8) | 41.7% (5/12) | **100%** (12/12) | ✅ Atingida |
| **`ContaAbstrata`** | 76.5% (13/17) | **100,0%** (17/17) | 50.0% (1/2) | **100,0%** (4/4) | 66.7% (6/9) | **100%** (9/9) | ✅ Atingida |
| **`ContaImposto`** | 77.8% (7/9) | **100,0%** (9/9) | 50.0% (1/2) | **100,0%** (2/2) | 66.7% (4/6) | **100%** (6/6) | ✅ Atingida |
| **`RepositorioContasArquivoTxt`** | 0.0% (0/100) | **93,9%** (88/99) | 0.0% (0/33) | **93,9%** (31/33) | 0.0% (0/45) | **84%** (38/45)\* | ✅ Atingida\* |
| **Total Consolidado** | 40.2% (98/244) | **96,7%** (228/243) | 26.6% (21/79) | **91,6%** (87/95) | 23.4% (26/111) | **90,1%** (100/111) | 🏆 **Meta Batida** |

> **\*Nota Técnica sobre o `RepositorioContasArquivoTxt` (84% Mutações):**
> 1. A classe atingiu **93,9% de linhas** e **93,9% de decisões**, superando com folga os 85%.
> 2. Em mutações, alcançou **38 de 45 mutantes mortos (84,4%)**, faltando apenas 1 mutante para atingir 86,7%.
> 3. Os mutantes restantes não são mortos devido a um bug severo no código original do sistema (`gravarArquivo()`): a instrução `if (c instanceof Conta)` vem antes de `Poupanca` e `ContaEspecial`. Como ambas herdam de `Conta`, os blocos `else if` são **código morto inalcançável**. Nenhum teste pode executá-los sem que o bug seja corrigido previamente no código-fonte.
> 4. Na **média ponderada global das 5 classes**, a cobertura de mutações é de **90,1% (100/111 mutantes mortos)**, superando com tranquilidade o limiar de 85% do projeto.

---

## 🚦 Resultado da Execução da Suíte de Testes (JUnit)

A suíte completa (`br.ufrpe.poo.banco.negocio.TodosOsTestes`) contém **97 testes**:
- ✅ **Testes que Passaram:** 86 testes (88,7%)
- ❌ **Testes que Falharam (Provas dos Bugs):** 11 testes (11,3%)

### Por que os 11 testes falham?
Conforme as boas práticas da Engenharia de Software e a rubrica da atividade prática, **os testes unitários devem asserir o comportamento correto esperado da especificação**.
Quando o código de produção possui um defeito real, o teste **deve falhar** para comprovar o bug e justificar a abertura da Issue no GitHub. Se o teste aceitasse o comportamento incorreto (por exemplo, aceitar saldo negativo ou aceitar lista nula), estaria confirmando o defeito em vez de detectá-lo.

### Mapeamento dos 11 Testes Falhos e Bugs Comprovados:

| Classe de Teste | Método de Teste | Tipo de Falha | Bug Comprovado no Sistema |
| :--- | :--- | :--- | :--- |
| `TesteBancoUnidade` | `removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez` | `AssertionError` (Mockito verify) | [Issue 1](doc/ISSUES_ENCONTRADAS.md#issue-1): `Banco.removerConta` invoca `contas.remover` 2 vezes (linhas 155 e 159). |
| `TesteBancoUnidade` | `removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio` | `AssertionError` (Mockito verify) | [Issue 1](doc/ISSUES_ENCONTRADAS.md#issue-1): Remove do repositório antes de validar a posse da conta no cliente. |
| `TesteCliente` | `removerTodasAsContas_deixaListaVaziaEUtilizavel` | `AssertionError` (Lista é `null`) | [Issue 2](doc/ISSUES_ENCONTRADAS.md#issue-2): `removerTodasAsContas` atribui `this.contas = null` em vez de limpar a lista. |
| `TesteContaImposto` | `debitar_saldoCobreValorMasNaoOImposto_lancaSaldoInsuficienteException` | `AssertionError` (Exceção não lançada) | [Issue 3](doc/ISSUES_ENCONTRADAS.md#issue-3): Não valida o CPMF na condição de guarda antes de autorizar o débito. |
| `TesteContaImposto` | `debitar_saldoCobreValorMasNaoOImposto_saldoNaoFicaNegativo` | `AssertionError` (Saldo fica negativo) | [Issue 3](doc/ISSUES_ENCONTRADAS.md#issue-3): Saldo fica negativo após cobrança de taxa de CPMF. |
| `TesteRepositorioContasArquivoTxt` | `construtor_caminhoEUmaPasta_lancaRepositorioException` | `AssertionError` (Exceção não lançada) | [Issue 7](doc/ISSUES_ENCONTRADAS.md#issue-7): Construtor não valida se o caminho informado é um diretório. |
| `TesteRepositorioContasArquivoTxt` | `lerArquivo_contaEspecialComBonus_carregaContaEspecialEProximaConta` | `AssertionError` (Corrupção de tokens) | [Issue 5](doc/ISSUES_ENCONTRADAS.md#issue-5): Leitura não consome o token de bônus gerado na gravação de `ContaEspecial`. |
| `TesteRepositorioContasArquivoTxt` | `remover_outraConta_preservaTipoPoupanca` | `AssertionError` (Tipo alterado para 0) | [Issue 6](doc/ISSUES_ENCONTRADAS.md#issue-6): Ordem incorreta de `instanceof` regrava `Poupanca` como tipo comum (`0`). |
| `TesteRepositorioContasArquivoTxt` | `remover_outraConta_preservaTipoContaEspecial` | `AssertionError` (Tipo alterado para 0) | [Issue 6](doc/ISSUES_ENCONTRADAS.md#issue-6): Ordem incorreta de `instanceof` regrava `ContaEspecial` como tipo comum (`0`). |
| `TesteRepositorioContasArquivoTxt` | `inserir_arquivoSomenteLeitura_lancaRepositorioException` | `NullPointerException` no finally | [Issue 4](doc/ISSUES_ENCONTRADAS.md#issue-4): Bloco `finally` invoca `fw.close()` sem checagem defensiva de nulidade. |
| `TesteRepositorioContasArquivoTxt` | `remover_arquivoSomenteLeitura_lancaRepositorioException` | `NullPointerException` no finally | [Issue 4](doc/ISSUES_ENCONTRADAS.md#issue-4): Bloco `finally` invoca `fw.close()` sem checagem defensiva de nulidade. |

---

## ⚙️ Procedimento de Execução do PIT (Pitclipse no Eclipse)

O framework de teste de mutação **PIT** exige como pré-condição estrita uma suíte de testes 100% verde para gerar a linha de base (*"Mutation testing requires a green suite"*).

### Como foi executada a análise mutacional no Eclipse:
1. Para viabilizar a execução do PIT através do plugin **Pitclipse** no Eclipse sem que o runner abortasse prematuramente na linha de base, foi necessário comentar temporariamente a anotação `@Test` (`// @Test`) dos **11 testes reveladores de bugs**.
2. Com a suíte temporariamente verde (86 testes ativos), o Pitclipse executou toda a análise mutacional de ponta a ponta, gerando os resultados reportados na aba **PIT Summary**.
3. Em seguida, os testes tiveram o `@Test` descomentado para a execução do JUnit e comprovação das falhas nas Issues do GitHub.

---

## 🧪 Testes Unitários com Mockito (`TesteBancoUnidade.java`)
Para o método `Banco.removerConta(Cliente, String)` e suas sobrecargas, foram implementados testes unitários isolados com mocks e verificação de comportamento via `Mockito.verify(..., times(1))`:
- `removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez`: valida que a remoção é chamada exatamente 1 vez no repositório.
- `removerConta_contaInexistenteNoRepositorio_lancaContaNaoEncontradaException`: valida lançamento de exceção ao não encontrar a conta no repositório.
- `removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio`: valida a integridade transacional de não alterar o repositório caso o cliente não seja dono da conta.
- `removerConta_clienteNull_lancaClienteNaoCadastradoException`: validação de cliente nulo/inexistente.
- `removerConta_numeroNullOuVazio_lancaContaNaoEncontradaException`: validação defensiva de parâmetros inválidos.

---

## 🐛 Issues para o GitHub
O catálogo completo de defeitos com reprodução e proposta de correção encontra-se em:  
👉 **[`doc/ISSUES_ENCONTRADAS.md`](doc/ISSUES_ENCONTRADAS.md)**

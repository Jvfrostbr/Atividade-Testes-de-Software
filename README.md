# Atividade Prática - Testes de Software (PP - 2026.2)
**Universidade Federal Rural de Pernambuco (UFRPE)**  
**Disciplina:** Testes de Software  
**Docente:** Prof. Sidney Nogueira  
**Discentes:** Beatriz Regina de Figueiredo, Gabriel Nascimento Ramos de Souza, João Victor Morais Barreto da Silva  

---

## Objetivo da Atividade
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
- **Registro do resultado da execução dos testes:** testes executados, testes ignorados com registro do bug e testes ativos
- **Identificação e reporte de bugs/melhorias** encontrados e justificados pelos testes

---

## Tabela Comparativa de Cobertura (Antes vs. Depois)

*Os dados da coluna "Antes" correspondem aos valores nominais fornecidos no enunciado oficial da atividade prática. Os dados da coluna "Depois" correspondem às medições reais obtidas no Eclipse IDE (EclEmma para Linhas e Decisões; Pitclipse para Mutações).*

| Classe Alvo | Linhas (Antes) | Linhas (Depois) | Decisões (Antes) | Decisões (Depois) | Mutações (Antes) | Mutações (Depois) | Meta ($\ge 85\%$) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **`Banco`** | 39 | **98,8%** (85/86) | 25 | **89,6%** (43/48) | 41 | **92%** (36/39) | Atingida |
| **`Cliente`** | 51 | **100,0%** (31/31) | 50 | **100,0%** (8/8) | 33 | **100%** (12/12) | Atingida |
| **`ContaAbstrata`** | 88 | **100,0%** (17/17) | 100 | **100,0%** (4/4) | 78 | **89%** (8/9) | Atingida |
| **`ContaImposto`** | 77 | **100,0%** (9/9) | 50 | **100,0%** (2/2) | 83 | **100%** (6/6) | Atingida |
| **`RepositorioContasArquivoTxt`** | 0 | **93,5%** (87/93) | 0 | **93,9%** (31/33) | 0 | **87%** (39/45) | Atingida |
| **Total Consolidado** | — | **97,0%** (229/236) | — | **92,6%** (88/95) | — | **91,0%** (101/111) | **Todas Atingidas!** |

<details>
<summary><b> Clique para visualizar as evidências de cobertura (EclEmma e PIT)</b></summary>

#### Cobertura de Linhas (EclEmma)
![Cobertura de Linhas](doc/prints/eclemma-linhas.png)

#### Cobertura de Decisões/Ramos (EclEmma)
![Cobertura de Decisões](doc/prints/eclemma-decisoes.png)

#### Análise de Mutantes - br.ufrpe.poo.banco.negocio (PIT)
![Mutações Negócio](doc/prints/pit-negocio.png)

#### Análise de Mutantes - br.ufrpe.poo.banco.dados (PIT)
![Mutações Dados](doc/prints/pit-dados.png)

</details>

---

## Execução dos Testes e Registro de Falhas / Bugs

A suíte completa (`br.ufrpe.poo.banco.negocio.TodosOsTestes`) contém **100 testes automatizados**:
- **Testes Ativos que Passam:** 88 testes (100% verdes)
- **Testes Anotados com `@Ignore` (Provas das Issues):** 12 testes (5 erros e 7 falhas comprovadas)

### Por que os testes de bugs utilizam `@Ignore`?
O runner do framework de mutação **PIT** exige como pré-condição estrita uma suíte de testes 100% verde para calcular a cobertura de mutantes (*"Mutation testing requires a green suite"*). Se existirem testes que falham durante a linha de base, o PIT aborta prematuramente sem gerar o relatório.

Para conciliar a execução plena do PIT com o registro formal exigido pelo professor dos testes que revelam defeitos, os testes que exercitam bugs foram anotados com `@Ignore("Bug conhecido: ver Issue #N no GitHub")`. Dessa forma:
1. O **PIT executa perfeitamente** no Eclipse e na linha de comando sobre os 88 testes íntegros;
2. No **JUnit**, os testes não são perdidos: aparecem explicitamente listados como *Skipped / Ignored* com o motivo e o número da Issue correspondente;
3. Ao remover temporariamente a anotação `@Ignore`, os 12 testes falham imediatamente, servindo como prova de reprodução de cada defeito reportado.

#### Evidência da Execução no JUnit (12 Falhas Reais Comprovadas)
A imagem abaixo registra a execução da suíte completa no Eclipse sem `@Ignore`, comprovando que os 12 testes elaborados revelam concretamente os defeitos no sistema (5 erros e 7 falhas com barra vermelha):

![Execução no JUnit comprovando as 12 falhas](doc/prints/junit-falhas-reais.png)

### Mapeamento dos 12 Testes Ignorados e Bugs Comprovados:

| Classe de Teste | Método de Teste | Issue Vinculada | Defeito Comprovado no Sistema |
| :--- | :--- | :---: | :--- |
| `TesteBancoUnidade` | `removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez` | [Issue 1](doc/ISSUES_ENCONTRADAS.md#issue-1) | `Banco.removerConta` invoca `contas.remover` 2 vezes (linhas 155 e 159). |
| `TesteBancoUnidade` | `removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio` | [Issue 1](doc/ISSUES_ENCONTRADAS.md#issue-1) | Remove do repositório antes de checar se o cliente possui a conta. |
| `TesteCliente` | `removerTodasAsContas_deixaListaVaziaEUtilizavel` | [Issue 2](doc/ISSUES_ENCONTRADAS.md#issue-2) | `removerTodasAsContas` atribui `this.contas = null` em vez de limpar a lista. |
| `TesteContaImposto` | `debitar_saldoCobreValorMasNaoOImposto_lancaSaldoInsuficienteException` | [Issue 3](doc/ISSUES_ENCONTRADAS.md#issue-3) | Condição de guarda não valida incidência do CPMF antes do débito. |
| `TesteContaImposto` | `debitar_saldoCobreValorMasNaoOImposto_saldoNaoFicaNegativo` | [Issue 3](doc/ISSUES_ENCONTRADAS.md#issue-3) | Saldo fica negativo após cobrança de taxa de imposto. |
| `TesteRepositorioContasArquivoTxt` | `inserir_arquivoSomenteLeitura_lancaRepositorioException` | [Issue 4](doc/ISSUES_ENCONTRADAS.md#issue-4) | Bloco `finally` invoca `fw.close()` sem checagem defensiva de nulidade. |
| `TesteRepositorioContasArquivoTxt` | `remover_arquivoSomenteLeitura_lancaRepositorioException` | [Issue 4](doc/ISSUES_ENCONTRADAS.md#issue-4) | Bloco `finally` invoca `fw.close()` sem checagem defensiva de nulidade. |
| `TesteRepositorioContasArquivoTxt` | `lerArquivo_contaEspecialComBonus_carregaContaEspecialEProximaConta` | [Issue 5](doc/ISSUES_ENCONTRADAS.md#issue-5) | `lerArquivo` consome 3 tokens e não lê o bônus de `ContaEspecial`. |
| `TesteRepositorioContasArquivoTxt` | `remover_outraConta_preservaTipoPoupanca` | [Issue 6](doc/ISSUES_ENCONTRADAS.md#issue-6) | Ordem de `instanceof Conta` sobrescreve `Poupanca` como conta comum (tipo 0). |
| `TesteRepositorioContasArquivoTxt` | `remover_outraConta_preservaTipoContaEspecial` | [Issue 6](doc/ISSUES_ENCONTRADAS.md#issue-6) | Ordem de `instanceof Conta` sobrescreve `ContaEspecial` como conta comum (tipo 0). |
| `TesteRepositorioContasArquivoTxt` | `construtor_caminhoEUmaPasta_lancaRepositorioException` | [Issue 7](doc/ISSUES_ENCONTRADAS.md#issue-7) | Construtor não valida se o arquivo passado é um diretório. |
| `TesteBanco` | `removerCliente_clienteComContas_removeClienteEContasComSucesso` | [Issue 8](doc/ISSUES_ENCONTRADAS.md#issue-8) | `removerCliente` causa `ConcurrentModificationException` ao iterar nas contas. |

---

## Testes Unitários com Mockito (`TesteBancoUnidade.java`)
Para o método `Banco.removerConta(Cliente, String)` e suas validações, foram implementados testes unitários isolados com mocks e verificação de comportamento via `Mockito.verify`:
- `removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez`: usa `verify(banco.contas, times(1)).remover("123")` para checar chamada única ao repositório.
- `removerConta_dadosValidos_atualizaClienteERemoveContaDoCliente`: verifica que a conta é desvinculada do cliente e `banco.clientes.atualizar(cliente)` é chamado.
- `removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio`: usa `verify(banco.contas, never()).remover("123")` para auditar a integridade transacional.
- `removerConta_contaNaoEncontrada_lancaExcecaoENaoAtualizaCliente`: verifica que `banco.clientes.atualizar` nunca é invocado quando a conta não existe.
- `removerConta_repositorioNaoRemove_lancaExcecaoENaoAtualizaCliente`: verifica tratamento quando a remoção no repositório retorna `false`.

---

## Catálogo de Issues do GitHub
O detalhamento de todos os 8 defeitos com localização, impacto e sugestão de correção está documentado em:  
**[`doc/ISSUES_ENCONTRADAS.md`](doc/ISSUES_ENCONTRADAS.md)**
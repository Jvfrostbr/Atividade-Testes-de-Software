# Registro de Falhas e Melhorias (Issues para o GitHub)

Conforme a Regra 2 (v, vi) e a Regra 3 da atividade prática **PP - 2026.2**, este documento registra as falhas detectadas durante o desenvolvimento dos testes automatizados e fornece os textos prontos para abertura das Issues no GitHub no padrão exigido: `[Tipo] título da issue`.

---

## Issue 1: [Bug] ConcurrentModificationException ao remover cliente com contas associadas

**Localização:** Classe `Banco`, método `removerCliente(String cpf)`, linhas 138-141.

**Problema observado:**
No método `removerCliente`, o loop itera sobre a coleção retornada por `cliente.getContas()`:
```java
for (String numConta : cliente.getContas()) {
    this.removerConta(cliente, numConta);
}
```
Contudo, o método `removerConta(cliente, numConta)` invoca internamente `cliente.removerConta(numeroConta)`, que remove o elemento da mesma lista `ArrayList<String>` sendo percorrida pelo `for-each`. Isso causa imediatamente um `java.util.ConcurrentModificationException`, quebrando a execução e deixando o banco de dados em estado inconsistente.

**Sugestão:**
Iterar sobre uma cópia da lista de contas ou limpar a lista após a remoção das contas do repositório, por exemplo:
```java
List<String> contasParaRemover = new ArrayList<>(cliente.getContas());
for (String numConta : contasParaRemover) {
    this.removerConta(cliente, numConta);
}
```

---

## Issue 2: [Bug] Incompatibilidade de leitura e escrita para ContaEspecial no repositório de arquivos de texto

**Localização:** Classe `RepositorioContasArquivoTxt`, método `lerArquivo()`, linhas 71-93.

**Problema observado:**
Ao salvar uma `ContaEspecial`, o método `concatenarEmArquivo` / `gravarArquivo` escreve 4 valores na linha:
`3 <numero> <saldo> <bonus>`
Porém, no método `lerArquivo()`, a rotina consome apenas 3 tokens para cada conta:
`tipoConta (nextInt)`, `numero (next)` e `saldo (Double.parseDouble(next))`.
O token correspondente ao `bonus` não é lido nem descartado pelo `Scanner`. Na iteração seguinte, o `Scanner` tenta ler o `bonus` como sendo o `tipoConta` da próxima conta, provocando `java.util.InputMismatchException` ou lendo dados completamente corrompidos.

**Sugestão:**
No método `lerArquivo()`, dentro do `case 3:` ou logo após ler o saldo, verificar se o tipo da conta é especial e consumir o bônus:
```java
case 3:
    double bonus = Double.parseDouble(s.next());
    ContaEspecial ce = new ContaEspecial(numero, saldo);
    // atribuir ou acumular o bonus lido
    conta = ce;
    break;
```

---

## Issue 3: [Melhoria] Remoção duplicada redundante de conta no método removerConta

**Localização:** Classe `Banco`, método `removerConta(Cliente, String)`, linhas 155-160.

**Problema observado:**
O método `removerConta` executa a chamada `this.contas.remover(numeroConta)` na linha 155 para validação:
```java
if (!this.contas.remover(numeroConta))
    throw new ContaNaoEncontradaException();
cliente.removerConta(numeroConta);
this.clientes.atualizar(cliente);
this.contas.remover(numeroConta); // Linha 159: redundante
```
A segunda chamada na linha 159 é completamente desnecessária, consome processamento e gera nova gravação em disco no repositório texto.

**Sugestão:**
Remover a chamada duplicada na linha 159.

---

## Issue 4: [Melhoria] Método removerTodasAsContas atribui null à lista de contas do Cliente

**Localização:** Classe `Cliente`, método `removerTodasAsContas()`, linha 106.

**Problema observado:**
O método define `this.contas = null;`. Se qualquer outro método do cliente (como `adicionarConta`, `getContas`, `procurarConta`) for invocado após essa operação, ocorrerá `NullPointerException`.

**Sugestão:**
Utilizar `this.contas.clear();` em vez de atribuir `null`.

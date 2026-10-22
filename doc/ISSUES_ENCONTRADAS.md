# Registro de Falhas e Melhorias (Issues para o GitHub)

Conforme as regras da atividade prática **PP - 2026.2 (Prof. Sidney Nogueira)**, este documento registra formalmente as falhas e oportunidades de melhoria identificadas durante o desenvolvimento dos testes automatizados e análise mutacional. Cada item está estruturado no formato oficial exigido para abertura de issues no repositório GitHub (`[Tipo] Título da Issue`).

---

## Issue 1: [Bug] Chamada duplicada e remoção prematura em `Banco.removerConta`

- **Localização:** `br.ufrpe.poo.banco.negocio.Banco.java`, método `removerConta(Cliente, String)`, linhas 155-159.
- **Teste(s) que comprova(m) a falha:**
  - `TesteBancoUnidade.removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez`
  - `TesteBancoUnidade.removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio`
- **Problema observado:**
  O método remove a conta do repositório duas vezes consecutivas:
  ```java
  if (!this.contas.remover(numeroConta))
      throw new ContaNaoEncontradaException();
  cliente.removerConta(numeroConta);
  this.clientes.atualizar(cliente);
  this.contas.remover(numeroConta); // Linha 159: redundante
  ```
  Além da redundância na linha 159, há uma falha de consistência transacional: a conta é removida do repositório (`this.contas.remover`) *antes* de remover do cliente (`cliente.removerConta`). Se o cliente não possuir a referida conta, `cliente.removerConta` lança `ClienteNaoPossuiContaException`, mas a conta já foi excluída do repositório, deixando o sistema em estado inconsistente.
- **Sugestão:**
  Validar a posse da conta no cliente antes de efetuar a exclusão no repositório e remover a segunda chamada redundante na linha 159:
  ```java
  cliente.removerConta(numeroConta);
  if (!this.contas.remover(numeroConta)) {
      throw new ContaNaoEncontradaException();
  }
  this.clientes.atualizar(cliente);
  ```

---

## Issue 2: [Bug] `Cliente.removerTodasAsContas` atribui `null` à lista de contas

- **Localização:** `br.ufrpe.poo.banco.negocio.Cliente.java`, método `removerTodasAsContas()`, linha 106.
- **Teste que comprova a falha:**
  - `TesteCliente.removerTodasAsContas_deixaListaVaziaEUtilizavel`
- **Problema observado:**
  O método implementa a remoção de contas atribuindo `null` à referência interna:
  ```java
  this.contas = null;
  ```
  Isso quebra o contrato do objeto: qualquer chamada subsequente a `adicionarConta`, `getContas` ou `procurarConta` resulta em `NullPointerException`.
- **Sugestão:**
  Substituir a atribuição por limpeza da coleção:
  ```java
  if (this.contas != null) {
      this.contas.clear();
  }
  ```

---

## Issue 3: [Bug] `ContaImposto.debitar` não valida incidência do CPMF e permite saldo negativo

- **Localização:** `br.ufrpe.poo.banco.negocio.ContaImposto.java`, método `debitar(double)`, linhas 40-45.
- **Teste(s) que comprova(m) a falha:**
  - `TesteContaImposto.debitar_saldoCobreValorMasNaoOImposto_lancaSaldoInsuficienteException`
  - `TesteContaImposto.debitar_saldoCobreValorMasNaoOImposto_saldoNaoFicaNegativo`
- **Problema observado:**
  A condição de guarda valida apenas se o saldo é suficiente para o valor nominal do débito, ignorando o imposto:
  ```java
  if (this.getSaldo() >= valor) {
      this.setSaldo(this.getSaldo() - valor - (valor * CPMF));
  } else {
      throw new SaldoInsuficienteException(...);
  }
  ```
  Por exemplo, se uma conta possui saldo de R$ 100,00 e solicita débito de R$ 100,00, a condição é aceita, porém o débito final é de R$ 100,38, resultando em saldo negativo de -R$ 0,38, violando o invariante da conta.
- **Sugestão:**
  Calcular o débito total prévio (valor + imposto) e verificar se o saldo é suficiente para cobrir o total:
  ```java
  double valorTotal = valor + (valor * CPMF);
  if (this.getSaldo() >= valorTotal) {
      this.setSaldo(this.getSaldo() - valorTotal);
  } else {
      throw new SaldoInsuficienteException(this.getNumero(), this.getSaldo());
  }
  ```

---

## Issue 4: [Bug] `NullPointerException` no fechamento de fluxos de I/O em `RepositorioContasArquivoTxt`

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, métodos `concatenarEmArquivo` (linha 131), `gravarArquivo` (linha 170) e `lerArquivo` (linha 97).
- **Teste(s) que comprova(m) a falha:**
  - `TesteRepositorioContasArquivoTxt.inserir_arquivoSomenteLeitura_lancaRepositorioException`
  - `TesteRepositorioContasArquivoTxt.remover_arquivoSomenteLeitura_lancaRepositorioException`
- **Problema observado:**
  Nos blocos `finally`, os objetos `Scanner` e `FileWriter` são fechados sem validação de nulidade:
  ```java
  finally {
      fw.close(); // Se o construtor do FileWriter falhar por permissão, fw é null -> NPE
  }
  ```
  Em falhas de permissão ou caminho inválido, a `IOException` original é mascarada por um `NullPointerException`, impedindo o lançamento da `RepositorioException` tratada.
- **Sugestão:**
  Adicionar verificação defensiva de nulidade ou utilizar a instrução `try-with-resources`:
  ```java
  finally {
      if (fw != null) {
          fw.close();
      }
  }
  ```

---

## Issue 5: [Bug] Desserialização corrompida de `ContaEspecial` em `RepositorioContasArquivoTxt.lerArquivo`

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, método `lerArquivo()`, linhas 71-93.
- **Teste que comprova a falha:**
  - `TesteRepositorioContasArquivoTxt.lerArquivo_contaEspecialComBonus_carregaContaEspecialEProximaConta`
- **Problema observado:**
  Ao salvar uma `ContaEspecial`, o método `concatenarEmArquivo` grava 4 colunas:
  `3 <numero> <saldo> <bonus>`
  Entretanto, o método `lerArquivo()` consome apenas 3 colunas para qualquer conta:
  `tipoConta (nextInt)`, `numero (next)` e `saldo (Double.parseDouble(next))`.
  O valor do `bonus` permanece pendente no `Scanner`. Na iteração seguinte, o `Scanner` lê o bônus como se fosse o identificador de tipo da próxima conta, provocando `InputMismatchException` ou corrupção total do repositório.
- **Sugestão:**
  No `switch(tipoConta)` do método `lerArquivo()`, no `case 3:` (ContaEspecial), consumir o token de bônus e atribuí-lo à conta:
  ```java
  case 3:
      double bonus = Double.parseDouble(s.next());
      ContaEspecial ce = new ContaEspecial(numero, saldo);
      ce.creditar(bonus); // ou método específico de recuperação de bônus
      conta = ce;
      break;
  ```

---

## Issue 6: [Bug] Ordem incorreta de verificação de tipos (`instanceof`) ao gravar arquivo

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, método `gravarArquivo()`, linhas 143-162.
- **Teste(s) que comprova(m) a falha:**
  - `TesteRepositorioContasArquivoTxt.remover_outraConta_preservaTipoPoupanca`
  - `TesteRepositorioContasArquivoTxt.remover_outraConta_preservaTipoContaEspecial`
- **Problema observado:**
  A verificação de tipos na gravação foi implementada na seguinte ordem:
  ```java
  if (c instanceof Conta) {
      linha = "0 " + c.getNumero() + " " + c.getSaldo();
  } else if (c instanceof Poupanca) {
      linha = "1 " + ...;
  } else if (c instanceof ContaEspecial) {
      linha = "3 " + ...;
  }
  ```
  Como `Poupanca` e `ContaEspecial` são subclasses de `Conta`, a primeira condição (`instanceof Conta`) é sempre verdadeira para todas elas. Com isso, os blocos `else if` de `Poupanca` e `ContaEspecial` são código inalcançável (dead code). Ao remover ou atualizar qualquer conta, todas as contas especiais e poupanças são regravadas incorretamente como contas simples (tipo `0`).
- **Sugestão:**
  Inverter a ordem das checagens polimórficas, verificando as subclasses mais específicas antes da classe base:
  ```java
  if (c instanceof Poupanca) {
      linha = "1 " + c.getNumero() + " " + c.getSaldo();
  } else if (c instanceof ContaEspecial) {
      linha = "3 " + c.getNumero() + " " + c.getSaldo() + " " + ((ContaEspecial) c).getBonus();
  } else if (c instanceof ContaImposto) {
      linha = "2 " + c.getNumero() + " " + c.getSaldo();
  } else if (c instanceof Conta) {
      linha = "0 " + c.getNumero() + " " + c.getSaldo();
  }
  ```

---

## Issue 7: [Bug] Falta de validação de diretório no construtor de `RepositorioContasArquivoTxt`

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, construtor, linhas 40-55.
- **Teste que comprova a falha:**
  - `TesteRepositorioContasArquivoTxt.construtor_caminhoEUmaPasta_lancaRepositorioException`
- **Problema observado:**
  Se o caminho passado como parâmetro apontar para um diretório pré-existente em vez de um arquivo, o método `createNewFile()` retorna falso e não lança exceção imediata. Porém, qualquer operação subsequente de leitura ou escrita causará falhas imprevisíveis no sistema.
- **Sugestão:**
  Verificar no construtor se o arquivo informado é um diretório e lançar `RepositorioException`:
  ```java
  if (this.arquivo.isDirectory()) {
      throw new RepositorioException("O caminho informado é um diretório, não um arquivo.");
  }
  ```

---

## Issue 8: [Bug] `ConcurrentModificationException` em `Banco.removerCliente` ao iterar sobre contas

- **Localização:** `br.ufrpe.poo.banco.negocio.Banco.java`, método `removerCliente(String)`, linhas 138-142.
- **Problema observado:**
  O loop `for-each` itera diretamente sobre a lista retornada por `cliente.getContas()`:
  ```java
  for (String numConta : cliente.getContas()) {
      this.removerConta(cliente, numConta);
  }
  ```
  O método `this.removerConta(cliente, numConta)` invoca `cliente.removerConta(numConta)`, que modifica estruturalmente o `ArrayList` enquanto ele está sendo percorrido pelo iterador, provocando `ConcurrentModificationException`.
- **Sugestão:**
  Iterar sobre uma cópia superficial da lista de contas:
  ```java
  List<String> contas = new ArrayList<>(cliente.getContas());
  for (String numConta : contas) {
      this.removerConta(cliente, numConta);
  }
  ```

---

## Issue 9: [Bug] `ContaAbstrata.equals` lança `ClassCastException` ao comparar com objetos de outro tipo

- **Localização:** `br.ufrpe.poo.banco.negocio.ContaAbstrata.java`, método `equals(Object)`, linhas 45-50.
- **Problema observado:**
  O método realiza coerção de tipo direta sem verificar previamente a instância:
  ```java
  ContaAbstrata c = (ContaAbstrata) obj;
  ```
  Se `equals` for invocado com uma `String`, um `Cliente` ou qualquer outro objeto, lança imediatamente `ClassCastException`, violando a especificação do contrato `equals(Object)`.
- **Sugestão:**
  Validar a instância antes da coerção:
  ```java
  if (obj instanceof ContaAbstrata) {
      ContaAbstrata c = (ContaAbstrata) obj;
      return this.numero.equals(c.numero);
  }
  return false;
  ```

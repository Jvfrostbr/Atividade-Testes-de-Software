# Registro de Falhas e Melhorias (Issues para o GitHub)

Registra formalmente as falhas e oportunidades de melhoria identificadas durante o desenvolvimento dos testes automatizados e análise mutacional.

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

- **Localização:** `br.ufrpe.poo.banco.negocio.ContaImposto.java`, método `debitar(double)`, linhas 26-31.
- **Teste(s) que comprova(m) a falha:**
  - `TesteContaImposto.debitar_saldoCobreValorMasNaoOImposto_lancaSaldoInsuficienteException`
  - `TesteContaImposto.debitar_saldoCobreValorMasNaoOImposto_saldoNaoFicaNegativo`
- **Problema observado:**
  A condição de guarda valida apenas se o saldo é suficiente para o valor nominal do débito, ignorando o imposto:
  ```java
  if (this.getSaldo() < valor)
      throw new SaldoInsuficienteException(this.getNumero(),
              this.getSaldo());
  double imposto = valor * CPMF;
  double total = valor + imposto;
  this.setSaldo(this.getSaldo() - total);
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
  } finally {
      try {
          fw.close(); // se new FileWriter(...) falhar por permissão, fw é null -> NPE
      } catch (IOException e) {
          throw new RepositorioException(e);
      }
  }
  ```
  O mesmo ocorre em `lerArquivo()` com `s.close()` quando `new Scanner(arquivo)` falha. Em falhas de permissão ou caminho inválido, a `IOException` original é mascarada por um `NullPointerException`, impedindo o lançamento da `RepositorioException` tratada.
- **Sugestão:**
  Adicionar verificação defensiva de nulidade ou utilizar a instrução `try-with-resources`:
  ```java
  try (FileWriter fw = new FileWriter(arquivo, true)) {
      ...
  } catch (IOException e) {
      throw new RepositorioException(e);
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
  No `switch(tipoConta)` do método `lerArquivo()`, no `case 3:` (ContaEspecial), consumir o token de bônus e restaurá-lo na conta. Não se deve usar `ce.creditar(bonus)`, pois `ContaEspecial.creditar` somaria o bônus ao saldo e ainda geraria 1% de bônus novo. Como o atributo `bonus` é `protected` e o repositório está em outro pacote (`dados`), é preciso expor uma forma de restaurá-lo, por exemplo um construtor adicional em `ContaEspecial`:
  ```java
  // ContaEspecial
  public ContaEspecial(String numero, double saldo, double bonus) {
      super(numero, saldo);
      this.bonus = bonus;
  }

  // RepositorioContasArquivoTxt.lerArquivo()
  case 3:
      double bonus = Double.parseDouble(s.next());
      conta = new ContaEspecial(numero, saldo, bonus);
      break;
  ```

---

## Issue 6: [Bug] Ordem incorreta de verificação de tipos (`instanceof`) ao gravar arquivo

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, método `gravarArquivo()`, linhas 151-159.
- **Teste(s) que comprova(m) a falha:**
  - `TesteRepositorioContasArquivoTxt.remover_outraConta_preservaTipoPoupanca`
  - `TesteRepositorioContasArquivoTxt.remover_outraConta_preservaTipoContaEspecial`
- **Problema observado:**
  A verificação de tipos na gravação foi implementada na seguinte ordem:
  ```java
  if (c instanceof Conta) {
      fw.write("0 " + c.getNumero() + " " + c.getSaldo());
  } else if (c instanceof Poupanca) {
      fw.write("1 " + c.getNumero() + " " + c.getSaldo());
  } else if (c instanceof ContaImposto) {
      fw.write("2 " + c.getNumero() + " " + c.getSaldo());
  } else if (c instanceof ContaEspecial) {
      fw.write("3 " + c.getNumero() + " " + c.getSaldo() + " "
              + ((ContaEspecial) c).getBonus());
  }
  ```
  Como `Poupanca` e `ContaEspecial` são subclasses de `Conta`, a primeira condição (`instanceof Conta`) é verdadeira para ambas. Com isso, os ramos de `Poupanca` e `ContaEspecial` são código inalcançável (dead code). `ContaImposto` não é afetada, pois herda diretamente de `ContaAbstrata`. Ao remover ou atualizar qualquer conta, todas as poupanças e contas especiais do arquivo são regravadas como contas simples (tipo `0`). O método `concatenarEmArquivo` (linhas 114-122) já usa a ordem correta, o que torna o comportamento de `inserir` inconsistente com o de `remover`/`atualizar`.
- **Sugestão:**
  Verificar as subclasses mais específicas antes da classe base, na mesma ordem já usada em `concatenarEmArquivo`:
  ```java
  if (c instanceof Poupanca) {
      fw.write("1 " + c.getNumero() + " " + c.getSaldo());
  } else if (c instanceof ContaImposto) {
      fw.write("2 " + c.getNumero() + " " + c.getSaldo());
  } else if (c instanceof ContaEspecial) {
      fw.write("3 " + c.getNumero() + " " + c.getSaldo() + " "
              + ((ContaEspecial) c).getBonus());
  } else if (c instanceof Conta) {
      fw.write("0 " + c.getNumero() + " " + c.getSaldo());
  }
  ```

---

## Issue 7: [Bug] Falta de validação de diretório no construtor de `RepositorioContasArquivoTxt`

- **Localização:** `br.ufrpe.poo.banco.dados.RepositorioContasArquivoTxt.java`, construtor, linhas 48-58 (e `lerArquivo()`, linhas 71 e 97).
- **Teste que comprova a falha:**
  - `TesteRepositorioContasArquivoTxt.construtor_caminhoEUmaPasta_lancaRepositorioException`
- **Problema observado:**
  O construtor só verifica `arquivo.exists()`. Se o caminho apontar para um diretório existente, essa verificação é verdadeira, `createNewFile()` nem é chamado e o construtor segue para `lerArquivo()`. Lá, `new Scanner(arquivo)` lança `FileNotFoundException` (não é possível ler um diretório como arquivo); o `catch` tenta converter em `RepositorioException`, mas o `finally` executa `s.close()` com `s == null` e lança `NullPointerException`, que substitui a exceção tratada:
  ```java
  if (!arquivo.exists()) {   // diretório existe -> pula a criação
      ...
  }
  this.lerArquivo();         // new Scanner(diretorio) -> FileNotFoundException
  ...
  } finally {
      s.close();             // s == null -> NullPointerException
  }
  ```
  Quem usa o repositório recebe um `NullPointerException` em vez da `RepositorioException` declarada na assinatura do construtor.
- **Sugestão:**
  Validar no construtor que o caminho não é um diretório e, junto com a correção da Issue 4, proteger o `finally` de `lerArquivo()` contra `Scanner` nulo:
  ```java
  if (arquivo.isDirectory()) {
      throw new RepositorioException("O caminho informado é um diretório, não um arquivo.");
  }
  ```

---

## Issue 8: [Bug] `ConcurrentModificationException` em `Banco.removerCliente` ao iterar sobre contas

- **Localização:** `br.ufrpe.poo.banco.negocio.Banco.java`, método `removerCliente(String)`, linhas 139-141.
- **Teste que comprova a falha:**
  - `TesteBanco.removerCliente_clienteComContas_removeClienteEContasComSucesso`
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


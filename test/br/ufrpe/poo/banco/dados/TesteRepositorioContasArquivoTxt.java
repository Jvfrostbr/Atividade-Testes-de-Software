package br.ufrpe.poo.banco.dados;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import br.ufrpe.poo.banco.exceptions.RepositorioException;
import br.ufrpe.poo.banco.exceptions.SaldoInsuficienteException;
import br.ufrpe.poo.banco.iterator.IteratorContaAbstrata;
import br.ufrpe.poo.banco.negocio.Conta;
import br.ufrpe.poo.banco.negocio.ContaAbstrata;
import br.ufrpe.poo.banco.negocio.ContaEspecial;
import br.ufrpe.poo.banco.negocio.ContaImposto;
import br.ufrpe.poo.banco.negocio.Poupanca;

/**
 * Testes de RepositorioContasArquivoTxt. Usa arquivos temporarios e so acessa a
 * classe pelos metodos publicos. Testes marcados com "FALHA ESPERADA" exercitam
 * bugs conhecidos do codigo (ver doc/ISSUES_ENCONTRADAS.md).
 */
public class TesteRepositorioContasArquivoTxt {

	private File arquivoTeste;

	@Before
	public void setUp() throws IOException {
		arquivoTeste = File.createTempFile("contas_teste", ".txt");
		arquivoTeste.deleteOnExit();
	}

	@After
	public void tearDown() {
		if (arquivoTeste != null && arquivoTeste.exists()) {
			arquivoTeste.setWritable(true);
			arquivoTeste.delete();
		}
	}

	// ----------------------------- auxiliares -----------------------------

	private List<String> lerLinhas() throws IOException {
		return Files.readAllLines(arquivoTeste.toPath());
	}

	private void escreverArquivo(String conteudo) throws IOException {
		FileWriter fw = new FileWriter(arquivoTeste);
		fw.write(conteudo);
		fw.close();
	}

	private static ContaAbstrata contaDeTipoNaoSuportado(String numero) {
		return new ContaAbstrata(numero, 100) {
			private static final long serialVersionUID = 1L;

			@Override
			public void debitar(double valor) throws SaldoInsuficienteException {
			}
		};
	}

	// ------------------------------ construtor ------------------------------

	@Test
	public void construtor_arquivoNaoExiste_criaArquivoVazio() throws Exception {
		File novoArquivo = new File(arquivoTeste.getParentFile(), "novo_arquivo_inexistente.txt");
		novoArquivo.delete();
		novoArquivo.deleteOnExit();

		new RepositorioContasArquivoTxt(novoArquivo);

		assertTrue(novoArquivo.exists());
		assertEquals(0, novoArquivo.length());
	}

	@Test
	public void construtor_arquivoJaExiste_naoApagaConteudo() throws Exception {
		escreverArquivo("0 100 50.0\n");

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertTrue(repo.existe("100"));
	}

	@Test(expected = RepositorioException.class)
	public void construtor_pastaPaiInexistente_lancaRepositorioException() throws Exception {
		File pastaInexistente = new File(arquivoTeste.getParentFile(), "pasta_que_nao_existe_xyz");
		new RepositorioContasArquivoTxt(new File(pastaInexistente, "contas.txt"));
	}

	/**
	 * FALHA ESPERADA (bug): se o arquivo nao pode ser aberto para leitura, o
	 * Scanner continua null e o finally de lerArquivo lanca NullPointerException
	 * em vez de RepositorioException. Aqui o "arquivo" e uma pasta.
	 */
	@Ignore("Bug conhecido: ver Issue 7 no GitHub (diretorio nao validado no construtor)")
	@Test(expected = RepositorioException.class)
	public void construtor_caminhoEUmaPasta_lancaRepositorioException() throws Exception {
		File pasta = Files.createTempDirectory("contas_pasta").toFile();
		pasta.deleteOnExit();
		new RepositorioContasArquivoTxt(pasta);
	}


	/**
	 * O construtor registra a causa no stderr (printStackTrace) antes de lancar
	 * RepositorioException. Captura o stderr para garantir esse registro.
	 */
	@Test
	public void construtor_falhaAoCriarArquivo_registraErroNoStderrELancaExcecao() throws Exception {
		File pastaInexistente = new File(arquivoTeste.getParentFile(), "pasta_inexistente_stderr_xyz");
		java.io.PrintStream stderrOriginal = System.err;
		java.io.ByteArrayOutputStream capturado = new java.io.ByteArrayOutputStream();
		System.setErr(new java.io.PrintStream(capturado, true));
		try {
			new RepositorioContasArquivoTxt(new File(pastaInexistente, "contas.txt"));
			fail("Deveria ter lancado RepositorioException");
		} catch (RepositorioException e) {
			assertTrue(capturado.toString().contains("IOException"));
		} finally {
			System.setErr(stderrOriginal);
		}
	}

	/**
	 * A linha de ContaEspecial sem o campo bonus (3 campos) e lida corretamente.
	 */
	@Test
	public void lerArquivo_contaEspecialSemBonus_carregaContaEspecial() throws Exception {
		escreverArquivo("3 103 800.0\n");

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertTrue(repo.procurar("103") instanceof ContaEspecial);
		assertEquals(800.0, repo.procurar("103").getSaldo(), 0.001);
	}

	// ------------------------------- leitura -------------------------------

	@Test
	public void lerArquivo_contasSimples_criaCadaTipoComNumeroESaldo() throws Exception {
		escreverArquivo("0 100 500.0\n1 101 600.0\n2 102 700.0\n");

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		ContaAbstrata c0 = repo.procurar("100");
		assertTrue(c0 instanceof Conta);
		assertFalse(c0 instanceof Poupanca);
		assertEquals(500.0, c0.getSaldo(), 0.001);

		ContaAbstrata c1 = repo.procurar("101");
		assertTrue(c1 instanceof Poupanca);
		assertEquals(600.0, c1.getSaldo(), 0.001);

		ContaAbstrata c2 = repo.procurar("102");
		assertTrue(c2 instanceof ContaImposto);
		assertEquals(700.0, c2.getSaldo(), 0.001);
	}

	@Test
	public void lerArquivo_arquivoVazio_repositorioSemContas() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertFalse(repo.getIterator().hasNext());
	}

	@Test(expected = RepositorioException.class)
	public void lerArquivo_tipoInvalido_lancaRepositorioException() throws Exception {
		escreverArquivo("9 999 500.0\n");
		new RepositorioContasArquivoTxt(arquivoTeste);
	}

	/**
	 * FALHA ESPERADA (bug): a conta especial e gravada com 4 campos (inclui o
	 * bonus), mas lerArquivo le so 3. O bonus e lido como tipo da proxima conta e
	 * o construtor falha com InputMismatchException.
	 */
	@Ignore("Bug conhecido: ver Issue 5 no GitHub (bonus de ContaEspecial nao consumido)")
	@Test
	public void lerArquivo_contaEspecialComBonus_carregaContaEspecialEProximaConta() throws Exception {
		escreverArquivo("3 103 800.0 50.0\n0 104 100.0\n");

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertTrue(repo.procurar("103") instanceof ContaEspecial);
		assertTrue(repo.existe("104"));
	}

	// ------------------------------- inserir -------------------------------

	@Test
	public void inserir_todosOsTipos_gravaUmaLinhaPorContaNoFormatoEsperado() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertTrue(repo.inserir(new Conta("200", 100)));
		assertTrue(repo.inserir(new Poupanca("201", 200)));
		assertTrue(repo.inserir(new ContaImposto("202", 300)));
		assertTrue(repo.inserir(new ContaEspecial("203", 400)));

		assertEquals(Arrays.asList("0 200 100.0", "1 201 200.0", "2 202 300.0", "3 203 400.0 0.0"), lerLinhas());
	}

	@Test
	public void inserir_contaDuplicada_retornaFalseENaoGravaDeNovo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("210", 100);
		repo.inserir(c);

		assertFalse(repo.inserir(c));

		assertEquals(1, lerLinhas().size());
	}

	@Test(expected = RepositorioException.class)
	public void inserir_tipoDeContaNaoSuportado_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(contaDeTipoNaoSuportado("888"));
	}

	/**
	 * FALHA ESPERADA (bug): quando a escrita falha, o finally chama fw.close() com
	 * fw == null e lanca NullPointerException em vez de RepositorioException.
	 * O teste e ignorado se o sistema permitir escrever em arquivo somente leitura
	 * (ex.: usuario administrador).
	 */
	@Ignore("Bug conhecido: ver Issue 4 no GitHub (NullPointerException no finally)")
	@Test(expected = RepositorioException.class)
	public void inserir_arquivoSomenteLeitura_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		arquivoTeste.setReadOnly();
		try {
			Assume.assumeFalse(arquivoTeste.canWrite());
			repo.inserir(new Conta("991", 100));
		} finally {
			arquivoTeste.setWritable(true);
		}
	}

	// ------------------------------- remover -------------------------------

	@Test
	public void remover_contaExistente_removeERegravaArquivoSemEla() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("301", 100));
		repo.inserir(new ContaImposto("302", 200));

		assertTrue(repo.remover("301"));

		assertFalse(repo.existe("301"));
		assertEquals(Arrays.asList("2 302 200.0"), lerLinhas());
	}

	@Test
	public void remover_contaInexistente_retornaFalseENaoAlteraArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("311", 100));

		assertFalse(repo.remover("999"));

		assertEquals(Arrays.asList("0 311 100.0"), lerLinhas());
	}

	/**
	 * FALHA ESPERADA (bug): gravarArquivo testa "instanceof Conta" primeiro, e
	 * Poupanca herda de Conta. A poupanca e regravada como tipo 0 e perde o tipo.
	 */
	@Ignore("Bug conhecido: ver Issue 6 no GitHub (instanceof Conta sobrescreve Poupanca como tipo 0)")
	@Test
	public void remover_outraConta_preservaTipoPoupanca() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("321", 100));
		repo.inserir(new Poupanca("322", 200));

		repo.remover("321");

		RepositorioContasArquivoTxt recarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertTrue(recarregado.procurar("322") instanceof Poupanca);
	}

	/**
	 * FALHA ESPERADA (bug): mesmo problema do teste anterior para ContaEspecial,
	 * que tambem herda de Conta.
	 */
	@Ignore("Bug conhecido: ver Issue 6 no GitHub (instanceof Conta sobrescreve ContaEspecial como tipo 0)")
	@Test
	public void remover_outraConta_preservaTipoContaEspecial() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("331", 100));
		repo.inserir(new ContaEspecial("332", 200));

		repo.remover("331");

		RepositorioContasArquivoTxt recarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertTrue(recarregado.procurar("332") instanceof ContaEspecial);
	}

	/**
	 * Uma conta de tipo nao suportado entra no array em memoria antes de a escrita
	 * falhar; ao regravar o arquivo (remover), gravarArquivo deve recusar o tipo.
	 */
	@Test(expected = RepositorioException.class)
	public void remover_comContaDeTipoNaoSuportadoNoRepositorio_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("341", 100));
		try {
			repo.inserir(contaDeTipoNaoSuportado("777"));
			fail("Deveria ter lancado RepositorioException ao inserir");
		} catch (RepositorioException e) {
			// esperado: a conta ja esta no array, mas nao foi gravada
		}

		repo.remover("341");
	}

	/**
	 * FALHA ESPERADA (bug): mesmo defeito do finally em gravarArquivo (fw null).
	 * Ignorado quando o sistema permite escrita em arquivo somente leitura.
	 */
	@Ignore("Bug conhecido: ver Issue 4 no GitHub (NullPointerException no finally)")
	@Test(expected = RepositorioException.class)
	public void remover_arquivoSomenteLeitura_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("992", 100));
		arquivoTeste.setReadOnly();
		try {
			Assume.assumeFalse(arquivoTeste.canWrite());
			repo.remover("992");
		} finally {
			arquivoTeste.setWritable(true);
		}
	}

	// ------------------------------ atualizar ------------------------------

	@Test
	public void atualizar_contaExistente_gravaNovoSaldoNoArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("401", 100);
		repo.inserir(c);
		c.creditar(50);

		assertTrue(repo.atualizar(c));

		RepositorioContasArquivoTxt recarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertEquals(150.0, recarregado.procurar("401").getSaldo(), 0.001);
	}

	@Test
	public void atualizar_contaInexistente_retornaFalseENaoAlteraArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("411", 100));

		assertFalse(repo.atualizar(new Conta("999", 50)));

		assertEquals(Arrays.asList("0 411 100.0"), lerLinhas());
	}

	@Test
	public void atualizar_todosOsTipos_gravaSaldosAtualizados() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("421", 100);
		Poupanca p = new Poupanca("422", 200);
		ContaImposto ci = new ContaImposto("423", 300);
		ContaEspecial ce = new ContaEspecial("424", 400);
		repo.inserir(c);
		repo.inserir(p);
		repo.inserir(ci);
		repo.inserir(ce);

		c.setSaldo(110);
		p.setSaldo(220);
		ci.setSaldo(330);
		ce.setSaldo(440);
		assertTrue(repo.atualizar(c));
		assertTrue(repo.atualizar(p));
		assertTrue(repo.atualizar(ci));
		assertTrue(repo.atualizar(ce));

		RepositorioContasArquivoTxt recarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertEquals(110.0, recarregado.procurar("421").getSaldo(), 0.001);
		assertEquals(220.0, recarregado.procurar("422").getSaldo(), 0.001);
		assertEquals(330.0, recarregado.procurar("423").getSaldo(), 0.001);
		assertEquals(440.0, recarregado.procurar("424").getSaldo(), 0.001);
	}

	// ------------------------ procurar / existe / iterator ------------------------

	@Test
	public void procurar_contaExistente_retornaContaCorreta() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("501", 100);
		repo.inserir(c);

		assertNotNull(repo.procurar("501"));
		assertEquals("501", repo.procurar("501").getNumero());
	}

	@Test
	public void procurar_contaInexistente_retornaNull() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("501", 100));

		assertNull(repo.procurar("Inexistente"));
	}

	@Test
	public void existe_contaInexistente_retornaFalse() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		assertFalse(repo.existe("99999"));
	}

	@Test
	public void getIterator_iteraSobreTodasAsContasNaOrdemDeInsercao() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("601", 100));
		repo.inserir(new Conta("602", 200));

		IteratorContaAbstrata it = repo.getIterator();

		assertTrue(it.hasNext());
		assertEquals("601", it.next().getNumero());
		assertTrue(it.hasNext());
		assertEquals("602", it.next().getNumero());
		assertFalse(it.hasNext());
	}
}

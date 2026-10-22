package br.ufrpe.poo.banco.dados;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import br.ufrpe.poo.banco.exceptions.RepositorioException;
import br.ufrpe.poo.banco.exceptions.SaldoInsuficienteException;
import br.ufrpe.poo.banco.iterator.IteratorContaAbstrata;
import br.ufrpe.poo.banco.negocio.Conta;
import br.ufrpe.poo.banco.negocio.ContaAbstrata;
import br.ufrpe.poo.banco.negocio.ContaEspecial;
import br.ufrpe.poo.banco.negocio.ContaImposto;
import br.ufrpe.poo.banco.negocio.Poupanca;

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
			arquivoTeste.delete();
		}
	}

	@Test
	public void construtor_criaArquivoQuandoNaoExiste() throws Exception {
		File novoArquivo = new File(arquivoTeste.getParentFile(), "novo_arquivo_inexistente.txt");
		if (novoArquivo.exists()) {
			novoArquivo.delete();
		}
		novoArquivo.deleteOnExit();

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(novoArquivo);
		assertTrue(novoArquivo.exists());
	}

	@Test
	public void construtor_arquivoJaExiste() throws Exception {
		assertTrue(arquivoTeste.exists());
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		assertNotNull(repo);
	}

	@Test(expected = RepositorioException.class)
	public void construtor_diretorioInvalido_lancaRepositorioException() throws Exception {
		java.io.PrintStream originalErr = System.err;
		java.io.ByteArrayOutputStream errBaos = new java.io.ByteArrayOutputStream();
		try {
			System.setErr(new java.io.PrintStream(errBaos));
			File arquivoInvalido = new File("/caminho/impossivel/de/criar/contas.txt");
			try {
				new RepositorioContasArquivoTxt(arquivoInvalido);
			} finally {
				assertTrue("Deveria imprimir stack trace", errBaos.toString().length() > 0);
			}
		} finally {
			System.setErr(originalErr);
		}
	}

	@Test(expected = Exception.class)
	public void lerArquivo_arquivoInexistente_revelaBugFinallyScannerNull() throws Exception {
		File f = new File(arquivoTeste.getParentFile(), "arquivo_deletado_antes_de_ler.txt");
		f.createNewFile();
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(f);
		f.delete();
		java.lang.reflect.Method m = RepositorioContasArquivoTxt.class.getDeclaredMethod("lerArquivo");
		m.setAccessible(true);
		m.invoke(repo);
	}

	@Test
	public void lerArquivo_leituraContasSimplesComSucesso() throws Exception {
		FileWriter fw = new FileWriter(arquivoTeste);
		fw.write("0 100 500.0\n");
		fw.write("1 101 600.0\n");
		fw.write("2 102 700.0\n");
		fw.close();

		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		ContaAbstrata c0 = repo.procurar("100");
		assertTrue(c0 instanceof Conta);
		assertEquals("100", c0.getNumero());
		assertEquals(500.0, c0.getSaldo(), 0.001);

		ContaAbstrata c1 = repo.procurar("101");
		assertTrue(c1 instanceof Poupanca);
		assertEquals("101", c1.getNumero());
		assertEquals(600.0, c1.getSaldo(), 0.001);

		ContaAbstrata c2 = repo.procurar("102");
		assertTrue(c2 instanceof ContaImposto);
		assertEquals("102", c2.getNumero());
		assertEquals(700.0, c2.getSaldo(), 0.001);
	}

	@Test(expected = RepositorioException.class)
	public void lerArquivo_tipoInvalido_lancaRepositorioException() throws Exception {
		FileWriter fw = new FileWriter(arquivoTeste);
		fw.write("9 999 500.0\n");
		fw.close();

		new RepositorioContasArquivoTxt(arquivoTeste);
	}

	@Test(expected = Exception.class)
	public void lerArquivo_contaEspecialComBonus_revelaBugDeFormato() throws Exception {
		FileWriter fw = new FileWriter(arquivoTeste);
		fw.write("3 103 800.0 50.0\n");
		fw.write("0 104 100.0\n");
		fw.close();

		new RepositorioContasArquivoTxt(arquivoTeste);
	}

	@Test
	public void inserir_todosOsTiposDeConta_persisteNoArquivoEArray() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);

		Conta c0 = new Conta("200", 100);
		Poupanca c1 = new Poupanca("201", 200);
		ContaImposto c2 = new ContaImposto("202", 300);
		ContaEspecial c3 = new ContaEspecial("203", 400);

		assertTrue(repo.inserir(c0));
		assertTrue(repo.inserir(c1));
		assertTrue(repo.inserir(c2));
		assertTrue(repo.inserir(c3));

		assertFalse(repo.inserir(c0));
		assertTrue(repo.existe("200"));
		assertTrue(repo.existe("201"));
		assertTrue(repo.existe("202"));
		assertTrue(repo.existe("203"));
		assertFalse(repo.existe("99999"));

		String conteudo = java.nio.file.Files.readString(arquivoTeste.toPath());
		assertTrue(conteudo.contains("0 200 100.0"));
		assertTrue(conteudo.contains("1 201 200.0"));
		assertTrue(conteudo.contains("2 202 300.0"));
		assertTrue(conteudo.contains("3 203 400.0 0.0"));
		assertTrue(conteudo.endsWith("\n"));
	}

	@Test(expected = RepositorioException.class)
	public void inserir_tipoDeContaCustomNaoSuportado_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		ContaAbstrata contaCustom = new ContaAbstrata("888", 100) {
			private static final long serialVersionUID = 1L;
			@Override
			public void debitar(double valor) throws SaldoInsuficienteException {
			}
		};
		repo.inserir(contaCustom);
	}

	@Test(expected = Exception.class)
	public void concatenarEmArquivo_erroIo_revelaBugFinallyFileWriterNull() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		arquivoTeste.setReadOnly();
		try {
			repo.inserir(new Conta("991", 100));
		} finally {
			arquivoTeste.setWritable(true);
		}
	}

	@Test(expected = Exception.class)
	public void gravarArquivo_erroIo_revelaBugFinallyFileWriterNull() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("992", 100));
		arquivoTeste.setReadOnly();
		try {
			repo.remover("992");
		} finally {
			arquivoTeste.setWritable(true);
		}
	}

	@Test(expected = RepositorioException.class)
	public void gravarArquivo_tipoDeContaCustomNoArray_lancaRepositorioException() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		java.lang.reflect.Field fContas = RepositorioContasArquivoTxt.class.getDeclaredField("contas");
		fContas.setAccessible(true);
		RepositorioContasArray arr = (RepositorioContasArray) fContas.get(repo);
		arr.inserir(new ContaAbstrata("777", 100) {
			private static final long serialVersionUID = 1L;
			@Override
			public void debitar(double valor) throws SaldoInsuficienteException {
			}
		});

		java.lang.reflect.Method m = RepositorioContasArquivoTxt.class.getDeclaredMethod("gravarArquivo");
		m.setAccessible(true);
		try {
			m.invoke(repo);
		} catch (java.lang.reflect.InvocationTargetException e) {
			if (e.getCause() instanceof RepositorioException) {
				throw (RepositorioException) e.getCause();
			}
			throw e;
		}
	}

	@Test
	public void remover_contaExistente_removeEGravaArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("301", 100));
		repo.inserir(new Poupanca("302", 200));

		assertTrue(repo.remover("301"));
		assertFalse(repo.existe("301"));
		assertFalse(repo.remover("301"));

		RepositorioContasArquivoTxt repoRecarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertFalse(repoRecarregado.existe("301"));
		assertTrue(repoRecarregado.existe("302"));
	}

	@Test
	public void atualizar_contaExistente_atualizaEGravaArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("401", 100);
		repo.inserir(c);

		c.creditar(50);
		assertTrue(repo.atualizar(c));

		Conta contaInexistente = new Conta("999", 50);
		assertFalse(repo.atualizar(contaInexistente));

		RepositorioContasArquivoTxt repoRecarregado = new RepositorioContasArquivoTxt(arquivoTeste);
		assertEquals(150.0, repoRecarregado.procurar("401").getSaldo(), 0.001);
	}

	@Test
	public void atualizar_todosOsTiposDeConta_atualizaArquivo() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		Conta c = new Conta("401", 100);
		Poupanca p = new Poupanca("402", 200);
		ContaImposto ci = new ContaImposto("403", 300);
		ContaEspecial ce = new ContaEspecial("404", 400);

		repo.inserir(c);
		repo.inserir(p);
		repo.inserir(ci);
		repo.inserir(ce);

		c.creditar(10);
		p.creditar(20);
		ci.creditar(30);
		ce.creditar(40);

		assertTrue(repo.atualizar(c));
		assertTrue(repo.atualizar(p));
		assertTrue(repo.atualizar(ci));
		assertTrue(repo.atualizar(ce));

		String conteudo = java.nio.file.Files.readString(arquivoTeste.toPath());
		assertTrue(conteudo.contains("0 401 110.0"));
		assertTrue(conteudo.contains("0 402 220.0"));
		assertTrue(conteudo.contains("2 403 330.0"));
		assertTrue(conteudo.contains("0 404 440.0"));
		assertTrue(conteudo.endsWith("\n"));
	}

	@Test
	public void procurar_contaExistenteEInexistente() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("501", 100));

		assertNotNull(repo.procurar("501"));
		assertNull(repo.procurar("Inexistente"));
	}

	@Test
	public void getIterator_iteraSobreTodasAsContas() throws Exception {
		RepositorioContasArquivoTxt repo = new RepositorioContasArquivoTxt(arquivoTeste);
		repo.inserir(new Conta("601", 100));
		repo.inserir(new Conta("602", 200));

		IteratorContaAbstrata it = repo.getIterator();
		assertNotNull(it);
		assertTrue(it.hasNext());
		assertEquals("601", it.next().getNumero());
		assertTrue(it.hasNext());
		assertEquals("602", it.next().getNumero());
		assertFalse(it.hasNext());
	}
}

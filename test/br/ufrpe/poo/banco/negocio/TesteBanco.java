package br.ufrpe.poo.banco.negocio;

import static org.junit.Assert.assertEquals;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import br.ufrpe.poo.banco.exceptions.ClienteJaCadastradoException;
import br.ufrpe.poo.banco.exceptions.ClienteJaPossuiContaException;
import br.ufrpe.poo.banco.exceptions.ClienteNaoCadastradoException;
import br.ufrpe.poo.banco.exceptions.ClienteNaoPossuiContaException;
import br.ufrpe.poo.banco.exceptions.ContaJaAssociadaException;
import br.ufrpe.poo.banco.exceptions.ContaJaCadastradaException;
import br.ufrpe.poo.banco.exceptions.ContaNaoEncontradaException;
import br.ufrpe.poo.banco.exceptions.InicializacaoSistemaException;
import br.ufrpe.poo.banco.exceptions.RepositorioException;
import br.ufrpe.poo.banco.exceptions.SaldoInsuficienteException;
import br.ufrpe.poo.banco.exceptions.ValorInvalidoException;

public class TesteBanco {

	private static Banco banco;

	@Before
	public void apagarArquivos() throws IOException, RepositorioException,
			InicializacaoSistemaException {
		
		BufferedWriter bw = new BufferedWriter(new FileWriter("clientes.dat"));
		bw.close();
		bw = new BufferedWriter(new FileWriter("contas.dat"));
		bw.close();
		
		Banco.instance = null;
		banco = Banco.getInstance();
	}

	/**
	 * Verifica o cadastramento de uma nova conta.
	 * 
	 */
	@Test
	public void contaCadastradaPersistidaCorretamente() throws RepositorioException,
			ContaJaCadastradaException {

		ContaAbstrata conta1 = new Conta("1", 100);
		banco.cadastrar(conta1);
		ContaAbstrata conta2 = banco.procurarConta("1");
		assertEquals(conta1.getNumero(), conta2.getNumero());
		assertEquals(conta1.getSaldo(), conta2.getSaldo(), 0);
	}

	/**
	 * Verifica que nao e permitido cadastrar duas contas com o mesmo numero.
	 * 
	 */
	@Test(expected = ContaJaCadastradaException.class)
	public void tentativaCadastrarContaJaExistente() throws RepositorioException,
			ContaJaCadastradaException {

		Conta c1 = new Conta("1", 200);
		Conta c2 = new Conta("1", 300);
		banco.cadastrar(c1);
		banco.cadastrar(c2);
	}

	/**
	 * Verifica se o credito esta sendo executado corretamente em uma conta
	 * corrente.
	 * 
	 */
	@Test
	public void testeCreditarSaldoSuficiente() throws RepositorioException,
			ContaJaCadastradaException, ValorInvalidoException {

		ContaAbstrata conta = new Conta("1", 100);
		banco.cadastrar(conta);
		banco.creditar(conta, 100);
		conta = banco.procurarConta("1");
		assertEquals(200, conta.getSaldo(), 0);
	}

	/**
	 * Verifica que a operacao de debito em conta corrente esta acontecendo
	 * corretamente.
	 * 
	 */
	@Test
	public void testeDebitarSaldoSuficiente() throws RepositorioException,
			SaldoInsuficienteException, 
			ContaJaCadastradaException, ValorInvalidoException {

		ContaAbstrata conta = new Conta("1", 50);
		banco.cadastrar(conta);
		banco.debitar(conta, 50);
		conta = banco.procurarConta("1");
		assertEquals(0, conta.getSaldo(), 0);
	}

	/**
	 * Verifica que a transferencia entre contas correntes e realizada com
	 * sucesso.
	 * 
	 */
	@Test
	public void transferirEntreContasCorrentesSaldoSuficiente() throws RepositorioException,
			SaldoInsuficienteException, ContaJaCadastradaException, ValorInvalidoException {

		ContaAbstrata conta1 = new Conta("1", 100);
		ContaAbstrata conta2 = new Conta("2", 200);
		banco.cadastrar(conta1);
		banco.cadastrar(conta2);
		banco.transferir(conta1, conta2, 50);
		conta1 = banco.procurarConta("1");
		conta2 = banco.procurarConta("2");
		assertEquals(50, conta1.getSaldo(), 0);
		assertEquals(250, conta2.getSaldo(), 0);
	}

	/**
	 * Verifica que render juros de uma conta poupanca funciona corretamente
	 * 
	 */
	@Test
	public void renderJurosContaPoupanca() throws RepositorioException,
	ContaJaCadastradaException {

		Poupanca poupanca = new Poupanca("20", 100);
		banco.cadastrar(poupanca);
		double saldoSemJuros = poupanca.getSaldo();
		double saldoComJuros = saldoSemJuros + (saldoSemJuros * 0.008);
		poupanca.renderJuros(0.008);
		assertEquals(saldoComJuros, poupanca.getSaldo(), 0);
	}

	@Test(expected = ContaNaoEncontradaException.class)
	public void associarConta_contaInexistente_lancaContaNaoEncontradaException()
			throws Exception {
		Cliente c = new Cliente("Ana", "111");
		banco.cadastrarCliente(c);
		banco.associarConta("111", "9999");
	}

	@Test(expected = ClienteNaoCadastradoException.class)
	public void associarConta_clienteInexistente_lancaClienteNaoCadastradoException()
			throws Exception {
		Conta conta = new Conta("500", 100);
		banco.cadastrar(conta);
		banco.associarConta("999999", "500");
	}

	@Test(expected = ContaJaAssociadaException.class)
	public void associarConta_contaJaAssociadaAOutroCliente_lancaContaJaAssociadaException()
			throws Exception {
		Conta conta = new Conta("501", 100);
		banco.cadastrar(conta);

		Cliente c1 = new Cliente("Ana", "111");
		Cliente c2 = new Cliente("Bia", "222");
		banco.cadastrarCliente(c1);
		banco.cadastrarCliente(c2);

		banco.associarConta("111", "501");
		// Tentar associar mesma conta ao cliente 222
		banco.associarConta("222", "501");
	}

	@Test
	public void associarConta_dadosValidos_sucesso() throws Exception {
		Conta conta = new Conta("502", 100);
		banco.cadastrar(conta);

		Cliente c = new Cliente("Ana", "111");
		banco.cadastrarCliente(c);

		banco.associarConta("111", "502");
		Cliente retornado = banco.procurarCliente("111");
		assertEquals(1, retornado.getContas().size());
		assertEquals("502", retornado.consultarNumeroConta(0));
	}

	@Test(expected = ClienteNaoCadastradoException.class)
	public void removerCliente_clienteInexistente_lancaClienteNaoCadastradoException()
			throws Exception {
		banco.removerCliente("inexistente");
	}

	@Test
	public void removerCliente_clienteSemContas_removeComSucesso() throws Exception {
		Cliente c = new Cliente("Carlos", "333");
		banco.cadastrarCliente(c);

		banco.removerCliente("333");

		assertEquals(null, banco.procurarCliente("333"));
	}

	/**
	 * FALHA ESPERADA (bug): removerCliente itera sobre c.getContas() com for-each
	 * enquanto removerConta remove da mesma lista, causando ConcurrentModificationException.
	 */
	@Ignore("Bug conhecido: ver Issue 8 no GitHub (ConcurrentModificationException em removerCliente)")
	@Test
	public void removerCliente_clienteComContas_removeClienteEContasComSucesso() throws Exception {
		Cliente c = new Cliente("Joao", "444");
		banco.cadastrarCliente(c);
		Conta conta = new Conta("701", 100);
		banco.cadastrar(conta);
		banco.associarConta("444", "701");

		banco.removerCliente("444");

		assertEquals(null, banco.procurarCliente("444"));
		assertEquals(null, banco.procurarConta("701"));
	}

}


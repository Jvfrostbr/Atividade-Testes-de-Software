package br.ufrpe.poo.banco.negocio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Ignore;
import org.junit.Test;

import br.ufrpe.poo.banco.dados.IRepositorioClientes;
import br.ufrpe.poo.banco.dados.IRepositorioContas;
import br.ufrpe.poo.banco.exceptions.AtualizacaoNaoRealizadaException;
import br.ufrpe.poo.banco.exceptions.ClienteJaCadastradoException;
import br.ufrpe.poo.banco.exceptions.ClienteNaoCadastradoException;
import br.ufrpe.poo.banco.exceptions.ClienteNaoPossuiContaException;
import br.ufrpe.poo.banco.exceptions.ContaJaCadastradaException;
import br.ufrpe.poo.banco.exceptions.ContaNaoEncontradaException;
import br.ufrpe.poo.banco.exceptions.RenderBonusContaEspecialException;
import br.ufrpe.poo.banco.exceptions.RenderJurosPoupancaException;
import br.ufrpe.poo.banco.exceptions.RepositorioException;
import br.ufrpe.poo.banco.exceptions.SaldoInsuficienteException;
import br.ufrpe.poo.banco.exceptions.ValorInvalidoException;

/**
 * Testa a classe Banco independente da implementa��o dos repositorios.
 * 
 * @author sidneynogueira
 * 
 */
public class TesteBancoUnidade {

	public static Banco getBancoMock() {
		IRepositorioContas contasMock = mock(IRepositorioContas.class);
		Banco bancoMock = new Banco(null, contasMock);
		return bancoMock;
	}

	public static Banco getBancoMockCompleto() {
		IRepositorioClientes clientesMock = mock(IRepositorioClientes.class);
		IRepositorioContas contasMock = mock(IRepositorioContas.class);
		return new Banco(clientesMock, contasMock);
	}

	@Test
	public void cadastrarNovaConta() throws RepositorioException {

		Banco banco = getBancoMock();
		ContaAbstrata conta1 = new Conta("1", 0);
		when(banco.contas.inserir(conta1)).thenReturn(true);//conta não existe no repositório

		try {
			banco.cadastrar(conta1);
		} catch (RepositorioException | ContaJaCadastradaException e) {
			fail("Excecao levantada quando nao deveria");
		}
		
	}

	@Test(expected = ContaJaCadastradaException.class)
	public void cadastrarContaExiste()
			throws RepositorioException, ContaJaCadastradaException {

		Banco banco = getBancoMock();
		ContaAbstrata conta = new Conta("1", 0);
		when(banco.contas.inserir(conta)).thenReturn(false);//conta existe no repositório

		banco.cadastrar(conta);
	}

	@Test(expected = RenderBonusContaEspecialException.class)
	public void renderBonusContaNaoEspecial() throws RepositorioException, 
			ContaNaoEncontradaException, RenderBonusContaEspecialException {
		Banco banco = getBancoMock();
		ContaAbstrata conta = new Conta("1", 0);
		//esse teste so precisa que exista o repositório
		//nao precisa emular o comportamento do repositorio
		banco.renderBonus(conta);
	}
	
	@Test(expected = ContaNaoEncontradaException.class)
	public void renderBonusContaEspecialNaoCadastrada() throws RepositorioException, 
			ContaNaoEncontradaException, RenderBonusContaEspecialException {
		Banco banco = getBancoMock();
		ContaAbstrata conta = new ContaEspecial("1", 0);
		when(banco.contas.existe(conta.getNumero())).thenReturn(false);//conta não existe		
		banco.renderBonus(conta);
	}
	
	@Test
	public void renderBonusContaEspecialSucesso() throws RepositorioException,
			ContaNaoEncontradaException, RenderBonusContaEspecialException {
		Banco banco = getBancoMock();
		ContaAbstrata conta = new ContaEspecial("1", 100);
		when(banco.contas.existe(conta.getNumero())).thenReturn(true);//conta existe		
		conta.creditar(100);
		banco.renderBonus(conta);	
		assertEquals(201, conta.getSaldo(),0);
	}

	// ---------------------------------------------------------------
	// Banco.removerConta(Cliente, String) - testes unitarios com Mockito
	// ---------------------------------------------------------------

	//@Test
	public void removerConta_clienteNaoCadastrado_lancaExcecaoENaoMexeNasContas() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111");
		when(banco.clientes.procurar("111")).thenReturn(null);

		// Act + Assert
		try {
			banco.removerConta(cliente, "123");
			fail("Deveria lancar ClienteNaoCadastradoException");
		} catch (ClienteNaoCadastradoException e) {
			verify(banco.contas, never()).remover(any(String.class));
			verify(banco.clientes, never()).atualizar(any(Cliente.class));
		}
	}

	@Test
	public void removerConta_contaNaoEncontrada_lancaExcecaoENaoAtualizaCliente() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111");
		when(banco.clientes.procurar("111")).thenReturn(cliente);
		when(banco.contas.procurar("123")).thenReturn(null);

		// Act + Assert
		try {
			banco.removerConta(cliente, "123");
			fail("Deveria lancar ContaNaoEncontradaException");
		} catch (ContaNaoEncontradaException e) {
			verify(banco.contas, never()).remover(any(String.class));
			verify(banco.clientes, never()).atualizar(any(Cliente.class));
		}
	}

	@Test
	public void removerConta_repositorioNaoRemove_lancaExcecaoENaoAtualizaCliente() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111");
		cliente.adicionarConta("123");
		when(banco.clientes.procurar("111")).thenReturn(cliente);
		when(banco.contas.procurar("123")).thenReturn(new Conta("123", 100));
		when(banco.contas.remover("123")).thenReturn(false);

		// Act + Assert
		try {
			banco.removerConta(cliente, "123");
			fail("Deveria lancar ContaNaoEncontradaException");
		} catch (ContaNaoEncontradaException e) {
			verify(banco.clientes, never()).atualizar(any(Cliente.class));
			assertEquals(0, cliente.procurarConta("123"));
		}
	}

	/**
	 * FALHA ESPERADA (bug): Banco.removerConta remove a conta do repositorio antes
	 * de verificar se o cliente a possui. Se o cliente nao possui a conta, a excecao
	 * e lancada, mas a conta ja foi apagada do repositorio (estado inconsistente).
	 */
	@Ignore("Bug conhecido: ver Issue 1 no GitHub (remove do repositorio antes de validar no cliente)")
	@Test
	public void removerConta_clienteNaoPossuiConta_naoRemoveContaDoRepositorio() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111"); // sem a conta 123
		when(banco.clientes.procurar("111")).thenReturn(cliente);
		when(banco.contas.procurar("123")).thenReturn(new Conta("123", 100));
		when(banco.contas.remover("123")).thenReturn(true);

		// Act + Assert
		try {
			banco.removerConta(cliente, "123");
			fail("Deveria lancar ClienteNaoPossuiContaException");
		} catch (ClienteNaoPossuiContaException e) {
			verify(banco.contas, never()).remover("123");
			verify(banco.clientes, never()).atualizar(any(Cliente.class));
		}
	}

	@Test
	public void removerConta_dadosValidos_atualizaClienteERemoveContaDoCliente() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111");
		cliente.adicionarConta("123");
		when(banco.clientes.procurar("111")).thenReturn(cliente);
		when(banco.contas.procurar("123")).thenReturn(new Conta("123", 100));
		when(banco.contas.remover("123")).thenReturn(true);
		when(banco.clientes.atualizar(cliente)).thenReturn(true);

		// Act
		banco.removerConta(cliente, "123");

		// Assert
		assertEquals(-1, cliente.procurarConta("123"));
		verify(banco.clientes, times(1)).atualizar(cliente);
	}

	/**
	 * FALHA ESPERADA (bug): Banco.removerConta chama contas.remover(numeroConta) duas
	 * vezes (linhas 155 e 159). O correto e remover uma unica vez.
	 */
	@Ignore("Bug conhecido: ver Issue 1 no GitHub (chamada duplicada em removerConta)")
	@Test
	public void removerConta_dadosValidos_removeContaDoRepositorioUmaUnicaVez() throws Exception {
		// Arrange
		Banco banco = getBancoMockCompleto();
		Cliente cliente = new Cliente("Joao", "111");
		cliente.adicionarConta("123");
		when(banco.clientes.procurar("111")).thenReturn(cliente);
		when(banco.contas.procurar("123")).thenReturn(new Conta("123", 100));
		when(banco.contas.remover("123")).thenReturn(true);

		// Act
		banco.removerConta(cliente, "123");

		// Assert
		verify(banco.contas, times(1)).remover("123");
	}

	@Test(expected = ClienteJaCadastradoException.class)
	public void cadastrarCliente_clienteJaExiste_lancaClienteJaCadastradoException()
			throws RepositorioException, ClienteJaCadastradoException {
		Banco banco = getBancoMockCompleto();
		Cliente c = new Cliente("Ana", "222");
		when(banco.clientes.inserir(c)).thenReturn(false);
		banco.cadastrarCliente(c);
	}

	@Test
	public void cadastrarCliente_clienteNovo_sucesso()
			throws RepositorioException, ClienteJaCadastradoException {
		Banco banco = getBancoMockCompleto();
		Cliente c = new Cliente("Ana", "222");
		when(banco.clientes.inserir(c)).thenReturn(true);
		banco.cadastrarCliente(c);
	}

	@Test(expected = AtualizacaoNaoRealizadaException.class)
	public void atualizarCliente_falhaNoRepositorio_lancaAtualizacaoNaoRealizadaException()
			throws RepositorioException, AtualizacaoNaoRealizadaException {
		Banco banco = getBancoMockCompleto();
		Cliente c = new Cliente("Ana", "222");
		when(banco.clientes.atualizar(c)).thenReturn(false);
		banco.atualizarCliente(c);
	}

	@Test
	public void atualizarCliente_sucesso_atualizaSemExcecao()
			throws RepositorioException, AtualizacaoNaoRealizadaException {
		Banco banco = getBancoMockCompleto();
		Cliente c = new Cliente("Ana", "222");
		when(banco.clientes.atualizar(c)).thenReturn(true);
		banco.atualizarCliente(c);
	}

	@Test(expected = ValorInvalidoException.class)
	public void debitar_valorNegativo_lancaValorInvalidoException()
			throws RepositorioException, SaldoInsuficienteException, ValorInvalidoException {
		Banco banco = getBancoMockCompleto();
		Conta conta = new Conta("1", 100);
		banco.debitar(conta, -10);
	}

	@Test(expected = ValorInvalidoException.class)
	public void creditar_valorNegativo_lancaValorInvalidoException()
			throws RepositorioException, ValorInvalidoException {
		Banco banco = getBancoMockCompleto();
		Conta conta = new Conta("1", 100);
		banco.creditar(conta, -10);
	}

	@Test(expected = RenderJurosPoupancaException.class)
	public void renderJuros_contaNaoPoupanca_lancaRenderJurosPoupancaException()
			throws RenderJurosPoupancaException, ContaNaoEncontradaException, RepositorioException {
		Banco banco = getBancoMockCompleto();
		Conta conta = new Conta("1", 100);
		banco.renderJuros(conta);
	}

	@Test(expected = ContaNaoEncontradaException.class)
	public void renderJuros_poupancaInexistente_lancaContaNaoEncontradaException()
			throws RenderJurosPoupancaException, ContaNaoEncontradaException, RepositorioException {
		Banco banco = getBancoMockCompleto();
		Poupanca p = new Poupanca("1", 100);
		when(banco.contas.existe("1")).thenReturn(false);
		banco.renderJuros(p);
	}

	@Test
	public void renderJuros_poupancaExistente_aplicaJurosComSucesso()
			throws RenderJurosPoupancaException, ContaNaoEncontradaException, RepositorioException {
		Banco banco = getBancoMockCompleto();
		Poupanca p = new Poupanca("1", 100);
		when(banco.contas.existe("1")).thenReturn(true);
		when(banco.contas.atualizar(p)).thenReturn(true);
		banco.renderJuros(p);
		assertEquals(150.0, p.getSaldo(), 0.001);
	}
}
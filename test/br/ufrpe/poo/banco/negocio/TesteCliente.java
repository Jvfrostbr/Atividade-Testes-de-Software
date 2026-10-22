package br.ufrpe.poo.banco.negocio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import org.junit.Ignore;
import org.junit.Test;

import br.ufrpe.poo.banco.exceptions.ClienteJaPossuiContaException;
import br.ufrpe.poo.banco.exceptions.ClienteNaoPossuiContaException;

/**
 * Classe de teste respons�vel por testar as condi��es dos m�todos
 * adicionarConta e removerConta da classe Cliente.
 * 
 * @author Aluno
 * 
 */
public class TesteCliente {

	/**
	 * Testa a inser��o de uma nova conta vinculada ao cliente
	 * 
	 * @throws ClienteJaPossuiContaException
	 */
	@Test
	public void adicionaContasSucesso() throws ClienteJaPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.adicionarConta("2");
		c1.adicionarConta("1");
		assertEquals(c1.getContas().size(),2,0);
		assertEquals(c1.procurarConta("2"), 0);
		assertEquals(c1.procurarConta("1"), 1);
	}

	/**
	 * Testa a condi��o da tentativa de adicionar uma conta j� existente � lista de
	 * contas do cliente
	 * 
	 * @throws ClienteJaPossuiContaException
	 */
	@Test(expected = ClienteJaPossuiContaException.class)
	public void adicionarContaJaExistente() throws ClienteJaPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.adicionarConta("1"); 
		c1.adicionarConta("2"); 
		c1.adicionarConta("3"); 
		c1.adicionarConta("4"); 
		c1.adicionarConta("3"); // tentativa de adicionar a mesma conta
	}

	/**
	 * Teste a remo��o de uma conta da lista de contas do cliente
	 * 
	 * @throws ClienteJaPossuiContaException
	 * @throws ClienteNaoPossuiContaException
	 */
	@Test
	public void removerContaCliente() throws ClienteJaPossuiContaException, ClienteNaoPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.adicionarConta("1"); 
		c1.adicionarConta("2"); 
		c1.removerConta("2"); 
		c1.removerConta("1"); 
		assertEquals(c1.procurarConta("1"), -1);
		assertEquals(c1.procurarConta("2"), -1);
	}

	/**
	 * Testa a remo��o de uma determinada conta que n�o est� vinculada ao cliente
	 * 
	 * @throws ClienteNaoPossuiContaException
	 */
	@Test(expected = ClienteNaoPossuiContaException.class)
	public void removerContaClienteSemContaTest() throws ClienteNaoPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.removerConta("1"); 
	}

	/**
	 * FALHA ESPERADA (bug): removerTodasAsContas atribui null a lista em vez de
	 * esvaziar. O correto e a lista ficar vazia e continuar utilizavel.
	 */
	@Ignore("Bug conhecido: ver Issue 2 no GitHub (removerTodasAsContas atribui null)")
	@Test
	public void removerTodasAsContas_deixaListaVaziaEUtilizavel() throws ClienteJaPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.adicionarConta("10");
		c1.adicionarConta("20");

		c1.removerTodasAsContas();

		assertNotNull(c1.getContas());
		assertEquals(0, c1.getContas().size());
		c1.adicionarConta("30");
		assertEquals(1, c1.getContas().size());
	}

	@Test
	public void consultarNumeroConta_retornaContaPorIndice() throws ClienteJaPossuiContaException {
		Cliente c1 = new Cliente("nome", "123");
		c1.adicionarConta("10");
		c1.adicionarConta("20");
		assertEquals("10", c1.consultarNumeroConta(0));
		assertEquals("20", c1.consultarNumeroConta(1));
	}

	@Test
	public void setNomeESetCpf_alteramDadosCorretamente() {
		Cliente c1 = new Cliente("Carlos", "111");
		c1.setNome("Maria");
		c1.setCpf("222");
		assertEquals("Maria", c1.getNome());
		assertEquals("222", c1.getCpf());
	}

	@Test
	public void equals_mesmoCpf_retornaTrue() {
		Cliente c1 = new Cliente("Carlos", "111");
		Cliente c2 = new Cliente("Outro Nome", "111");
		assertEquals(true, c1.equals(c2));
	}

	@Test
	public void equals_cpfsDiferentes_retornaFalse() {
		Cliente c1 = new Cliente("Carlos", "111");
		Cliente c2 = new Cliente("Carlos", "222");
		assertEquals(false, c1.equals(c2));
	}

	@Test
	public void equals_objetoNaoCliente_retornaFalse() {
		Cliente c1 = new Cliente("Carlos", "111");
		assertEquals(false, c1.equals("111"));
		assertEquals(false, c1.equals(null));
	}

	@Test
	public void toString_retornaStringFormatadaComDados() {
		Cliente c1 = new Cliente("Carlos", "111");
		String str = c1.toString();
		assertEquals(true, str.contains("Carlos"));
		assertEquals(true, str.contains("111"));
	}

}

package br.ufrpe.poo.banco.negocio;

import static org.junit.Assert.assertEquals;

import org.junit.Ignore;
import org.junit.Test;

import br.ufrpe.poo.banco.exceptions.SaldoInsuficienteException;

public class TesteContaImposto {
	/**
	 * Testa se os parametros do construtor sao passados corretamente
	 */
	@Test
	public void construtorInicializaCorretamente() {
		ContaImposto c = new ContaImposto("1",100);
		assertEquals("Numero incorreto", "1", c.getNumero());
		assertEquals("Saldo incorreto", 100,  c.getSaldo(), 0);
	}

	/**
	 * Testa debito com valor menor que o saldo
	 * @throws SaldoInsuficienteException
	 */
	@Test
	public void debitarConsideraImposto() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("2",1000);
		c.debitar(100);
		assertEquals(899.62,c.getSaldo(),0.0001);
	}

	@Test(expected = SaldoInsuficienteException.class)
	public void debitar_saldoMenorQueValor_lancaSaldoInsuficienteException() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("3", 50);
		c.debitar(100);
	}

	/**
	 * FALHA ESPERADA (bug): ContaImposto.debitar so compara saldo com o valor, sem
	 * somar o imposto (CPMF). Com saldo 100 e debito 100 o total cobrado e 100,38,
	 * entao deveria lancar SaldoInsuficienteException em vez de deixar saldo negativo.
	 */
	@Ignore("Bug conhecido: ver Issue 3 no GitHub (CPMF nao validado antes do debito)")
	@Test(expected = SaldoInsuficienteException.class)
	public void debitar_saldoCobreValorMasNaoOImposto_lancaSaldoInsuficienteException()
			throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("4", 100);
		c.debitar(100);
	}

	/**
	 * FALHA ESPERADA (mesmo bug): o saldo nunca deve ficar negativo por causa de um debito.
	 */
	@Ignore("Bug conhecido: ver Issue 3 no GitHub (saldo fica negativo com CPMF)")
	@Test
	public void debitar_saldoCobreValorMasNaoOImposto_saldoNaoFicaNegativo() {
		ContaImposto c = new ContaImposto("5", 100);
		try {
			c.debitar(100);
		} catch (SaldoInsuficienteException e) {
			// comportamento correto: debito recusado
		}
		assertEquals(true, c.getSaldo() >= 0);
	}

	@Test
	public void debitar_saldoCobreValorEImposto_debitaTotal() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("6", 101);
		c.debitar(100);
		assertEquals(0.62, c.getSaldo(), 0.0001);
	}

	@Test
	public void debitar_valorZero_saldoPermaneceInalterado() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("7", 100);
		c.debitar(0);
		assertEquals(100.0, c.getSaldo(), 0.0001);
	}

	@Test
	public void debitar_saldoZeroValorZero_saldoPermaneceZero() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("8", 0);
		c.debitar(0);
		assertEquals(0.0, c.getSaldo(), 0.0001);
	}

}


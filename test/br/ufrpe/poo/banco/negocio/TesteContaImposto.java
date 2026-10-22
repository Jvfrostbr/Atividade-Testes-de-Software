package br.ufrpe.poo.banco.negocio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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

	/**
	 * Testa debito com saldo exatamente igual ao valor debitado (saldo - valor = 0, mas com CPMF fica negativo)
	 * Linha 26: if (this.getSaldo() < valor) -> falso quando saldo == valor
	 */
	@Test(expected = SaldoInsuficienteException.class)
	public void debitar_saldoMenorQueValor_lancaSaldoInsuficienteException() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("3", 50);
		c.debitar(100);
	}

	@Test
	public void debitar_saldoIgualAoValor_executaDebitoEImposto() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("4", 100);
		c.debitar(100);
		// saldo = 100 - (100 + 0.38) = -0.38
		assertEquals(-0.38, c.getSaldo(), 0.0001);
	}

	@Test
	public void debitar_valorZero_saldoPermaneceInalterado() throws SaldoInsuficienteException {
		ContaImposto c = new ContaImposto("5", 100);
		c.debitar(0);
		assertEquals(100.0, c.getSaldo(), 0.0001);
	}
		
}

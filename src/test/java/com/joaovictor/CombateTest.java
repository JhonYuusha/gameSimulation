package com.joaovictor;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class CombateTest {

    // ✅ Cenário: ataque físico com arma e habilidade ativa
    @Test
    public void testeAtaqueFisicoComArmaEHabilidadeAtiva() {
        Personagem atacante = createMock(Personagem.class);
        Personagem defensor = createMock(Personagem.class);
        Arma arma = createMock(Arma.class);
        Habilidade habilidade = createMock(Habilidade.class);
        Equipamento equipamento = createMock(Equipamento.class);

        // Configuração dos mocks
        expect(atacante.atacar()).andReturn(10).times(1);
        expect(arma.calcularDano()).andReturn(5).times(1);
        expect(habilidade.getNome()).andReturn("Golpe Duplo").times(1);
        expect(atacante.usarHabilidade("Golpe Duplo")).andReturn(true).times(1);
        expect(habilidade.efeito()).andReturn(7).times(1);
        expect(defensor.receberDano(22)).andReturn(22).times(1);
        expect(equipamento.reduzirDano(22)).andReturn(15).times(1);

        replay(atacante, defensor, arma, habilidade, equipamento);

        Combate combate = new Combate(atacante, defensor, arma, habilidade, equipamento);
        int resultado = combate.realizarAtaque();

        assertEquals(15, resultado);

        verify(atacante, defensor, arma, habilidade, equipamento);
    }

    // ✅ Cenário: ataque mágico sem arma (apenas habilidade)
    @Test
    public void testeAtaqueMagicoSemArma() {
        Personagem atacante = createMock(Personagem.class);
        Personagem defensor = createMock(Personagem.class);
        Habilidade habilidade = createMock(Habilidade.class);

        expect(atacante.atacar()).andReturn(0).times(1);
        expect(habilidade.getNome()).andReturn("Bola de Fogo").times(1);
        expect(atacante.usarHabilidade("Bola de Fogo")).andReturn(true).times(1);
        expect(habilidade.efeito()).andReturn(20).times(1);
        expect(defensor.receberDano(20)).andReturn(20).times(1);

        replay(atacante, defensor, habilidade);

        Combate combate = new Combate(atacante, defensor, null, habilidade, null);
        int resultado = combate.realizarAtaque();

        assertEquals(20, resultado);

        verify(atacante, defensor, habilidade);
    }

    // ✅ Cenário: equipamento reduz parcialmente o dano
    @Test
    public void testeDefesaReduzDanoParcial() {
        Personagem atacante = createMock(Personagem.class);
        Personagem defensor = createMock(Personagem.class);
        Arma arma = createMock(Arma.class);
        Equipamento equipamento = createMock(Equipamento.class);
        Habilidade habilidade = createMock(Habilidade.class);

        expect(atacante.atacar()).andReturn(8).times(1);
        expect(arma.calcularDano()).andReturn(4).times(1);
        expect(habilidade.getNome()).andReturn("Investida").times(1);
        expect(atacante.usarHabilidade("Investida")).andReturn(false).times(1); // habilidade falhou
        expect(defensor.receberDano(12)).andReturn(12).times(1);
        expect(equipamento.reduzirDano(12)).andReturn(6).times(1);

        replay(atacante, defensor, arma, habilidade, equipamento);

        Combate combate = new Combate(atacante, defensor, arma, habilidade, equipamento);
        int resultado = combate.realizarAtaque();

        assertEquals(6, resultado);

        verify(atacante, defensor, arma, habilidade, equipamento);
    }

    // ✅ Cenário: tentativa de usar habilidade sem mana → efeito() nunca deve ser chamado
    @Test
    public void testeUsarHabilidadeSemMana() {
        Personagem atacante = createMock(Personagem.class);
        Personagem defensor = createMock(Personagem.class);
        Habilidade habilidade = createMock(Habilidade.class);

        expect(atacante.atacar()).andReturn(5).times(1);
        expect(habilidade.getNome()).andReturn("Magia Negra").times(1);
        expect(atacante.usarHabilidade("Magia Negra")).andReturn(false).times(1);
        expect(defensor.receberDano(5)).andReturn(5).times(1);

        // Bloqueia qualquer chamada a efeito()
        expect(habilidade.efeito()).andThrow(new AssertionError("habilidade.efeito() não deveria ser chamado!")).anyTimes();

        replay(atacante, defensor, habilidade);

        Combate combate = new Combate(atacante, defensor, null, habilidade, null);
        int resultado = combate.realizarAtaque();

        assertEquals(5, resultado);

        verify(atacante, defensor, habilidade);
    }

    // ✅ Cenário extra: sem equipamento → nunca deve chamar reduzirDano()
    @Test
    public void testeSemEquipamentoNeverReducao() {
        Personagem atacante = createMock(Personagem.class);
        Personagem defensor = createMock(Personagem.class);
        Arma arma = createMock(Arma.class);
        Habilidade habilidade = createMock(Habilidade.class);

        expect(atacante.atacar()).andReturn(10).times(1);
        expect(arma.calcularDano()).andReturn(5).times(1);
        expect(habilidade.getNome()).andReturn("Chute Forte").times(1);
        expect(atacante.usarHabilidade("Chute Forte")).andReturn(true).times(1);
        expect(habilidade.efeito()).andReturn(5).times(1);
        expect(defensor.receberDano(20)).andReturn(20).times(1);

        // ⚠️ Não configuramos nada para reduzirDano(), pois não existe equipamento.

        replay(atacante, defensor, arma, habilidade);

        Combate combate = new Combate(atacante, defensor, arma, habilidade, null);
        int resultado = combate.realizarAtaque();

        assertEquals(20, resultado);

        verify(atacante, defensor, arma, habilidade);
    }
}

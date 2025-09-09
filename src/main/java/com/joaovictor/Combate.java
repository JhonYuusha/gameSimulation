package com.joaovictor;

public class Combate {
    private Personagem atacante;
    private Personagem defensor;
    private Arma arma;
    private Habilidade habilidade;
    private Equipamento equipamento;

    public Combate(Personagem atacante, Personagem defensor, Arma arma, Habilidade habilidade, Equipamento equipamento) {
        this.atacante = atacante;
        this.defensor = defensor;
        this.arma = arma;
        this.habilidade = habilidade;
        this.equipamento = equipamento;
    }

    public int realizarAtaque() {
        int danoBase = atacante.atacar();

        if (arma != null) {
            danoBase += arma.calcularDano();
        }

        if (habilidade != null && atacante.usarHabilidade(habilidade.getNome())) {
            danoBase += habilidade.efeito();
        }

        int danoFinal = defensor.receberDano(danoBase);

        if (equipamento != null) {
            danoFinal = equipamento.reduzirDano(danoFinal);
        }

        return danoFinal;
    }
};
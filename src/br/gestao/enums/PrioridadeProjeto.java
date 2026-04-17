package br.gestao.enums;

import java.awt.Color;

/**
 * N\u00edveis de prioridade de um projeto com cor associada.
 */
public enum PrioridadeProjeto {
    MUITO_BAIXA("Muito Baixa",  new Color(76, 175, 80)),   // verde
    BAIXA      ("Baixa",        new Color(139, 195, 74)),   // verde claro
    MEDIA      ("M\u00e9dia",   new Color(255, 193, 7)),    // amarelo
    ALTA       ("Alta",         new Color(255, 152, 0)),    // laranja
    MUITO_ALTA ("Muito Alta",   new Color(244, 67, 54));    // vermelho

    private final String descricao;
    private final Color cor;

    PrioridadeProjeto(String descricao, Color cor) {
        this.descricao = descricao;
        this.cor = cor;
    }

    public String getDescricao() { return descricao; }
    public Color getCor()        { return cor; }

    @Override
    public String toString() { return descricao; }
}

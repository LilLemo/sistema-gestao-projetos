package br.gestao.model;

/**
 * Registro de auditoria de uma acao realizada em um projeto.
 */
public class Auditoria {

    private String id;
    private String projetoId;
    private String projetoNome;
    private String acao;       // ex: "Status alterado", "Prioridade alterada", "Nota adicionada"
    private String detalhes;   // ex: "Planejado -> Em Andamento"
    private String autorNome;
    private String dataHora;

    public Auditoria() {}

    public Auditoria(String id, String projetoId, String projetoNome,
                     String acao, String detalhes, String autorNome, String dataHora) {
        this.id = id; this.projetoId = projetoId; this.projetoNome = projetoNome;
        this.acao = acao; this.detalhes = detalhes;
        this.autorNome = autorNome; this.dataHora = dataHora;
    }

    public String getId()          { return id; }
    public String getProjetoId()   { return projetoId; }
    public String getProjetoNome() { return projetoNome; }
    public String getAcao()        { return acao; }
    public String getDetalhes()    { return detalhes; }
    public String getAutorNome()   { return autorNome; }
    public String getDataHora()    { return dataHora; }

    public String serializar() {
        return String.join("|",
            id, projetoId,
            projetoNome.replace("|","[PIPE]"),
            acao.replace("|","[PIPE]"),
            detalhes.replace("|","[PIPE]").replace("\n","[NL]"),
            autorNome.replace("|","[PIPE]"),
            dataHora);
    }

    public static Auditoria desserializar(String linha) {
        String[] p = linha.split("\\|", 7);
        return new Auditoria(p[0], p[1],
            p[2].replace("[PIPE]","|"),
            p[3].replace("[PIPE]","|"),
            p[4].replace("[PIPE]","|").replace("[NL]","\n"),
            p[5].replace("[PIPE]","|"),
            p[6]);
    }

    @Override
    public String toString() {
        return "[" + dataHora + "] " + autorNome + " — " + acao + ": " + detalhes;
    }
}

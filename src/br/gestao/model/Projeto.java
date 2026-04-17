package br.gestao.model;

import br.gestao.enums.PrioridadeProjeto;
import br.gestao.enums.StatusProjeto;

/**
 * Representa um projeto gerenciado pelo sistema.
 * Campos adicionados: dataConclusao, solicitacaoPendente, solicitadoPorNome
 */
public class Projeto {

    private String id;
    private String nome;
    private String descricao;
    private String dataInicio;
    private String dataTerminoPrevista;
    private StatusProjeto status;
    private String idGerente;
    private PrioridadeProjeto prioridade;
    private String dataConclusao;        // preenchida ao concluir
    private boolean solicitacaoPendente; // colaborador pediu conclusao
    private String solicitadoPorNome;    // nome de quem solicitou

    public Projeto() {}

    public Projeto(String id, String nome, String descricao,
                   String dataInicio, String dataTerminoPrevista,
                   StatusProjeto status, String idGerente, PrioridadeProjeto prioridade) {
        this.id = id; this.nome = nome; this.descricao = descricao;
        this.dataInicio = dataInicio; this.dataTerminoPrevista = dataTerminoPrevista;
        this.status = status; this.idGerente = idGerente;
        this.prioridade = prioridade != null ? prioridade : PrioridadeProjeto.MEDIA;
        this.dataConclusao = "";
        this.solicitacaoPendente = false;
        this.solicitadoPorNome = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getDataInicio() { return dataInicio; }
    public void setDataInicio(String d) { this.dataInicio = d; }
    public String getDataTerminoPrevista() { return dataTerminoPrevista; }
    public void setDataTerminoPrevista(String d) { this.dataTerminoPrevista = d; }
    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }
    public String getIdGerente() { return idGerente; }
    public void setIdGerente(String idGerente) { this.idGerente = idGerente; }
    public PrioridadeProjeto getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadeProjeto prioridade) { this.prioridade = prioridade; }
    public String getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(String dataConclusao) { this.dataConclusao = dataConclusao != null ? dataConclusao : ""; }
    public boolean isSolicitacaoPendente() { return solicitacaoPendente; }
    public void setSolicitacaoPendente(boolean s) { this.solicitacaoPendente = s; }
    public String getSolicitadoPorNome() { return solicitadoPorNome; }
    public void setSolicitadoPorNome(String s) { this.solicitadoPorNome = s != null ? s : ""; }

    // formato: id|nome|descricao|dataInicio|dataTermino|status|idGerente|prioridade|dataConclusao|solicitacaoPendente|solicitadoPorNome
    public String serializar() {
        return String.join("|", id, nome, descricao, dataInicio, dataTerminoPrevista,
                status.name(), idGerente, prioridade.name(),
                dataConclusao.isEmpty() ? "-" : dataConclusao,
                String.valueOf(solicitacaoPendente),
                solicitadoPorNome.isEmpty() ? "-" : solicitadoPorNome.replace("|","[PIPE]"));
    }

    public static Projeto desserializar(String linha) {
        String[] p = linha.split("\\|");
        PrioridadeProjeto prio = (p.length >= 8) ? PrioridadeProjeto.valueOf(p[7]) : PrioridadeProjeto.MEDIA;
        Projeto proj = new Projeto(p[0], p[1], p[2], p[3], p[4], StatusProjeto.valueOf(p[5]), p[6], prio);
        if (p.length >= 9)  proj.dataConclusao      = p[8].equals("-") ? "" : p[8];
        if (p.length >= 10) proj.solicitacaoPendente = Boolean.parseBoolean(p[9]);
        if (p.length >= 11) proj.solicitadoPorNome   = p[10].equals("-") ? "" : p[10].replace("[PIPE]","|");
        return proj;
    }

    @Override
    public String toString() { return nome + " [" + status.getDescricao() + "]"; }
}

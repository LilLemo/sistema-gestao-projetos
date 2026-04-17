package br.gestao.model;

/**
 * Nota/comentario feito por um usuario em um projeto.
 * Suporta edicao com historico de quem editou e quando.
 */
public class Nota {

    private String id;
    private String projetoId;
    private String autorId;
    private String autorNome;
    private String texto;
    private String data;
    private boolean editada;
    private String editadaPorNome;
    private String dataEdicao;

    public Nota() {}

    public Nota(String id, String projetoId, String autorId, String autorNome,
                String texto, String data) {
        this.id = id; this.projetoId = projetoId;
        this.autorId = autorId; this.autorNome = autorNome;
        this.texto = texto; this.data = data;
        this.editada = false; this.editadaPorNome = ""; this.dataEdicao = "";
    }

    public String getId()          { return id; }
    public void setId(String id)   { this.id = id; }
    public String getProjetoId()   { return projetoId; }
    public void setProjetoId(String p) { this.projetoId = p; }
    public String getAutorId()     { return autorId; }
    public void setAutorId(String a) { this.autorId = a; }
    public String getAutorNome()   { return autorNome; }
    public void setAutorNome(String a) { this.autorNome = a; }
    public String getTexto()       { return texto; }
    public void setTexto(String t) { this.texto = t; }
    public String getData()        { return data; }
    public void setData(String d)  { this.data = d; }
    public boolean isEditada()     { return editada; }
    public void setEditada(boolean e) { this.editada = e; }
    public String getEditadaPorNome()  { return editadaPorNome; }
    public void setEditadaPorNome(String e) { this.editadaPorNome = e != null ? e : ""; }
    public String getDataEdicao()  { return dataEdicao; }
    public void setDataEdicao(String d) { this.dataEdicao = d != null ? d : ""; }

    // formato: id|projetoId|autorId|autorNome|texto|data|editada|editadaPorNome|dataEdicao
    public String serializar() {
        String t = texto.replace("|","[PIPE]").replace("\n","[NL]");
        String an = autorNome.replace("|","[PIPE]");
        String ep = editadaPorNome.replace("|","[PIPE]");
        return String.join("|", id, projetoId, autorId, an, t, data,
            String.valueOf(editada),
            ep.isEmpty() ? "-" : ep,
            dataEdicao.isEmpty() ? "-" : dataEdicao);
    }

    public static Nota desserializar(String linha) {
        String[] p = linha.split("\\|", 9);
        Nota n = new Nota();
        n.id = p[0]; n.projetoId = p[1]; n.autorId = p[2];
        n.autorNome = p[3].replace("[PIPE]","|");
        n.texto = p[4].replace("[PIPE]","|").replace("[NL]","\n");
        n.data = p[5];
        n.editada = p.length > 6 && Boolean.parseBoolean(p[6]);
        n.editadaPorNome = p.length > 7 ? (p[7].equals("-") ? "" : p[7].replace("[PIPE]","|")) : "";
        n.dataEdicao = p.length > 8 ? (p[8].equals("-") ? "" : p[8]) : "";
        return n;
    }
}

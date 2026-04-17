package br.gestao.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Representa uma equipe formada por usuários do sistema.
 * Uma equipe pode ser alocada em múltiplos projetos.
 */
public class Equipe {

    private String id;
    private String nome;
    private String descricao;
    private List<String> idsMembros;    // ids dos usuários membros
    private List<String> idsProjetos;   // ids dos projetos em que atua

    public Equipe() {
        this.idsMembros = new ArrayList<>();
        this.idsProjetos = new ArrayList<>();
    }

    public Equipe(String id, String nome, String descricao,
                  List<String> idsMembros, List<String> idsProjetos) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.idsMembros = idsMembros != null ? idsMembros : new ArrayList<>();
        this.idsProjetos = idsProjetos != null ? idsProjetos : new ArrayList<>();
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public List<String> getIdsMembros() { return idsMembros; }
    public void setIdsMembros(List<String> idsMembros) { this.idsMembros = idsMembros; }

    public List<String> getIdsProjetos() { return idsProjetos; }
    public void setIdsProjetos(List<String> idsProjetos) { this.idsProjetos = idsProjetos; }

    public void adicionarMembro(String idUsuario) {
        if (!idsMembros.contains(idUsuario)) idsMembros.add(idUsuario);
    }

    public void removerMembro(String idUsuario) {
        idsMembros.remove(idUsuario);
    }

    public void adicionarProjeto(String idProjeto) {
        if (!idsProjetos.contains(idProjeto)) idsProjetos.add(idProjeto);
    }

    /**
     * Serializa o objeto para salvar em arquivo texto.
     * Formato: id|nome|descricao|membro1,membro2|projeto1,projeto2
     */
    public String serializar() {
        String membros = idsMembros.isEmpty() ? "-" : String.join(",", idsMembros);
        String projetos = idsProjetos.isEmpty() ? "-" : String.join(",", idsProjetos);
        return String.join("|", id, nome, descricao, membros, projetos);
    }

    /**
     * Reconstrói uma Equipe a partir de uma linha serializada.
     */
    public static Equipe desserializar(String linha) {
        String[] partes = linha.split("\\|");
        List<String> membros = partes[3].equals("-") ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(partes[3].split(",")));
        List<String> projetos = partes[4].equals("-") ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(partes[4].split(",")));
        return new Equipe(partes[0], partes[1], partes[2], membros, projetos);
    }

    @Override
    public String toString() {
        return nome + " (" + idsMembros.size() + " membro(s))";
    }
}

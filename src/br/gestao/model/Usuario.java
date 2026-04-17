package br.gestao.model;

import br.gestao.enums.PerfilUsuario;

/**
 * Representa um usuário do sistema.
 * Pode ser Administrador, Gerente ou Colaborador.
 */
public class Usuario {

    private String id;
    private String nomeCompleto;
    private String cpf;
    private String email;
    private String cargo;
    private String login;
    private String senha;
    private PerfilUsuario perfil;

    public Usuario() {}

    public Usuario(String id, String nomeCompleto, String cpf, String email,
                   String cargo, String login, String senha, PerfilUsuario perfil) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.cpf = cpf;
        this.email = email;
        this.cargo = cargo;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }

    /**
     * Serializa o objeto para salvar em arquivo texto.
     * Formato: id|nomeCompleto|cpf|email|cargo|login|senha|perfil
     */
    public String serializar() {
        return String.join("|", id, nomeCompleto, cpf, email, cargo, login, senha, perfil.name());
    }

    /**
     * Reconstrói um Usuario a partir de uma linha serializada.
     */
    public static Usuario desserializar(String linha) {
        String[] partes = linha.split("\\|");
        return new Usuario(
            partes[0], partes[1], partes[2], partes[3],
            partes[4], partes[5], partes[6],
            PerfilUsuario.valueOf(partes[7])
        );
    }

    @Override
    public String toString() {
        return nomeCompleto + " [" + perfil.getDescricao() + "]";
    }
}

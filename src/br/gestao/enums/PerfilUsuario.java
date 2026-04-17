package br.gestao.enums;

/**
 * Perfis de acesso disponíveis no sistema.
 * Cada perfil define o nível de permissão do usuário.
 */
public enum PerfilUsuario {
    ADMINISTRADOR("Administrador"),
    GERENTE("Gerente"),
    COLABORADOR("Colaborador");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

package br.gestao.service;

import br.gestao.enums.PerfilUsuario;
import br.gestao.model.Usuario;
import br.gestao.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Regras de negócio relacionadas a usuários.
 */
public class UsuarioService {

    private final UsuarioRepository repository = new UsuarioRepository();

    /** Cadastra um novo usuário após validações. */
    public String cadastrar(String nomeCompleto, String cpf, String email,
                            String cargo, String login, String senha, PerfilUsuario perfil) {

        if (nomeCompleto.isBlank() || cpf.isBlank() || email.isBlank()
                || login.isBlank() || senha.isBlank()) {
            return "Erro: Todos os campos obrigatórios devem ser preenchidos.";
        }
        if (repository.loginExiste(login)) {
            return "Erro: Login '" + login + "' já está em uso.";
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        Usuario usuario = new Usuario(id, nomeCompleto, cpf, email, cargo, login, senha, perfil);
        repository.salvar(usuario);
        return "Usuário cadastrado com sucesso! ID: " + id;
    }

    /** Autentica um usuário pelo login e senha. */
    public Optional<Usuario> autenticar(String login, String senha) {
        return repository.buscarPorLoginSenha(login, senha);
    }

    /** Lista todos os usuários cadastrados. */
    public List<Usuario> listarTodos() {
        return repository.listarTodos();
    }

    /** Remove um usuário por ID. */
    public String remover(String id) {
        repository.remover(id);
        return "Usuário removido com sucesso.";
    }

    /** Atualiza dados de um usuário existente. */
    public String atualizar(Usuario usuarioAtualizado) {
        List<Usuario> todos = repository.listarTodos();
        boolean encontrado = false;
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(usuarioAtualizado.getId())) {
                todos.set(i, usuarioAtualizado);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) return "Erro: Usuário não encontrado.";
        repository.atualizarTodos(todos);
        return "Usuário atualizado com sucesso.";
    }
}

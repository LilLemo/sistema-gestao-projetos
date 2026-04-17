package br.gestao.repository;

import br.gestao.model.Usuario;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Responsável pela leitura e escrita de usuários em arquivo texto.
 */
public class UsuarioRepository {

    private static final String ARQUIVO = "usuarios.data";

    /** Retorna todos os usuários persistidos. */
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) return usuarios;

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.isBlank()) usuarios.add(Usuario.desserializar(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler usuários: " + e.getMessage());
        }
        return usuarios;
    }

    /** Salva um novo usuário no arquivo. */
    public void salvar(Usuario usuario) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            writer.write(usuario.serializar());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao salvar usuário: " + e.getMessage());
        }
    }

    /** Atualiza todos os usuários (reescreve o arquivo). */
    public void atualizarTodos(List<Usuario> usuarios) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, false))) {
            for (Usuario u : usuarios) {
                writer.write(u.serializar());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao atualizar usuários: " + e.getMessage());
        }
    }

    /** Busca usuário por login e senha (autenticação). */
    public Optional<Usuario> buscarPorLoginSenha(String login, String senha) {
        return listarTodos().stream()
                .filter(u -> u.getLogin().equals(login) && u.getSenha().equals(senha))
                .findFirst();
    }

    /** Verifica se login já existe. */
    public boolean loginExiste(String login) {
        return listarTodos().stream().anyMatch(u -> u.getLogin().equals(login));
    }

    /** Remove usuário por id. */
    public void remover(String id) {
        List<Usuario> usuarios = listarTodos();
        usuarios.removeIf(u -> u.getId().equals(id));
        atualizarTodos(usuarios);
    }
}

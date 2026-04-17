package br.gestao.service;

import br.gestao.model.Equipe;
import br.gestao.repository.EquipeRepository;

import java.util.List;
import java.util.UUID;

/**
 * Regras de negócio relacionadas a equipes.
 */
public class EquipeService {

    private final EquipeRepository repository = new EquipeRepository();

    /** Cadastra uma nova equipe. */
    public String cadastrar(String nome, String descricao) {
        if (nome.isBlank() || descricao.isBlank()) {
            return "Erro: Nome e descrição são obrigatórios.";
        }
        String id = UUID.randomUUID().toString().substring(0, 8);
        Equipe equipe = new Equipe(id, nome, descricao, null, null);
        repository.salvar(equipe);
        return "Equipe cadastrada com sucesso! ID: " + id;
    }

    /** Lista todas as equipes. */
    public List<Equipe> listarTodas() {
        return repository.listarTodos();
    }

    /** Adiciona um membro a uma equipe. */
    public String adicionarMembro(String idEquipe, String idUsuario) {
        List<Equipe> todas = repository.listarTodos();
        for (Equipe e : todas) {
            if (e.getId().equals(idEquipe)) {
                e.adicionarMembro(idUsuario);
                repository.atualizarTodos(todas);
                return "Membro adicionado com sucesso.";
            }
        }
        return "Erro: Equipe não encontrada.";
    }

    /** Remove um membro de uma equipe. */
    public String removerMembro(String idEquipe, String idUsuario) {
        List<Equipe> todas = repository.listarTodos();
        for (Equipe e : todas) {
            if (e.getId().equals(idEquipe)) {
                e.removerMembro(idUsuario);
                repository.atualizarTodos(todas);
                return "Membro removido com sucesso.";
            }
        }
        return "Erro: Equipe não encontrada.";
    }

    /** Aloca uma equipe em um projeto. */
    public String alocarEmProjeto(String idEquipe, String idProjeto) {
        List<Equipe> todas = repository.listarTodos();
        for (Equipe e : todas) {
            if (e.getId().equals(idEquipe)) {
                e.adicionarProjeto(idProjeto);
                repository.atualizarTodos(todas);
                return "Equipe alocada no projeto com sucesso.";
            }
        }
        return "Erro: Equipe não encontrada.";
    }

    /** Atualiza os dados de uma equipe existente. */
    public void atualizarEquipe(Equipe equipeAtualizada) {
        List<Equipe> todas = repository.listarTodos();
        for (int i = 0; i < todas.size(); i++) {
            if (todas.get(i).getId().equals(equipeAtualizada.getId())) {
                todas.set(i, equipeAtualizada);
                break;
            }
        }
        repository.atualizarTodos(todas);
    }

    /** Remove uma equipe por ID. */
    public String remover(String id) {
        repository.remover(id);
        return "Equipe removida com sucesso.";
    }
}

package br.gestao.service;

import br.gestao.enums.PrioridadeProjeto;
import br.gestao.enums.StatusProjeto;
import br.gestao.model.Projeto;
import br.gestao.repository.ProjetoRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProjetoService {

    private final ProjetoRepository repository      = new ProjetoRepository();
    private final AuditoriaService   auditoriaService = new AuditoriaService();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String cadastrarComPrioridade(String nome, String descricao,
                                         String dataInicio, String dataTermino,
                                         String idGerente, PrioridadeProjeto prioridade,
                                         String autorNome) {
        if (nome.isBlank() || idGerente.isBlank()) return "Erro: Nome e gerente sao obrigatorios.";
        String id = UUID.randomUUID().toString().substring(0, 8);
        Projeto p = new Projeto(id, nome, descricao, dataInicio, dataTermino,
                StatusProjeto.PLANEJADO, idGerente, prioridade);
        repository.salvar(p);
        auditoriaService.registrar(id, nome, "Projeto criado",
            "Status inicial: Planejado | Prioridade: " + prioridade.getDescricao(), autorNome);
        return "Projeto cadastrado com sucesso! ID: " + id;
    }

    public String cadastrar(String nome, String descricao, String dataInicio,
                            String dataTermino, String idGerente) {
        return cadastrarComPrioridade(nome, descricao, dataInicio, dataTermino,
                idGerente, PrioridadeProjeto.MEDIA, "Sistema");
    }

    public List<Projeto> listarTodos() { return repository.listarTodos(); }

    public List<Projeto> listarPorGerente(String idGerente) {
        return repository.listarTodos().stream()
                .filter(p -> p.getIdGerente().equals(idGerente))
                .collect(Collectors.toList());
    }

    public String solicitarConclusao(String idProjeto, String nomeColaborador) {
        List<Projeto> todos = repository.listarTodos();
        for (Projeto p : todos) {
            if (p.getId().equals(idProjeto)) {
                if (p.getStatus() == StatusProjeto.CONCLUIDO || p.getStatus() == StatusProjeto.CANCELADO)
                    return "Erro: Projeto ja finalizado.";
                p.setSolicitacaoPendente(true);
                p.setSolicitadoPorNome(nomeColaborador);
                repository.atualizarTodos(todos);
                auditoriaService.registrar(idProjeto, p.getNome(),
                    "Solicitacao de conclusao", "Solicitado por: " + nomeColaborador, nomeColaborador);
                return "Solicitacao de conclusao enviada!";
            }
        }
        return "Erro: Projeto nao encontrado.";
    }

    public String aprovarConclusao(String idProjeto, String aprovadorNome) {
        List<Projeto> todos = repository.listarTodos();
        for (Projeto p : todos) {
            if (p.getId().equals(idProjeto)) {
                String antigo = p.getStatus().getDescricao();
                p.setStatus(StatusProjeto.CONCLUIDO);
                p.setDataConclusao(LocalDate.now().format(FMT));
                p.setSolicitacaoPendente(false);
                p.setSolicitadoPorNome("");
                repository.atualizarTodos(todos);
                auditoriaService.registrar(idProjeto, p.getNome(),
                    "Conclusao aprovada", antigo + " -> Concluido", aprovadorNome);
                return "Projeto concluido com sucesso!";
            }
        }
        return "Erro: Projeto nao encontrado.";
    }

    public String rejeitarSolicitacao(String idProjeto, String aprovadorNome) {
        List<Projeto> todos = repository.listarTodos();
        for (Projeto p : todos) {
            if (p.getId().equals(idProjeto)) {
                p.setSolicitacaoPendente(false);
                p.setSolicitadoPorNome("");
                repository.atualizarTodos(todos);
                auditoriaService.registrar(idProjeto, p.getNome(),
                    "Solicitacao rejeitada", "Rejeitado por: " + aprovadorNome, aprovadorNome);
                return "Solicitacao rejeitada.";
            }
        }
        return "Erro: Projeto nao encontrado.";
    }

    public String alterarStatus(String idProjeto, StatusProjeto novoStatus, String autorNome) {
        List<Projeto> todos = repository.listarTodos();
        for (Projeto p : todos) {
            if (p.getId().equals(idProjeto)) {
                String antigo = p.getStatus().getDescricao();
                p.setStatus(novoStatus);
                if (novoStatus == StatusProjeto.CONCLUIDO)
                    p.setDataConclusao(LocalDate.now().format(FMT));
                repository.atualizarTodos(todos);
                auditoriaService.registrar(idProjeto, p.getNome(),
                    "Status alterado", antigo + " -> " + novoStatus.getDescricao(), autorNome);
                return "Status atualizado para: " + novoStatus.getDescricao();
            }
        }
        return "Erro: Projeto nao encontrado.";
    }

    public String alterarStatus(String idProjeto, StatusProjeto novoStatus) {
        return alterarStatus(idProjeto, novoStatus, "Sistema");
    }

    public String atualizar(Projeto proj, String autorNome) {
        List<Projeto> todos = repository.listarTodos();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId().equals(proj.getId())) {
                Projeto antigo = todos.get(i);
                StringBuilder detalhes = new StringBuilder();
                if (!antigo.getPrioridade().equals(proj.getPrioridade()))
                    detalhes.append("Prioridade: ").append(antigo.getPrioridade().getDescricao())
                        .append(" -> ").append(proj.getPrioridade().getDescricao()).append(" | ");
                if (!antigo.getNome().equals(proj.getNome()))
                    detalhes.append("Nome atualizado | ");
                todos.set(i, proj);
                repository.atualizarTodos(todos);
                if (detalhes.length() > 0)
                    auditoriaService.registrar(proj.getId(), proj.getNome(),
                        "Projeto atualizado", detalhes.toString(), autorNome);
                return "Projeto atualizado com sucesso.";
            }
        }
        return "Erro: Projeto nao encontrado.";
    }

    public String atualizar(Projeto proj) { return atualizar(proj, "Sistema"); }

    public String remover(String id) {
        repository.remover(id);
        return "Projeto removido com sucesso.";
    }
}

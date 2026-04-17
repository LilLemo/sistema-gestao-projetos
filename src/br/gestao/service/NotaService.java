package br.gestao.service;

import br.gestao.model.Nota;
import br.gestao.repository.NotaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class NotaService {

    private final NotaRepository repository = new NotaRepository();
    private static final DateTimeFormatter FMT_DATA  = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String adicionar(String projetoId, String autorId, String autorNome, String texto) {
        if (texto == null || texto.isBlank()) return "Erro: Texto nao pode ser vazio.";
        String id = UUID.randomUUID().toString().substring(0, 8);
        repository.salvar(new Nota(id, projetoId, autorId, autorNome,
            texto.trim(), LocalDate.now().format(FMT_DATA)));
        return "Nota adicionada com sucesso.";
    }

    public String editar(String notaId, String novoTexto, String editorNome) {
        if (novoTexto == null || novoTexto.isBlank()) return "Erro: Texto nao pode ser vazio.";
        List<Nota> todas = repository.listarTodas();
        for (Nota n : todas) {
            if (n.getId().equals(notaId)) {
                n.setTexto(novoTexto.trim());
                n.setEditada(true);
                n.setEditadaPorNome(editorNome);
                n.setDataEdicao(LocalDateTime.now().format(FMT_HORA));
                repository.atualizarTodas(todas);
                return "Nota editada com sucesso.";
            }
        }
        return "Erro: Nota nao encontrada.";
    }

    public List<Nota> listarPorProjeto(String projetoId) {
        return repository.listarPorProjeto(projetoId);
    }

    public void remover(String id) { repository.remover(id); }
}

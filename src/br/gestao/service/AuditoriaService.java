package br.gestao.service;

import br.gestao.model.Auditoria;
import br.gestao.repository.AuditoriaRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class AuditoriaService {

    private final AuditoriaRepository repository = new AuditoriaRepository();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void registrar(String projetoId, String projetoNome,
                          String acao, String detalhes, String autorNome) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String agora = LocalDateTime.now().format(FMT);
        repository.salvar(new Auditoria(id, projetoId, projetoNome, acao, detalhes, autorNome, agora));
    }

    public List<Auditoria> listarPorProjeto(String projetoId) {
        return repository.listarPorProjeto(projetoId);
    }

    public List<Auditoria> listarTodas() {
        return repository.listarTodas();
    }
}

package br.gestao.repository;

import br.gestao.model.Nota;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotaRepository {

    private static final String ARQUIVO = "notas.data";

    public List<Nota> listarTodas() {
        List<Nota> notas = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return notas;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = r.readLine()) != null)
                if (!linha.isBlank()) notas.add(Nota.desserializar(linha));
        } catch (IOException e) { System.err.println("Erro notas: " + e.getMessage()); }
        return notas;
    }

    public List<Nota> listarPorProjeto(String projetoId) {
        return listarTodas().stream()
            .filter(n -> n.getProjetoId().equals(projetoId))
            .collect(Collectors.toList());
    }

    public void salvar(Nota nota) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            w.write(nota.serializar()); w.newLine();
        } catch (IOException e) { System.err.println("Erro salvar nota: " + e.getMessage()); }
    }

    public void atualizarTodas(List<Nota> notas) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(ARQUIVO, false))) {
            for (Nota n : notas) { w.write(n.serializar()); w.newLine(); }
        } catch (IOException e) { System.err.println("Erro atualizar notas: " + e.getMessage()); }
    }

    public void remover(String id) {
        List<Nota> notas = listarTodas();
        notas.removeIf(n -> n.getId().equals(id));
        atualizarTodas(notas);
    }
}

package br.gestao.repository;

import br.gestao.model.Auditoria;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AuditoriaRepository {

    private static final String ARQUIVO = "auditoria.data";

    public List<Auditoria> listarTodas() {
        List<Auditoria> lista = new ArrayList<>();
        File f = new File(ARQUIVO);
        if (!f.exists()) return lista;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = r.readLine()) != null)
                if (!linha.isBlank()) lista.add(Auditoria.desserializar(linha));
        } catch (IOException e) { System.err.println("Erro auditoria: " + e.getMessage()); }
        return lista;
    }

    public List<Auditoria> listarPorProjeto(String projetoId) {
        return listarTodas().stream()
            .filter(a -> a.getProjetoId().equals(projetoId))
            .collect(Collectors.toList());
    }

    public void salvar(Auditoria a) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            w.write(a.serializar()); w.newLine();
        } catch (IOException e) { System.err.println("Erro salvar auditoria: " + e.getMessage()); }
    }
}

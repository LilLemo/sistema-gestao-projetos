package br.gestao.repository;

import br.gestao.model.Equipe;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável pela leitura e escrita de equipes em arquivo texto.
 */
public class EquipeRepository {

    private static final String ARQUIVO = "equipes.data";

    public List<Equipe> listarTodos() {
        List<Equipe> equipes = new ArrayList<>();
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) return equipes;

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.isBlank()) equipes.add(Equipe.desserializar(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler equipes: " + e.getMessage());
        }
        return equipes;
    }

    public void salvar(Equipe equipe) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            writer.write(equipe.serializar());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao salvar equipe: " + e.getMessage());
        }
    }

    public void atualizarTodos(List<Equipe> equipes) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, false))) {
            for (Equipe e : equipes) {
                writer.write(e.serializar());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao atualizar equipes: " + e.getMessage());
        }
    }

    public void remover(String id) {
        List<Equipe> equipes = listarTodos();
        equipes.removeIf(e -> e.getId().equals(id));
        atualizarTodos(equipes);
    }
}

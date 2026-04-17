package br.gestao.repository;

import br.gestao.model.Projeto;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável pela leitura e escrita de projetos em arquivo texto.
 */
public class ProjetoRepository {

    private static final String ARQUIVO = "projetos.data";

    public List<Projeto> listarTodos() {
        List<Projeto> projetos = new ArrayList<>();
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) return projetos;

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.isBlank()) projetos.add(Projeto.desserializar(linha));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler projetos: " + e.getMessage());
        }
        return projetos;
    }

    public void salvar(Projeto projeto) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            writer.write(projeto.serializar());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erro ao salvar projeto: " + e.getMessage());
        }
    }

    public void atualizarTodos(List<Projeto> projetos) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO, false))) {
            for (Projeto p : projetos) {
                writer.write(p.serializar());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao atualizar projetos: " + e.getMessage());
        }
    }

    public void remover(String id) {
        List<Projeto> projetos = listarTodos();
        projetos.removeIf(p -> p.getId().equals(id));
        atualizarTodos(projetos);
    }
}

package br.gestao.ui;

import br.gestao.enums.PerfilUsuario;
import br.gestao.model.Equipe;
import br.gestao.model.Projeto;
import br.gestao.model.Usuario;
import br.gestao.service.EquipeService;
import br.gestao.service.ProjetoService;
import br.gestao.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class EquipePanel extends JPanel {

    private final EquipeService equipeService   = new EquipeService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final ProjetoService projetoService = new ProjetoService();
    private final Usuario usuarioLogado;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public EquipePanel(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        criarTabela();
        criarBotoes();
        carregar();
    }

    private void criarTabela() {
        String[] cols = {"ID", "Nome", "Descricao", "Membros", "Projetos"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    private void criarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        if (usuarioLogado.getPerfil() != PerfilUsuario.COLABORADOR) {
            JButton btnNova    = new JButton("+ Nova Equipe");
            JButton btnEditar  = new JButton("Gerenciar Equipe");
            JButton btnAlocar  = new JButton("Alocar em Projeto");
            JButton btnRem     = new JButton("Remover Equipe");
            btnNova.addActionListener(e -> dialogEquipe(null));
            btnEditar.addActionListener(e -> gerenciarEquipe());
            btnAlocar.addActionListener(e -> alocarEmProjeto());
            btnRem.addActionListener(e -> removerSelecionada());
            p.add(btnNova); p.add(btnEditar); p.add(btnAlocar); p.add(btnRem);
        }
        JButton btnAtt = new JButton("Atualizar");
        btnAtt.addActionListener(e -> carregar());
        p.add(btnAtt);
        add(p, BorderLayout.SOUTH);
    }

    /** Resolve IDs de membros para nomes. */
    private String resolverNomes(List<String> ids) {
        if (ids == null || ids.isEmpty()) return "-";
        List<Usuario> todos = usuarioService.listarTodos();
        return ids.stream()
            .map(id -> todos.stream()
                .filter(u -> u.getId().equals(id))
                .map(Usuario::getNomeCompleto)
                .findFirst().orElse(id))
            .collect(Collectors.joining(", "));
    }

    /** Resolve IDs de projetos para nomes. */
    private String resolverNomesProjetos(List<String> ids) {
        if (ids == null || ids.isEmpty()) return "-";
        List<Projeto> todos = projetoService.listarTodos();
        return ids.stream()
            .map(id -> todos.stream()
                .filter(p -> p.getId().equals(id))
                .map(Projeto::getNome)
                .findFirst().orElse(id))
            .collect(Collectors.joining(", "));
    }

    private void carregar() {
        modeloTabela.setRowCount(0);
        for (Equipe eq : equipeService.listarTodas()) {
            modeloTabela.addRow(new Object[]{
                eq.getId(), eq.getNome(), eq.getDescricao(),
                resolverNomes(eq.getIdsMembros()),
                resolverNomesProjetos(eq.getIdsProjetos())
            });
        }
    }

    private void gerenciarEquipe() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione uma equipe."); return; }
        String id = (String) modeloTabela.getValueAt(linha, 0);
        Equipe eq = equipeService.listarTodas().stream()
            .filter(e -> e.getId().equals(id)).findFirst().orElse(null);
        if (eq != null) dialogGerenciarEquipe(eq);
    }

    /** Dialog completo: editar nome/desc + adicionar/remover membros. */
    private void dialogGerenciarEquipe(Equipe equipe) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Gerenciar Equipe: " + equipe.getNome(), true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Campos nome e descricao
        JPanel painelTopo = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6); gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNome = new JTextField(equipe.getNome(), 20);
        JTextField fDesc = new JTextField(equipe.getDescricao(), 20);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        painelTopo.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; painelTopo.add(fNome, gbc);
        gbc.gridx = 0; gbc.gridy = 1; painelTopo.add(new JLabel("Descricao:"), gbc);
        gbc.gridx = 1; painelTopo.add(fDesc, gbc);

        JButton btnSalvarDados = new JButton("Salvar Nome/Desc");
        btnSalvarDados.addActionListener(e -> {
            equipe.setNome(fNome.getText());
            equipe.setDescricao(fDesc.getText());
            equipeService.atualizarEquipe(equipe);
            JOptionPane.showMessageDialog(dialog, "Dados atualizados.");
        });
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        painelTopo.add(btnSalvarDados, gbc);

        dialog.add(painelTopo, BorderLayout.NORTH);

        // Lista de membros atuais com botao remover
        JPanel painelMembros = new JPanel(new BorderLayout(4, 4));
        painelMembros.setBorder(BorderFactory.createTitledBorder("Membros Atuais"));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> listaMembros = new JList<>(listModel);
        listaMembros.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listaMembros.setFixedCellHeight(26);

        Runnable atualizarLista = () -> {
            listModel.clear();
            List<Usuario> todos = usuarioService.listarTodos();
            for (String mid : equipe.getIdsMembros()) {
                String nome = todos.stream().filter(u -> u.getId().equals(mid))
                    .map(u -> u.getNomeCompleto() + " [" + u.getPerfil().getDescricao() + "]")
                    .findFirst().orElse(mid);
                listModel.addElement(mid + "  —  " + nome);
            }
            if (listModel.isEmpty()) listModel.addElement("(nenhum membro)");
        };
        atualizarLista.run();

        JButton btnRemoverMembro = new JButton("Remover Selecionado");
        btnRemoverMembro.addActionListener(e -> {
            int sel = listaMembros.getSelectedIndex();
            if (sel < 0 || equipe.getIdsMembros().isEmpty()) return;
            String entrada = listModel.getElementAt(sel);
            String idMembro = entrada.split("  —  ")[0].trim();
            equipe.removerMembro(idMembro);
            equipeService.atualizarEquipe(equipe);
            atualizarLista.run();
            carregar();
        });

        painelMembros.add(new JScrollPane(listaMembros), BorderLayout.CENTER);
        painelMembros.add(btnRemoverMembro, BorderLayout.SOUTH);
        dialog.add(painelMembros, BorderLayout.CENTER);

        // Adicionar membro
        JPanel painelAdicionar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        painelAdicionar.setBorder(BorderFactory.createTitledBorder("Adicionar Membro"));
        List<Usuario> usuarios = usuarioService.listarTodos();
        JComboBox<Usuario> comboUsuario = new JComboBox<>(usuarios.toArray(new Usuario[0]));
        JButton btnAdd = new JButton("+ Adicionar");
        btnAdd.addActionListener(e -> {
            Usuario sel = (Usuario) comboUsuario.getSelectedItem();
            if (sel == null) return;
            equipe.adicionarMembro(sel.getId());
            equipeService.atualizarEquipe(equipe);
            atualizarLista.run();
            carregar();
        });
        painelAdicionar.add(comboUsuario);
        painelAdicionar.add(btnAdd);
        dialog.add(painelAdicionar, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void dialogEquipe(Equipe existente) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Nova Equipe", true);
        dialog.setSize(380, 220);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10); gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNome = new JTextField(15);
        JTextField fDesc = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; dialog.add(fNome, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Descricao:"), gbc);
        gbc.gridx = 1; dialog.add(fDesc, gbc);

        JButton btnSalvar = new JButton("Salvar");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        dialog.add(btnSalvar, gbc);

        btnSalvar.addActionListener(e -> {
            String res = equipeService.cadastrar(fNome.getText(), fDesc.getText());
            JOptionPane.showMessageDialog(dialog, res);
            if (res.startsWith("Equipe cadastrada")) { carregar(); dialog.dispose(); }
        });
        dialog.setVisible(true);
    }

    private void alocarEmProjeto() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione uma equipe."); return; }
        String idEquipe = (String) modeloTabela.getValueAt(linha, 0);
        List<Projeto> projetos = projetoService.listarTodos();
        if (projetos.isEmpty()) { JOptionPane.showMessageDialog(this, "Nenhum projeto cadastrado."); return; }
        Projeto sel = (Projeto) JOptionPane.showInputDialog(this, "Selecione o projeto:",
            "Alocar em Projeto", JOptionPane.QUESTION_MESSAGE, null,
            projetos.toArray(), projetos.get(0));
        if (sel != null) {
            JOptionPane.showMessageDialog(this, equipeService.alocarEmProjeto(idEquipe, sel.getId()));
            carregar();
        }
    }

    private void removerSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione uma equipe."); return; }
        String id = (String) modeloTabela.getValueAt(linha, 0);
        int ok = JOptionPane.showConfirmDialog(this, "Confirmar remocao?", "Remover", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { equipeService.remover(id); carregar(); }
    }
}

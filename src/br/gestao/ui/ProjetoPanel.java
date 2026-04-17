package br.gestao.ui;

import br.gestao.enums.PerfilUsuario;
import br.gestao.enums.PrioridadeProjeto;
import br.gestao.enums.StatusProjeto;
import br.gestao.model.Projeto;
import br.gestao.model.Usuario;
import br.gestao.service.ProjetoService;
import br.gestao.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.List;
import java.util.stream.Collectors;

public class ProjetoPanel extends JPanel {

    private final ProjetoService projetoService = new ProjetoService();
    private final UsuarioService usuarioService  = new UsuarioService();
    private final Usuario usuarioLogado;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    // colunas: 0=ID 1=Nome 2=Desc 3=Inicio 4=Termino 5=Status 6=Prioridade 7=Conclusao 8=Solicitacao 9=IDGerente
    public ProjetoPanel(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        criarTabela();
        criarBotoes();
        carregar();
    }

    private void criarTabela() {
        String[] cols = {"", "Nome", "Descricao", "Inicio", "Termino", "Status", "Prioridade", "Conclusao", "Solicitacao", "ID Gerente"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabela = new JTable(modeloTabela) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String statusStr = (String) getModel().getValueAt(row, 5);
                    String prioStr   = (String) getModel().getValueAt(row, 6);
                    String solStr    = (String) getModel().getValueAt(row, 8);

                    if (statusStr.equals(StatusProjeto.CONCLUIDO.getDescricao())) {
                        c.setBackground(new Color(220, 255, 220));
                    } else if (solStr != null && solStr.startsWith("Pendente")) {
                        c.setBackground(new Color(255, 255, 180)); // amarelo = aguardando aprovacao
                    } else {
                        c.setBackground(corDePrioridade(prioStr));
                    }
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(new Color(100, 149, 237));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        };

        // Coluna do icone estreita
        tabela.getColumnModel().getColumn(0).setMaxWidth(30);
        tabela.getColumnModel().getColumn(0).setMinWidth(30);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabela.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) abrirDetalhe();
            }
        });

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarLegenda(), BorderLayout.NORTH);
    }

    private JPanel criarLegenda() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        p.add(new JLabel("Prioridade:"));
        for (PrioridadeProjeto pr : PrioridadeProjeto.values()) {
            JLabel l = new JLabel("  " + pr.getDescricao() + "  ");
            l.setOpaque(true);
            l.setBackground(pr.getCor());
            l.setForeground(Color.WHITE);
            l.setFont(new Font("SansSerif", Font.BOLD, 11));
            l.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            p.add(l);
        }
        JLabel lConcluido = new JLabel("  Concluido  ");
        lConcluido.setOpaque(true); lConcluido.setBackground(new Color(100, 180, 100));
        lConcluido.setForeground(Color.WHITE); lConcluido.setFont(new Font("SansSerif", Font.BOLD, 11));
        lConcluido.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        p.add(lConcluido);
        JLabel lPendente = new JLabel("  Aguardando aprovacao  ");
        lPendente.setOpaque(true); lPendente.setBackground(new Color(230, 210, 60));
        lPendente.setForeground(Color.BLACK); lPendente.setFont(new Font("SansSerif", Font.BOLD, 11));
        lPendente.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        p.add(lPendente);
        p.add(new JLabel("   (duplo clique = detalhe)"));
        return p;
    }

    private Color corDePrioridade(String descricao) {
        for (PrioridadeProjeto p : PrioridadeProjeto.values()) {
            if (p.getDescricao().equals(descricao)) {
                Color b = p.getCor();
                return new Color(b.getRed(), b.getGreen(), b.getBlue(), 55);
            }
        }
        return Color.WHITE;
    }

    private void criarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        PerfilUsuario perfil = usuarioLogado.getPerfil();

        if (perfil == PerfilUsuario.ADMINISTRADOR || perfil == PerfilUsuario.GERENTE) {
            JButton btnNovo   = new JButton("+ Novo");
            JButton btnEditar = new JButton("Editar");
            JButton btnStatus = new JButton("Alterar Status");
            JButton btnRem    = new JButton("Remover");
            JButton btnAprovar = new JButton("Aprovar Conclusao");
            JButton btnRejeitar = new JButton("Rejeitar Solicitacao");

            btnNovo.addActionListener(e -> dialogProjeto(null));
            btnEditar.addActionListener(e -> editarSelecionado());
            btnStatus.addActionListener(e -> alterarStatus());
            btnRem.addActionListener(e -> removerSelecionado());
            btnAprovar.addActionListener(e -> aprovarConclusao());
            btnRejeitar.addActionListener(e -> rejeitarSolicitacao());

            p.add(btnNovo); p.add(btnEditar); p.add(btnStatus); p.add(btnRem);
            p.add(btnAprovar); p.add(btnRejeitar);
        }

        if (perfil == PerfilUsuario.COLABORADOR) {
            JButton btnSolicitar = new JButton("Solicitar Conclusao");
            btnSolicitar.addActionListener(e -> solicitarConclusao());
            p.add(btnSolicitar);
        }

        JButton btnDetalhe = new JButton("Ver Detalhe");
        JButton btnCSV     = new JButton("Exportar CSV");
        JButton btnAtt     = new JButton("Atualizar");
        btnDetalhe.addActionListener(e -> abrirDetalhe());
        btnCSV.addActionListener(e -> exportarCSV());
        btnAtt.addActionListener(e -> carregar());
        p.add(btnDetalhe); p.add(btnCSV); p.add(btnAtt);

        add(p, BorderLayout.SOUTH);
    }

    private void carregar() {
        modeloTabela.setRowCount(0);
        for (Projeto pr : projetoService.listarTodos()) {
            boolean concluido = pr.getStatus() == StatusProjeto.CONCLUIDO;
            boolean pendente  = pr.isSolicitacaoPendente();
            String icone = concluido ? "\u2713" : (pendente ? "!" : "");
            String conclusaoCol = concluido && !pr.getDataConclusao().isEmpty()
                ? pr.getDataConclusao() : "";
            String solicitacaoCol = pendente
                ? "Pendente (" + pr.getSolicitadoPorNome() + ")" : "";

            modeloTabela.addRow(new Object[]{
                icone,
                pr.getNome(), pr.getDescricao(),
                pr.getDataInicio(), pr.getDataTerminoPrevista(),
                pr.getStatus().getDescricao(),
                pr.getPrioridade().getDescricao(),
                conclusaoCol,
                solicitacaoCol,
                pr.getIdGerente()
            });
        }
    }

    private void abrirDetalhe() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        String id = (String) modeloTabela.getValueAt(linha, 0);
        // ID esta na col 0 apenas como icone, precisamos buscar pelo nome — usar index real
        List<Projeto> todos = projetoService.listarTodos();
        if (linha < todos.size()) {
            new ProjetoDetalheDialog(SwingUtilities.getWindowAncestor(this),
                todos.get(linha), usuarioLogado).setVisible(true);
        }
    }

    private void editarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha < todos.size()) dialogProjeto(todos.get(linha));
    }

    private void solicitarConclusao() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha >= todos.size()) return;
        Projeto pr = todos.get(linha);
        if (pr.getStatus() == StatusProjeto.CONCLUIDO || pr.getStatus() == StatusProjeto.CANCELADO) {
            JOptionPane.showMessageDialog(this, "Projeto ja finalizado."); return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Solicitar conclusao do projeto \"" + pr.getNome() + "\"?",
            "Solicitar Conclusao", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this,
                projetoService.solicitarConclusao(pr.getId(), usuarioLogado.getNomeCompleto()));
            carregar();
        }
    }

    private void aprovarConclusao() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha >= todos.size()) return;
        Projeto pr = todos.get(linha);
        if (!pr.isSolicitacaoPendente()) {
            JOptionPane.showMessageDialog(this, "Nenhuma solicitacao pendente para este projeto."); return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Aprovar conclusao do projeto \"" + pr.getNome() + "\"?\n" +
            "Solicitado por: " + pr.getSolicitadoPorNome(),
            "Aprovar Conclusao", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, projetoService.aprovarConclusao(pr.getId(), usuarioLogado.getNomeCompleto()));
            carregar();
        }
    }

    private void rejeitarSolicitacao() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha >= todos.size()) return;
        Projeto pr = todos.get(linha);
        if (!pr.isSolicitacaoPendente()) {
            JOptionPane.showMessageDialog(this, "Nenhuma solicitacao pendente."); return;
        }
        JOptionPane.showMessageDialog(this, projetoService.rejeitarSolicitacao(pr.getId(), usuarioLogado.getNomeCompleto()));
        carregar();
    }

    private void alterarStatus() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha >= todos.size()) return;
        StatusProjeto novo = (StatusProjeto) JOptionPane.showInputDialog(
            this, "Novo status:", "Alterar Status",
            JOptionPane.QUESTION_MESSAGE, null,
            StatusProjeto.values(), StatusProjeto.values()[0]);
        if (novo != null) {
            JOptionPane.showMessageDialog(this, projetoService.alterarStatus(todos.get(linha).getId(), novo, usuarioLogado.getNomeCompleto()));
            carregar();
        }
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um projeto."); return; }
        List<Projeto> todos = projetoService.listarTodos();
        if (linha >= todos.size()) return;
        int ok = JOptionPane.showConfirmDialog(this, "Confirmar remocao?", "Remover", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { projetoService.remover(todos.get(linha).getId()); carregar(); }
    }

    private void dialogProjeto(Projeto existente) {
        boolean editando = existente != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            editando ? "Editar Projeto" : "Novo Projeto", true);
        dialog.setSize(480, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNome = new JTextField(editando ? existente.getNome() : "", 18);
        JTextField fDesc = new JTextField(editando ? existente.getDescricao() : "", 18);
        CampoData fInicio  = new CampoData();
        CampoData fTermino = new CampoData();
        if (editando) { fInicio.setTexto(existente.getDataInicio()); fTermino.setTexto(existente.getDataTerminoPrevista()); }

        List<Usuario> gerentes = usuarioService.listarTodos().stream()
            .filter(u -> u.getPerfil() == PerfilUsuario.GERENTE || u.getPerfil() == PerfilUsuario.ADMINISTRADOR)
            .collect(Collectors.toList());
        JComboBox<Usuario> comboGerente = new JComboBox<>(gerentes.toArray(new Usuario[0]));
        if (editando) gerentes.stream().filter(u -> u.getId().equals(existente.getIdGerente()))
            .findFirst().ifPresent(comboGerente::setSelectedItem);

        JComboBox<PrioridadeProjeto> comboPrio = new JComboBox<>(PrioridadeProjeto.values());
        if (editando) comboPrio.setSelectedItem(existente.getPrioridade());

        String[] rotulos = {"Nome:", "Descricao:", "Data de inicio:", "Data de termino:", "Gerente:", "Prioridade:"};
        Component[] campos = {fNome, fDesc, fInicio, fTermino, comboGerente, comboPrio};

        for (int i = 0; i < rotulos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            dialog.add(new JLabel(rotulos[i]), gbc);
            gbc.gridx = 1;
            dialog.add(campos[i], gbc);
        }

        JButton btnSalvar = new JButton("Salvar");
        gbc.gridx = 0; gbc.gridy = rotulos.length; gbc.gridwidth = 2;
        dialog.add(btnSalvar, gbc);

        btnSalvar.addActionListener(e -> {
            Usuario gerente = (Usuario) comboGerente.getSelectedItem();
            if (gerente == null) { JOptionPane.showMessageDialog(dialog, "Selecione um gerente."); return; }
            String res;
            if (editando) {
                existente.setNome(fNome.getText()); existente.setDescricao(fDesc.getText());
                existente.setDataInicio(fInicio.getTexto()); existente.setDataTerminoPrevista(fTermino.getTexto());
                existente.setIdGerente(gerente.getId());
                existente.setPrioridade((PrioridadeProjeto) comboPrio.getSelectedItem());
                res = projetoService.atualizar(existente, usuarioLogado.getNomeCompleto());
            } else {
                res = projetoService.cadastrarComPrioridade(fNome.getText(), fDesc.getText(),
                    fInicio.getTexto(), fTermino.getTexto(),
                    gerente.getId(), (PrioridadeProjeto) comboPrio.getSelectedItem(),
                    usuarioLogado.getNomeCompleto());
            }
            JOptionPane.showMessageDialog(dialog, res);
            if (!res.startsWith("Erro")) { carregar(); dialog.dispose(); }
        });

        dialog.setVisible(true);
    }

    private void exportarCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("projetos.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(fc.getSelectedFile()), "UTF-8"))) {
            pw.println("Status,Nome,Descricao,Inicio,Termino,Status,Prioridade,Conclusao,Solicitacao,IDGerente");
            for (int i = 0; i < modeloTabela.getRowCount(); i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < modeloTabela.getColumnCount(); j++) {
                    if (j > 0) sb.append(",");
                    sb.append("\"").append(String.valueOf(modeloTabela.getValueAt(i, j)).replace("\"","\"\"")).append("\"");
                }
                pw.println(sb);
            }
            JOptionPane.showMessageDialog(this, "CSV exportado com sucesso!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
        }
    }
}

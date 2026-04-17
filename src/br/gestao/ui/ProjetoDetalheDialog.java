package br.gestao.ui;

import br.gestao.model.Auditoria;
import br.gestao.model.Nota;
import br.gestao.model.Projeto;
import br.gestao.model.Usuario;
import br.gestao.enums.StatusProjeto;
import br.gestao.service.AuditoriaService;
import br.gestao.service.NotaService;
import br.gestao.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ProjetoDetalheDialog extends JDialog {

    private final Projeto projeto;
    private final Usuario usuarioLogado;
    private final NotaService notaService       = new NotaService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final AuditoriaService auditoriaService = new AuditoriaService();

    private JPanel painelTimeline;

    public ProjetoDetalheDialog(Window parent, Projeto projeto, Usuario usuarioLogado) {
        super(parent, "Projeto: " + projeto.getNome(), ModalityType.APPLICATION_MODAL);
        this.projeto = projeto;
        this.usuarioLogado = usuarioLogado;
        setSize(680, 700);
        setLocationRelativeTo(parent);
        construir();
    }

    private void construir() {
        setLayout(new BorderLayout(0, 0));

        // ── Cabecalho ──
        add(criarCabecalho(), BorderLayout.NORTH);

        // ── Abas: Timeline | Auditoria ──
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.BOLD, 13));
        abas.addTab("Colaboradores & Timeline", criarPainelTimeline());
        abas.addTab("Historico de Auditoria", criarPainelAuditoria());
        add(abas, BorderLayout.CENTER);

        recarregarTimeline();
    }

    private JPanel criarCabecalho() {
        JPanel cab = new JPanel();
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.setBackground(projeto.getPrioridade().getCor().darker());
        cab.setBorder(new EmptyBorder(14, 18, 14, 18));

        Color corTexto = Color.WHITE;

        JLabel lblNome = new JLabel(projeto.getNome());
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblNome.setForeground(corTexto);
        cab.add(lblNome);
        cab.add(Box.createVerticalStrut(6));

        // Linha status + prioridade
        JPanel linhaPrio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        linhaPrio.setOpaque(false);
        JLabel lblStatus = new JLabel("Status: " + projeto.getStatus().getDescricao());
        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);
        lblStatus.setForeground(corTexto);
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JLabel lblPrio = new JLabel("  Prioridade: " + projeto.getPrioridade().getDescricao() + "  ");
        lblPrio.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPrio.setForeground(Color.WHITE);
        lblPrio.setOpaque(true);
        lblPrio.setBackground(projeto.getPrioridade().getCor());
        lblPrio.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        linhaPrio.add(lblStatus); linhaPrio.add(lblPrio);
        cab.add(linhaPrio);
        cab.add(Box.createVerticalStrut(4));

        JLabel lblPeriodo = new JLabel("Periodo: " + projeto.getDataInicio() + "  →  " + projeto.getDataTerminoPrevista());
        lblPeriodo.setHorizontalAlignment(SwingConstants.LEFT);
        lblPeriodo.setForeground(corTexto);
        lblPeriodo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cab.add(lblPeriodo);

        if (!projeto.getDataConclusao().isEmpty()) {
            JLabel lblConc = new JLabel("Concluido em: " + projeto.getDataConclusao() + "  \u2713");
            lblConc.setForeground(new Color(200, 255, 200));
            lblConc.setFont(new Font("SansSerif", Font.BOLD, 13));
            cab.add(Box.createVerticalStrut(4));
            cab.add(lblConc);
        }

        cab.add(Box.createVerticalStrut(6));

        // Descricao com quebra de linha
        JTextArea txtDesc = new JTextArea(projeto.getDescricao());
        txtDesc.setLineWrap(true); txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false); txtDesc.setOpaque(false);
        txtDesc.setForeground(new Color(230, 230, 230));
        txtDesc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtDesc.setBorder(null);
        cab.add(txtDesc);

        return cab;
    }

    private JPanel criarPainelTimeline() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 10, 10, 10));

        // Membros
        JPanel painelMembros = new JPanel(new BorderLayout());
        painelMembros.setBorder(BorderFactory.createTitledBorder("Colaboradores"));
        painelMembros.setBackground(Color.WHITE);
        DefaultListModel<String> mModel = new DefaultListModel<>();
        List<Usuario> todos = usuarioService.listarTodos();
        todos.stream().filter(u -> u.getId().equals(projeto.getIdGerente())).findFirst()
            .ifPresent(g -> mModel.addElement("GERENTE  -  " + g.getNomeCompleto() + " (" + g.getEmail() + ")"));
        List<Nota> notas = notaService.listarPorProjeto(projeto.getId());
        notas.stream().map(Nota::getAutorId).distinct()
            .filter(id -> !id.equals(projeto.getIdGerente()))
            .forEach(id -> todos.stream().filter(u -> u.getId().equals(id)).findFirst()
                .ifPresent(u -> mModel.addElement("COLABORADOR  -  " + u.getNomeCompleto() + " (" + u.getEmail() + ")")));
        if (mModel.isEmpty()) mModel.addElement("Nenhum colaborador registrado ainda.");
        JList<String> listaMembros = new JList<>(mModel);
        listaMembros.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listaMembros.setFixedCellHeight(26);
        listaMembros.setBackground(Color.WHITE);
        painelMembros.add(new JScrollPane(listaMembros));
        painelMembros.setPreferredSize(new Dimension(640, 100));
        p.add(painelMembros, BorderLayout.NORTH);

        // Timeline scroll
        painelTimeline = new JPanel();
        painelTimeline.setLayout(new BoxLayout(painelTimeline, BoxLayout.Y_AXIS));
        painelTimeline.setBackground(new Color(245, 245, 252));
        JScrollPane scroll = new JScrollPane(painelTimeline);
        scroll.setBorder(BorderFactory.createTitledBorder("Timeline de Notas"));
        p.add(scroll, BorderLayout.CENTER);

        // Adicionar nota (so em projetos ativos)
        boolean podeEscrever = projeto.getStatus() != StatusProjeto.CONCLUIDO
                && projeto.getStatus() != StatusProjeto.CANCELADO;
        if (podeEscrever) {
            JPanel painelNova = new JPanel(new BorderLayout(6, 0));
            painelNova.setBorder(new EmptyBorder(6, 0, 0, 0));
            JTextArea area = new JTextArea(2, 40);
            area.setLineWrap(true); area.setWrapStyleWord(true);
            area.setFont(new Font("SansSerif", Font.PLAIN, 13));
            JButton btnAdd = new JButton("+ Nota");
            btnAdd.setFont(new Font("SansSerif", Font.BOLD, 13));
            btnAdd.addActionListener(e -> {
                String txt = area.getText().trim();
                if (!txt.isEmpty()) {
                    notaService.adicionar(projeto.getId(),
                        usuarioLogado.getId(), usuarioLogado.getNomeCompleto(), txt);
                    auditoriaService.registrar(projeto.getId(), projeto.getNome(),
                        "Nota adicionada", "Por: " + usuarioLogado.getNomeCompleto(), usuarioLogado.getNomeCompleto());
                    area.setText("");
                    recarregarTimeline();
                }
            });
            painelNova.add(new JScrollPane(area), BorderLayout.CENTER);
            painelNova.add(btnAdd, BorderLayout.EAST);
            p.add(painelNova, BorderLayout.SOUTH);
        }

        return p;
    }

    private JPanel criarPainelAuditoria() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 10, 10, 10));

        String[] cols = {"Data/Hora", "Acao", "Detalhes", "Autor"};
        Object[][] dados;
        List<Auditoria> aud = auditoriaService.listarPorProjeto(projeto.getId());
        dados = new Object[aud.size()][4];
        for (int i = 0; i < aud.size(); i++) {
            dados[i][0] = aud.get(i).getDataHora();
            dados[i][1] = aud.get(i).getAcao();
            dados[i][2] = aud.get(i).getDetalhes();
            dados[i][3] = aud.get(i).getAutorNome();
        }

        JTable tblAud = new JTable(dados, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAud.setRowHeight(26);
        tblAud.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tblAud.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        if (dados.length == 0) {
            p.add(new JLabel("Nenhum registro de auditoria ainda.", SwingConstants.CENTER), BorderLayout.CENTER);
        } else {
            p.add(new JScrollPane(tblAud), BorderLayout.CENTER);
        }
        return p;
    }

    private void recarregarTimeline() {
        painelTimeline.removeAll();
        List<Nota> notas = notaService.listarPorProjeto(projeto.getId());
        boolean podeEditar = projeto.getStatus() != StatusProjeto.CONCLUIDO
                && projeto.getStatus() != StatusProjeto.CANCELADO;

        if (notas.isEmpty()) {
            JLabel vazio = new JLabel("  Nenhuma nota ainda.", SwingConstants.CENTER);
            vazio.setForeground(Color.GRAY);
            vazio.setAlignmentX(Component.CENTER_ALIGNMENT);
            painelTimeline.add(vazio);
        } else {
            for (Nota n : notas) {
                painelTimeline.add(criarCard(n, podeEditar));
                painelTimeline.add(Box.createVerticalStrut(6));
            }
        }
        painelTimeline.revalidate();
        painelTimeline.repaint();
    }

    private JPanel criarCard(Nota nota, boolean podeEditar) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(70, 130, 220)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        // Linha do autor
        JPanel linhaAutor = new JPanel(new BorderLayout());
        linhaAutor.setOpaque(false);

        StringBuilder infoAutor = new StringBuilder();
        infoAutor.append(nota.getAutorNome()).append("   •   ").append(nota.getData());
        if (nota.isEditada()) {
            infoAutor.append("   [Editado por ").append(nota.getEditadaPorNome())
                     .append(" em ").append(nota.getDataEdicao()).append("]");
        }

        JLabel lblAutor = new JLabel(infoAutor.toString());
        lblAutor.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblAutor.setForeground(new Color(70, 90, 140));
        linhaAutor.add(lblAutor, BorderLayout.WEST);

        // Botao lapís (so para o autor ou admin/gerente, em projetos ativos)
        boolean ehAutor = nota.getAutorId().equals(usuarioLogado.getId());
        boolean podeEditarNota = podeEditar && (ehAutor
            || usuarioLogado.getPerfil() == br.gestao.enums.PerfilUsuario.ADMINISTRADOR
            || usuarioLogado.getPerfil() == br.gestao.enums.PerfilUsuario.GERENTE);

        if (podeEditarNota) {
            JButton btnEditar = new JButton("Editar");
            btnEditar.setFont(new Font("SansSerif", Font.PLAIN, 11));
            btnEditar.setFocusPainted(false);
            btnEditar.setMargin(new Insets(2, 6, 2, 6));
            btnEditar.addActionListener(e -> {
                String novoTexto = JOptionPane.showInputDialog(this,
                    "Editar nota:", nota.getTexto());
                if (novoTexto != null && !novoTexto.isBlank()) {
                    notaService.editar(nota.getId(), novoTexto, usuarioLogado.getNomeCompleto());
                    auditoriaService.registrar(projeto.getId(), projeto.getNome(),
                        "Nota editada", "Por: " + usuarioLogado.getNomeCompleto(), usuarioLogado.getNomeCompleto());
                    recarregarTimeline();
                }
            });
            linhaAutor.add(btnEditar, BorderLayout.EAST);
        }

        // Texto da nota com quebra de linha
        JTextArea txtNota = new JTextArea(nota.getTexto());
        txtNota.setLineWrap(true); txtNota.setWrapStyleWord(true);
        txtNota.setEditable(false); txtNota.setOpaque(false);
        txtNota.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtNota.setBorder(null);

        card.add(linhaAutor, BorderLayout.NORTH);
        card.add(txtNota, BorderLayout.CENTER);
        return card;
    }
}

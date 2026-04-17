package br.gestao.ui;

import br.gestao.enums.PerfilUsuario;
import br.gestao.model.Usuario;
import br.gestao.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.util.List;

/**
 * Painel de gerenciamento de usuarios (apenas Administrador).
 * - CPF com mascara 000.000.000-00
 * - Campos obrigatorios validados
 * - Protecao de exclusao por perfil
 */
public class UsuarioPanel extends JPanel {

    private final UsuarioService service;
    private final Usuario usuarioLogado;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public UsuarioPanel(Usuario usuarioLogado) {
        this.service = new UsuarioService();
        this.usuarioLogado = usuarioLogado;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        criarTabela();
        criarBotoes();
        carregar();
    }

    private void criarTabela() {
        String[] cols = {"ID", "Nome", "CPF", "E-mail", "Cargo", "Login", "Perfil"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    private void criarBotoes() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnNovo   = new JButton("+ Novo Usuario");
        JButton btnEditar = new JButton("Editar");
        JButton btnRem    = new JButton("Remover");
        JButton btnAtt    = new JButton("Atualizar");

        btnNovo.addActionListener(e -> dialogCadastro(null));
        btnEditar.addActionListener(e -> editarSelecionado());
        btnRem.addActionListener(e -> removerSelecionado());
        btnAtt.addActionListener(e -> carregar());

        p.add(btnNovo); p.add(btnEditar); p.add(btnRem); p.add(btnAtt);
        add(p, BorderLayout.SOUTH);
    }

    private void carregar() {
        modeloTabela.setRowCount(0);
        for (Usuario u : service.listarTodos()) {
            modeloTabela.addRow(new Object[]{
                u.getId(), u.getNomeCompleto(), u.getCpf(),
                u.getEmail(), u.getCargo(), u.getLogin(),
                u.getPerfil().getDescricao()
            });
        }
    }

    private void editarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um usuario."); return; }
        String id = (String) modeloTabela.getValueAt(linha, 0);
        service.listarTodos().stream().filter(u -> u.getId().equals(id))
            .findFirst().ifPresent(this::dialogCadastro);
    }

    // ── Regras de exclusao ──────────────────────────────────────────────────
    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this, "Selecione um usuario."); return; }

        String id        = (String) modeloTabela.getValueAt(linha, 0);
        String perfilStr = (String) modeloTabela.getValueAt(linha, 6);

        PerfilUsuario perfilAlvo = PerfilUsuario.ADMINISTRADOR;
        for (PerfilUsuario p : PerfilUsuario.values()) {
            if (p.getDescricao().equals(perfilStr)) { perfilAlvo = p; break; }
        }

        // Colaborador nao pode apagar ninguem
        if (usuarioLogado.getPerfil() == PerfilUsuario.COLABORADOR) {
            JOptionPane.showMessageDialog(this, "Colaboradores nao podem remover usuarios.");
            return;
        }
        // Ninguem pode apagar a si mesmo
        if (id.equals(usuarioLogado.getId())) {
            JOptionPane.showMessageDialog(this, "Voce nao pode remover seu proprio perfil.");
            return;
        }
        // Gerente nao pode apagar Admin nem outro Gerente
        if (usuarioLogado.getPerfil() == PerfilUsuario.GERENTE) {
            if (perfilAlvo == PerfilUsuario.ADMINISTRADOR || perfilAlvo == PerfilUsuario.GERENTE) {
                JOptionPane.showMessageDialog(this,
                    "Gerentes so podem remover Colaboradores.");
                return;
            }
        }

        int ok = JOptionPane.showConfirmDialog(this,
            "Confirmar remocao do usuario selecionado?", "Remover", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { service.remover(id); carregar(); }
    }

    // ── Dialog de cadastro / edicao ─────────────────────────────────────────
    private void dialogCadastro(Usuario existente) {
        boolean editando = existente != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            editando ? "Editar Usuario" : "Novo Usuario", true);
        dialog.setSize(430, 460);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNome  = new JTextField(editando ? existente.getNomeCompleto() : "", 18);
        JTextField fCpf   = criarCampoCPF(editando ? existente.getCpf() : "");
        JTextField fEmail = new JTextField(editando ? existente.getEmail() : "", 18);
        JTextField fCargo = new JTextField(editando ? existente.getCargo() : "", 18);
        JTextField fLogin = new JTextField(editando ? existente.getLogin() : "", 18);
        JPasswordField fSenha = new JPasswordField(18);
        JComboBox<PerfilUsuario> comboPerfil = new JComboBox<>(PerfilUsuario.values());
        if (editando) comboPerfil.setSelectedItem(existente.getPerfil());

        // Rotulos com * para obrigatorios
        String[] rotulos = {
            "Nome completo *:", "CPF:", "E-mail *:", "Cargo:",
            "Login *:", "Senha *:", "Perfil *:"
        };
        Component[] campos = {fNome, fCpf, fEmail, fCargo, fLogin, fSenha, comboPerfil};

        for (int i = 0; i < rotulos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.gridwidth = 1;
            JLabel lbl = new JLabel(rotulos[i]);
            if (rotulos[i].contains("*")) lbl.setForeground(new Color(160, 40, 40));
            dialog.add(lbl, gbc);
            gbc.gridx = 1;
            dialog.add(campos[i], gbc);
        }

        if (editando) {
            JLabel hint = new JLabel("(deixe senha em branco para manter)");
            hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);
            gbc.gridx = 0; gbc.gridy = rotulos.length; gbc.gridwidth = 2;
            dialog.add(hint, gbc);
        }

        JButton btnSalvar = new JButton("Salvar");
        gbc.gridx = 0; gbc.gridy = rotulos.length + 1; gbc.gridwidth = 2;
        dialog.add(btnSalvar, gbc);

        btnSalvar.addActionListener(e -> {
            // Validacao de campos obrigatorios
            String nome  = fNome.getText().trim();
            String email = fEmail.getText().trim();
            String login = fLogin.getText().trim();
            String senha = new String(fSenha.getPassword()).trim();

            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nome completo e obrigatorio."); return;
            }
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "E-mail e obrigatorio."); return;
            }
            if (login.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Login e obrigatorio."); return;
            }
            if (!editando && senha.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Senha e obrigatoria."); return;
            }
            if (editando && senha.isEmpty()) senha = existente.getSenha(); // manter

            String res;
            if (editando) {
                existente.setNomeCompleto(nome);
                existente.setCpf(fCpf.getText());
                existente.setEmail(email);
                existente.setCargo(fCargo.getText());
                existente.setLogin(login);
                existente.setSenha(senha);
                existente.setPerfil((PerfilUsuario) comboPerfil.getSelectedItem());
                res = service.atualizar(existente);
            } else {
                res = service.cadastrar(nome, fCpf.getText(), email,
                    fCargo.getText(), login, senha,
                    (PerfilUsuario) comboPerfil.getSelectedItem());
            }

            JOptionPane.showMessageDialog(dialog, res);
            if (!res.startsWith("Erro")) { carregar(); dialog.dispose(); }
        });

        dialog.setVisible(true);
    }

    // ── Campo CPF com mascara 000.000.000-00 ───────────────────────────────
    private JTextField criarCampoCPF(String valorInicial) {
        JTextField campo = new JTextField(18);
        campo.setToolTipText("000.000.000-00");
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new MascaraCPF());
        campo.setText(valorInicial);
        return campo;
    }

    static class MascaraCPF extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String s, AttributeSet a) throws BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.insert(offset, s == null ? "" : s);
            aplicar(fb, sb.toString(), a);
        }
        @Override
        public void replace(FilterBypass fb, int offset, int len, String s, AttributeSet a) throws BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.replace(offset, offset + len, s == null ? "" : s);
            aplicar(fb, sb.toString(), a);
        }
        @Override
        public void remove(FilterBypass fb, int offset, int len) throws BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.delete(offset, offset + len);
            aplicar(fb, sb.toString(), null);
        }
        private void aplicar(FilterBypass fb, String input, AttributeSet a) throws BadLocationException {
            String d = input.replaceAll("[^0-9]", "");
            if (d.length() > 11) d = d.substring(0, 11);
            StringBuilder r = new StringBuilder();
            for (int i = 0; i < d.length(); i++) {
                if (i == 3 || i == 6) r.append('.');
                else if (i == 9)      r.append('-');
                r.append(d.charAt(i));
            }
            fb.replace(0, fb.getDocument().getLength(), r.toString(), a);
        }
    }
}

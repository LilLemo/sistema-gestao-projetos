package br.gestao.ui;

import br.gestao.enums.PerfilUsuario;
import br.gestao.model.Usuario;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal ap\u00f3s o login.
 */
public class MainFrame extends JFrame {

    private final Usuario usuarioLogado;

    public MainFrame(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        configurarJanela();
        criarComponentes();
    }

    private void configurarJanela() {
        setTitle("Gest\u00e3o de Projetos \u2014 " + usuarioLogado.getNomeCompleto()
                + " [" + usuarioLogado.getPerfil().getDescricao() + "]");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void criarComponentes() {
        JPanel barraTop = new JPanel(new BorderLayout());
        barraTop.setBackground(new Color(30, 40, 60));
        barraTop.setPreferredSize(new Dimension(950, 48));

        JLabel lblBemVindo = new JLabel("  Bem-vindo(a), " + usuarioLogado.getNomeCompleto()
                + "   [" + usuarioLogado.getPerfil().getDescricao() + "]");
        lblBemVindo.setForeground(Color.WHITE);
        lblBemVindo.setFont(new Font("SansSerif", Font.BOLD, 14));
        barraTop.add(lblBemVindo, BorderLayout.WEST);

        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        barraTop.add(btnSair, BorderLayout.EAST);
        add(barraTop, BorderLayout.NORTH);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.BOLD, 13));
        abas.addTab("Projetos", new ProjetoPanel(usuarioLogado));
        abas.addTab("Equipes", new EquipePanel(usuarioLogado));
        if (usuarioLogado.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
            abas.addTab("Usu\u00e1rios", new UsuarioPanel(usuarioLogado));
        }
        add(abas, BorderLayout.CENTER);
    }
}

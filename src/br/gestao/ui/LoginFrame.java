package br.gestao.ui;

import br.gestao.enums.PerfilUsuario;
import br.gestao.model.Usuario;
import br.gestao.service.UsuarioService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

/**
 * Tela de login do sistema.
 */
public class LoginFrame extends JFrame {

    private final UsuarioService usuarioService = new UsuarioService();
    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JLabel labelMensagem;

    public LoginFrame() {
        configurarJanela();
        criarComponentes();
        criarAdminPadrao();
    }

    private void configurarJanela() {
        setTitle("Sistema de Gest\u00e3o de Projetos");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(30, 40, 60));
    }

    private void criarComponentes() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Gest\u00e3o de Projetos", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titulo, gbc);

        JLabel sub = new JLabel("Fa\u00e7a login para continuar", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(180, 180, 200));
        gbc.gridy = 1;
        add(sub, gbc);

        gbc.gridwidth = 1; gbc.gridy = 2; gbc.gridx = 0;
        JLabel lblLogin = new JLabel("Login:");
        lblLogin.setForeground(Color.WHITE);
        add(lblLogin, gbc);
        campoLogin = new JTextField(15);
        gbc.gridx = 1;
        add(campoLogin, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setForeground(Color.WHITE);
        add(lblSenha, gbc);
        campoSenha = new JPasswordField(15);
        gbc.gridx = 1;
        add(campoSenha, gbc);

        JButton btnEntrar = new JButton("Entrar");
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        add(btnEntrar, gbc);

        labelMensagem = new JLabel("", SwingConstants.CENTER);
        labelMensagem.setForeground(new Color(255, 100, 100));
        gbc.gridy = 5;
        add(labelMensagem, gbc);

        btnEntrar.addActionListener(e -> realizarLogin());
        campoSenha.addActionListener(e -> realizarLogin());
    }

    private void realizarLogin() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());
        Optional<Usuario> opt = usuarioService.autenticar(login, senha);
        if (opt.isPresent()) {
            dispose();
            new MainFrame(opt.get()).setVisible(true);
        } else {
            labelMensagem.setText("Login ou senha inv\u00e1lidos.");
            campoSenha.setText("");
        }
    }

    private void criarAdminPadrao() {
        if (usuarioService.listarTodos().isEmpty()) {
            usuarioService.cadastrar(
                "Administrador Padr\u00e3o", "000.000.000-00",
                "admin@sistema.com", "Administrador",
                "admin", "admin123", PerfilUsuario.ADMINISTRADOR
            );
        }
    }
}

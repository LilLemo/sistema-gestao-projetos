package br.gestao;

import br.gestao.ui.LoginFrame;
import javax.swing.*;

/**
 * Ponto de entrada da aplica\u00e7\u00e3o.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Nimbus indispon\u00edvel: " + e.getMessage());
            }
            new LoginFrame().setVisible(true);
        });
    }
}

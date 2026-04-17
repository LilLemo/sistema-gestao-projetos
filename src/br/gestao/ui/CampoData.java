package br.gestao.ui;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Campo de data com mascara DD/MM/AAAA e calendario popup.
 * Calendario usa um unico GridLayout(7,7) — linha 0 = cabecalho dias da semana,
 * linhas 1-6 = celulas de dias — garantindo alinhamento correto em todos os meses.
 */
public class CampoData extends JPanel {

    private final JTextField campo;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CampoData() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setOpaque(false);

        campo = new JTextField(10);
        campo.setToolTipText("DD/MM/AAAA");
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new MascaraData());

        JButton btnCal = new JButton("...");
        btnCal.setFocusPainted(false);
        btnCal.setPreferredSize(new Dimension(36, campo.getPreferredSize().height));
        btnCal.addActionListener(e -> abrirCalendario());

        add(campo);
        add(Box.createHorizontalStrut(3));
        add(btnCal);
    }

    public String getTexto() {
        String t = campo.getText().trim();
        return t.length() == 10 ? t : LocalDate.now().format(FMT);
    }

    public void setTexto(String texto) {
        campo.setText(texto != null ? texto : "");
    }

    private void abrirCalendario() {
        Window parent = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (parent instanceof Dialog)
            ? new JDialog((Dialog) parent, "Selecionar Data", true)
            : new JDialog((Frame)  parent, "Selecionar Data", true);

        LocalDate inicial = LocalDate.now();
        try {
            String t = campo.getText().trim();
            if (t.length() == 10) inicial = LocalDate.parse(t, FMT);
        } catch (Exception ignored) {}

        dialog.setContentPane(new PainelCalendario(inicial, data -> {
            campo.setText(data.format(FMT));
            dialog.dispose();
        }));
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ── Mascara de data ──────────────────────────────────────────────────────
    static class MascaraData extends DocumentFilter {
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
            if (d.length() > 8) d = d.substring(0, 8);
            StringBuilder r = new StringBuilder();
            for (int i = 0; i < d.length(); i++) {
                if (i == 2 || i == 4) r.append('/');
                r.append(d.charAt(i));
            }
            fb.replace(0, fb.getDocument().getLength(), r.toString(), a);
        }
    }

    // ── Painel calendario ────────────────────────────────────────────────────
    static class PainelCalendario extends JPanel {

        interface SeletorData { void selecionar(LocalDate data); }

        private static final String[] MESES = {
            "Janeiro","Fevereiro","Marco","Abril","Maio","Junho",
            "Julho","Agosto","Setembro","Outubro","Novembro","Dezembro"
        };
        private static final String[] SEMANA = {"Dom","Seg","Ter","Qua","Qui","Sex","Sab"};
        private static final int  CEL_W = 42, CEL_H = 32, GAP = 3;

        private YearMonth mes;
        private final SeletorData callback;
        private final JLabel lblTitulo = new JLabel("", SwingConstants.CENTER);
        // Grid unico 7 linhas x 7 colunas: linha 0 = cabecalho, linhas 1-6 = dias
        private final JPanel grid = new JPanel(new GridLayout(7, 7, GAP, GAP));

        PainelCalendario(LocalDate inicial, SeletorData callback) {
            this.mes = YearMonth.from(inicial);
            this.callback = callback;
            setBackground(Color.WHITE);
            setLayout(new BorderLayout(0, 8));
            setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

            // Navegacao
            JButton prev = botaoNav("<");
            JButton next = botaoNav(">");
            prev.addActionListener(e -> { mes = mes.minusMonths(1); renderizar(); });
            next.addActionListener(e -> { mes = mes.plusMonths(1); renderizar(); });

            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));

            JPanel nav = new JPanel(new BorderLayout(4, 0));
            nav.setBackground(Color.WHITE);
            nav.add(prev, BorderLayout.WEST);
            nav.add(lblTitulo, BorderLayout.CENTER);
            nav.add(next, BorderLayout.EAST);
            add(nav, BorderLayout.NORTH);

            grid.setBackground(Color.WHITE);
            add(grid, BorderLayout.CENTER);

            renderizar();
        }

        private JButton botaoNav(String txt) {
            JButton b = new JButton(txt);
            b.setFont(new Font("SansSerif", Font.BOLD, 13));
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(36, 28));
            return b;
        }

        private void renderizar() {
            lblTitulo.setText(MESES[mes.getMonthValue() - 1] + " " + mes.getYear());
            grid.removeAll();

            // ── Linha 0: cabecalho dias da semana ──
            for (String d : SEMANA) {
                JLabel lbl = new JLabel(d, SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                lbl.setForeground(new Color(60, 90, 160));
                lbl.setPreferredSize(new Dimension(CEL_W, CEL_H - 4));
                grid.add(lbl);
            }

            // ── Linhas 1-6: celulas de dias ──
            // DayOfWeek: Seg=1 ... Dom=7 → coluna Dom=0, Seg=1, ..., Sab=6
            LocalDate primeiro = mes.atDay(1);
            int inicioColuna = primeiro.getDayOfWeek().getValue() % 7; // Dom=0

            // Celulas vazias antes do dia 1
            for (int i = 0; i < inicioColuna; i++) {
                JLabel vazio = new JLabel("");
                vazio.setPreferredSize(new Dimension(CEL_W, CEL_H));
                grid.add(vazio);
            }

            // Botoes dos dias
            LocalDate hoje = LocalDate.now();
            for (int d = 1; d <= mes.lengthOfMonth(); d++) {
                final LocalDate data = mes.atDay(d);
                JButton btn = new JButton(String.valueOf(d));
                btn.setFont(new Font("SansSerif", data.equals(hoje) ? Font.BOLD : Font.PLAIN, 12));
                btn.setPreferredSize(new Dimension(CEL_W, CEL_H));
                btn.setMinimumSize(new Dimension(CEL_W, CEL_H));
                btn.setMaximumSize(new Dimension(CEL_W, CEL_H));
                btn.setFocusPainted(false);
                btn.setMargin(new Insets(0, 0, 0, 0));
                if (data.equals(hoje)) {
                    btn.setForeground(Color.WHITE);
                    btn.setBackground(new Color(60, 120, 210));
                    btn.setOpaque(true);
                }
                btn.addActionListener(e -> callback.selecionar(data));
                grid.add(btn);
            }

            // Preenche restante do grid com labels vazias (total de celulas = 7*6 = 42)
            int totalCelulas = inicioColuna + mes.lengthOfMonth();
            int restante = 42 - totalCelulas; // sempre 42 celulas apos cabecalho
            for (int i = 0; i < restante; i++) {
                JLabel v = new JLabel("");
                v.setPreferredSize(new Dimension(CEL_W, CEL_H));
                grid.add(v);
            }

            grid.revalidate();
            grid.repaint();

            // Redimensiona o dialog pai se necessario
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.pack();
        }
    }
}

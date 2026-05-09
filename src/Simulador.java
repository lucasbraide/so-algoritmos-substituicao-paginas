import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// Janela principal do simulador. Usa Swing.
// Trabalho de SO - Lucas Braide (2526367)
public class Simulador extends JFrame {

    private JTextField campoPaginas;
    private JTextField campoQuadros;
    private JTextArea areaSaida;
    private DefaultTableModel modeloTabela;
    private GraficoBarras grafico;

    public Simulador() {
        super("Simulador de Substituicao de Paginas - Lucas Braide");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(montarTopo(), BorderLayout.NORTH);
        add(montarCentro(), BorderLayout.CENTER);
        add(montarRodape(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
    }


    private JPanel montarTopo() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder("Entrada"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Sequencia de paginas:"), c);

        campoPaginas = new JTextField("7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1");
        c.gridx = 1; c.weightx = 1.0;
        p.add(campoPaginas, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        p.add(new JLabel("Quadros:"), c);

        campoQuadros = new JTextField("3");
        c.gridx = 1; c.weightx = 1.0;
        p.add(campoQuadros, c);

        JButton btn = new JButton("Simular");
        btn.addActionListener(e -> simular());
        c.gridx = 2; c.gridy = 0; c.gridheight = 2; c.weightx = 0;
        p.add(btn, c);

        // dica de uso
        JLabel dica = new JLabel("(separe as paginas por espaco ou virgula)");
        dica.setForeground(Color.GRAY);
        dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 11f));
        c.gridx = 0; c.gridy = 2; c.gridheight = 1; c.gridwidth = 3;
        p.add(dica, c);

        p.setBorder(new EmptyBorder(8, 10, 8, 10));
        return p;
    }


    private JComponent montarCentro() {
        // tabela com os resultados
        modeloTabela = new DefaultTableModel(new Object[]{"Algoritmo", "Faltas de Pagina"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tabela = new JTable(modeloTabela);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setFont(tabela.getFont().deriveFont(Font.BOLD));

        JScrollPane spTabela = new JScrollPane(tabela);
        spTabela.setBorder(new TitledBorder("Resultados"));
        spTabela.setPreferredSize(new Dimension(360, 200));

        grafico = new GraficoBarras();
        JPanel painelGraf = new JPanel(new BorderLayout());
        painelGraf.setBorder(new TitledBorder("Grafico Comparativo"));
        painelGraf.add(grafico, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spTabela, painelGraf);
        split.setResizeWeight(0.35);
        return split;
    }


    private JComponent montarRodape() {
        areaSaida = new JTextArea(7, 60);
        areaSaida.setEditable(false);
        areaSaida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(areaSaida);
        sp.setBorder(new TitledBorder("Saida"));
        return sp;
    }


    // ====== logica do botao ======
    private void simular() {
        int[] paginas;
        int qtdQuadros;

        try {
            paginas = parsePaginas(campoPaginas.getText());
            qtdQuadros = Integer.parseInt(campoQuadros.getText().trim());
            if (qtdQuadros <= 0) throw new NumberFormatException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Entrada invalida. Verifique a sequencia e o numero de quadros.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (paginas.length == 0) {
            JOptionPane.showMessageDialog(this, "Informe pelo menos uma pagina.",
                    "Erro", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fFifo = Algoritmos.fifo(paginas, qtdQuadros);
        int fLru  = Algoritmos.lru(paginas, qtdQuadros);
        int fRel  = Algoritmos.relogio(paginas, qtdQuadros);
        int fOti  = Algoritmos.otimo(paginas, qtdQuadros);

        // atualiza tabela
        modeloTabela.setRowCount(0);
        modeloTabela.addRow(new Object[]{"FIFO", fFifo});
        modeloTabela.addRow(new Object[]{"LRU", fLru});
        modeloTabela.addRow(new Object[]{"Relogio (2a chance)", fRel});
        modeloTabela.addRow(new Object[]{"Otimo", fOti});

        // grafico
        grafico.atualizar(fFifo, fLru, fRel, fOti);

        // saida em texto (igual o exemplo do enunciado)
        StringBuilder sb = new StringBuilder();
        sb.append("Sequencia: ");
        for (int i = 0; i < paginas.length; i++) {
            sb.append(paginas[i]);
            if (i < paginas.length - 1) sb.append(" ");
        }
        sb.append("\nQuadros: ").append(qtdQuadros).append("\n\n");
        sb.append("- Metodo 1 (FIFO)    - ").append(fFifo).append(" faltas de pagina\n");
        sb.append("- Metodo 2 (LRU)     - ").append(fLru).append(" faltas de pagina\n");
        sb.append("- Metodo 3 (Relogio) - ").append(fRel).append(" faltas de pagina\n");
        sb.append("- Metodo 4 (Otimo)   - ").append(fOti).append(" faltas de pagina\n");
        areaSaida.setText(sb.toString());
    }


    // converte a string do campo em array de int. aceita espaco e virgula.
    private int[] parsePaginas(String txt) {
        String limpo = txt.trim().replace(",", " ").replaceAll("\\s+", " ");
        if (limpo.isEmpty()) return new int[0];

        String[] tokens = limpo.split(" ");
        ArrayList<Integer> lista = new ArrayList<>();
        for (String t : tokens) {
            lista.add(Integer.parseInt(t));
        }
        int[] arr = new int[lista.size()];
        for (int i = 0; i < lista.size(); i++) arr[i] = lista.get(i);
        return arr;
    }


    // ====== main ======
    public static void main(String[] args) {
        // se rodar com argumentos via terminal, nao abre a GUI - usa modo texto
        if (args.length > 0) {
            modoTerminal(args);
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new Simulador().setVisible(true));
    }


    // modo terminal: java Simulador <quadros> <p1> <p2> <p3> ...
    private static void modoTerminal(String[] args) {
        try {
            int qtdQuadros = Integer.parseInt(args[0]);
            int[] paginas = new int[args.length - 1];
            for (int i = 1; i < args.length; i++) {
                paginas[i - 1] = Integer.parseInt(args[i]);
            }

            System.out.println("Sequencia: " + String.join(" ",
                    java.util.Arrays.stream(paginas).mapToObj(String::valueOf).toArray(String[]::new)));
            System.out.println("Quadros: " + qtdQuadros);
            System.out.println();
            System.out.println("- Metodo 1 (FIFO)    - " + Algoritmos.fifo(paginas, qtdQuadros) + " faltas de pagina");
            System.out.println("- Metodo 2 (LRU)     - " + Algoritmos.lru(paginas, qtdQuadros) + " faltas de pagina");
            System.out.println("- Metodo 3 (Relogio) - " + Algoritmos.relogio(paginas, qtdQuadros) + " faltas de pagina");
            System.out.println("- Metodo 4 (Otimo)   - " + Algoritmos.otimo(paginas, qtdQuadros) + " faltas de pagina");
        } catch (Exception e) {
            System.out.println("Uso: java Simulador <qtdQuadros> <p1> <p2> ... <pn>");
            System.out.println("Ex:  java Simulador 3 7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1");
        }
    }
}

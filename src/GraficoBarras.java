import javax.swing.*;
import java.awt.*;

// Painel custom pra desenhar o grafico de barras comparando os algoritmos.
// Eu nao quis usar JFreeChart pra nao precisar de jar externo, entao desenhei
// na mao mesmo com Graphics2D.
public class GraficoBarras extends JPanel {

    private String[] nomes = {"FIFO", "LRU", "Relogio", "Otimo"};
    private int[] valores = {0, 0, 0, 0};

    public GraficoBarras() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 320));
    }

    public void atualizar(int fifo, int lru, int relogio, int otimo) {
        valores[0] = fifo;
        valores[1] = lru;
        valores[2] = relogio;
        valores[3] = otimo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int largura = getWidth();
        int altura = getHeight();

        int margemEsq = 50;
        int margemDir = 30;
        int margemTopo = 40;
        int margemBase = 50;

        int areaW = largura - margemEsq - margemDir;
        int areaH = altura - margemTopo - margemBase;

        // titulo
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Comparativo de Faltas de Pagina", margemEsq, 22);

        // descobre o maior valor pra escalar
        int max = 1;
        for (int v : valores) if (v > max) max = v;

        // eixos
        g2.setColor(Color.GRAY);
        g2.drawLine(margemEsq, margemTopo, margemEsq, margemTopo + areaH);
        g2.drawLine(margemEsq, margemTopo + areaH, margemEsq + areaW, margemTopo + areaH);

        // marcacoes do eixo Y (4 linhas)
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i <= 4; i++) {
            int y = margemTopo + areaH - (areaH * i / 4);
            int valor = max * i / 4;
            g2.setColor(new Color(220, 220, 220));
            g2.drawLine(margemEsq, y, margemEsq + areaW, y);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.valueOf(valor), 15, y + 4);
        }

        // barras
        int n = valores.length;
        int espacoBarra = areaW / n;
        int largBarra = (int) (espacoBarra * 0.55);

        Color[] cores = {
            new Color(231, 76, 60),   // vermelho - FIFO
            new Color(52, 152, 219),  // azul - LRU
            new Color(46, 204, 113),  // verde - Relogio
            new Color(241, 196, 15)   // amarelo - Otimo
        };

        for (int i = 0; i < n; i++) {
            int hBarra = (int) ((double) valores[i] / max * areaH);
            int x = margemEsq + i * espacoBarra + (espacoBarra - largBarra) / 2;
            int y = margemTopo + areaH - hBarra;

            g2.setColor(cores[i]);
            g2.fillRect(x, y, largBarra, hBarra);

            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, largBarra, hBarra);

            // valor em cima da barra
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String txt = String.valueOf(valores[i]);
            int txtW = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, x + (largBarra - txtW) / 2, y - 5);

            // nome embaixo
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            int nomeW = g2.getFontMetrics().stringWidth(nomes[i]);
            g2.drawString(nomes[i], x + (largBarra - nomeW) / 2, margemTopo + areaH + 18);
        }
    }
}

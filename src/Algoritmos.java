import java.util.ArrayList;
import java.util.LinkedList;

// Classe com os 4 algoritmos de substituicao de paginas
// Trabalho de Sistemas Operacionais - Lucas Braide (2526367)
public class Algoritmos {

    // ====== FIFO ======
    // primeiro que entra, primeiro que sai. uso uma fila simples.
    public static int fifo(int[] paginas, int qtdQuadros) {
        LinkedList<Integer> fila = new LinkedList<>();
        int faltas = 0;

        for (int i = 0; i < paginas.length; i++) {
            int pag = paginas[i];

            if (!fila.contains(pag)) {
                // deu falta de pagina
                faltas++;
                if (fila.size() == qtdQuadros) {
                    fila.removeFirst(); // tira o mais antigo
                }
                fila.addLast(pag);
            }
            // se ja tava na memoria, nao faz nada (no FIFO nao importa o uso)
        }

        return faltas;
    }


    // ====== LRU ======
    // remove o que foi usado ha mais tempo
    // ideia: cada vez que uso, jogo pro final da lista. o do inicio eh o mais antigo
    public static int lru(int[] paginas, int qtdQuadros) {
        ArrayList<Integer> memoria = new ArrayList<>();
        int faltas = 0;

        for (int p : paginas) {
            int idx = memoria.indexOf(p);

            if (idx == -1) {
                faltas++;
                if (memoria.size() == qtdQuadros) {
                    memoria.remove(0); // o menos recentemente usado ta no inicio
                }
                memoria.add(p);
            } else {
                // ja tava na memoria, atualiza a posicao (move pro final)
                memoria.remove(idx);
                memoria.add(p);
            }
        }

        return faltas;
    }


    // ====== RELOGIO (segunda chance) ======
    // lista circular + bit de referencia
    public static int relogio(int[] paginas, int qtdQuadros) {
        int[] quadros = new int[qtdQuadros];
        int[] bitRef = new int[qtdQuadros];
        // -1 indica quadro vazio
        for (int i = 0; i < qtdQuadros; i++) quadros[i] = -1;

        int ponteiro = 0;
        int faltas = 0;

        for (int p : paginas) {

            // verifica se a pagina ja esta em algum quadro
            boolean achou = false;
            for (int i = 0; i < qtdQuadros; i++) {
                if (quadros[i] == p) {
                    bitRef[i] = 1; // marca como referenciada
                    achou = true;
                    break;
                }
            }

            if (achou) continue;

            // nao achou -> falta de pagina
            faltas++;

            // procura uma vitima: anda no relogio ate achar bit = 0
            while (true) {
                if (quadros[ponteiro] == -1) {
                    // quadro vazio, usa direto
                    quadros[ponteiro] = p;
                    bitRef[ponteiro] = 1;
                    ponteiro = (ponteiro + 1) % qtdQuadros;
                    break;
                }

                if (bitRef[ponteiro] == 0) {
                    // substitui essa
                    quadros[ponteiro] = p;
                    bitRef[ponteiro] = 1;
                    ponteiro = (ponteiro + 1) % qtdQuadros;
                    break;
                } else {
                    // dou uma segunda chance: zera o bit e avanca
                    bitRef[ponteiro] = 0;
                    ponteiro = (ponteiro + 1) % qtdQuadros;
                }
            }
        }

        return faltas;
    }


    // ====== OTIMO ======
    // olha pro futuro e remove a pagina que vai demorar mais pra ser usada
    // (ou que nunca mais vai ser usada)
    public static int otimo(int[] paginas, int qtdQuadros) {
        ArrayList<Integer> memoria = new ArrayList<>();
        int faltas = 0;

        for (int i = 0; i < paginas.length; i++) {
            int pag = paginas[i];

            if (memoria.contains(pag)) continue;

            faltas++;

            if (memoria.size() < qtdQuadros) {
                memoria.add(pag);
            } else {
                // preciso decidir quem sai. olho o futuro de cada pagina na memoria
                int indiceVitima = -1;
                int maisDistante = -1;

                for (int j = 0; j < memoria.size(); j++) {
                    int proxUso = proximoUso(paginas, i + 1, memoria.get(j));

                    if (proxUso == -1) {
                        // essa pagina nunca mais vai ser usada -> tira ela na hora
                        indiceVitima = j;
                        break;
                    }

                    if (proxUso > maisDistante) {
                        maisDistante = proxUso;
                        indiceVitima = j;
                    }
                }

                memoria.set(indiceVitima, pag);
            }
        }

        return faltas;
    }

    // helper do otimo: procura a proxima posicao onde a pagina aparece
    private static int proximoUso(int[] paginas, int inicio, int alvo) {
        for (int k = inicio; k < paginas.length; k++) {
            if (paginas[k] == alvo) return k;
        }
        return -1; // nao aparece mais
    }
}

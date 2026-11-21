import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Jogador {

    int x;
    int y;

    int largura = 40;
    int altura = 60;

    int velocidadeY = 0;

    boolean noChao = true;

    int vidas = 5;

    int direcao = 1;

    public Jogador(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void moverEsquerda() {
        x -= 5;
        direcao = -1;

        if (x < 0) {
            x = 0;
        }
    }

    public void moverDireita() {
        x += 5;
        direcao = 1;

        if (x > 960) {
            x = 960;
        }
    }

    public void pular() {

        if (noChao) {

            velocidadeY = -15;
            noChao = false;
        }
    }

    public void atualizar() {

        y += velocidadeY;

        velocidadeY += 1;

        if (y >= 440) {

            y = 440;
            velocidadeY = 0;
            noChao = true;
        }
    }

    public void desenhar(Graphics g) {

        // Corpo
        g.setColor(Color.BLUE);
        g.fillRect(x, y, largura, altura);

        // Cabeça
        g.setColor(Color.ORANGE);
        g.fillOval(x + 8, y - 20, 24, 24);

        // Rodo
        g.setColor(Color.GRAY);

        if (direcao == 1) {

            g.fillRect(x + 40, y + 20, 35, 6);
            g.fillRect(x + 70, y + 10, 5, 30);

        } else {

            g.fillRect(x - 35, y + 20, 35, 6);
            g.fillRect(x - 35, y + 10, 5, 30);
        }
    }

    public Rectangle getBounds() {

        return new Rectangle(
                x,
                y,
                largura,
                altura
        );
    }

    public void perderVida() {

        if (vidas > 0) {

            vidas--;
        }
    }

    public void ganharVida() {

        if (vidas < 5) {

            vidas++;
        }
    }

    public boolean estaVivo() {

        return vidas > 0;
    }
}
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Boss {

    int x;
    int y;

    int largura = 120;
    int altura = 120;

    int vida = 20;

    boolean vivo = true;

    int velocidadeY = 0;
    boolean noChao = true;

    int contadorPulo = 0;

    public Boss(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void atualizar(int jogadorX) {

        // Movimento horizontal
        if (x < jogadorX) {
            x++;
        }

        if (x > jogadorX) {
            x--;
        }

        // Contador do pulo
        contadorPulo++;

        if (contadorPulo >= 120 && noChao) {
            velocidadeY = -18;
            noChao = false;
            contadorPulo = 0;
        }

        // Gravidade
        y += velocidadeY;
        velocidadeY++;

        // Chão
        if (y >= 380) {
            y = 380;
            velocidadeY = 0;
            noChao = true;
        }
    }

    public void desenhar(Graphics g) {

        if (!vivo) return;

        // Corpo
        g.setColor(Color.GREEN);
        g.fillOval(x, y, largura, altura);

        // Olhos
        g.setColor(Color.WHITE);
        g.fillOval(x + 20, y + 25, 25, 25);
        g.fillOval(x + 75, y + 25, 25, 25);

        g.setColor(Color.BLACK);
        g.fillOval(x + 28, y + 32, 10, 10);
        g.fillOval(x + 83, y + 32, 10, 10);

        // Boca
        g.setColor(Color.BLACK);
        g.fillRect(x + 30, y + 75, 60, 12);

        // Barra de vida
        g.setColor(Color.RED);
        g.fillRect(x, y - 15, largura, 8);

        g.setColor(Color.GREEN);
        g.fillRect(x, y - 15, (largura * vida) / 20, 8);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, largura, altura);
    }

    public void receberDano() {

        vida--;

        if (vida <= 0) {
            vida = 0;
            vivo = false;
        }
    }
}
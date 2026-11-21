import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Inimigo {

    int x;
    int y;

    int largura = 40;
    int altura = 40;

    int velocidade = 1;

    String tipo;

    boolean vivo = true;

    // 15 de vida
    int vida = 15;

    public Inimigo(int x, int y, String tipo) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
    }

    public void atualizar(int jogadorX) {

        if (x < jogadorX) {
            x += velocidade;
        } else if (x > jogadorX) {
            x -= velocidade;
        }
    }

    // Rodo causa 5 de dano
    // 15 de vida / 5 = 3 acertos
    public void receberDano(int dano) {

        vida -= dano;

        if (vida <= 0) {
            vida = 0;
            vivo = false;
        }
    }

    public void desenhar(Graphics g) {

        if (!vivo) return;

        if (tipo.equals("Lixador")) {

            g.setColor(Color.GRAY);
            g.fillRect(x, y, largura, altura);

        } else if (tipo.equals("Cuspidor Verde")) {

            g.setColor(Color.GREEN);
            g.fillOval(x, y, largura, altura);

        } else {

            g.setColor(Color.RED);
            g.fillRect(x, y, largura, altura);
        }
    }

    public Rectangle getBounds() {

        return new Rectangle(x, y, largura, altura);
    }
}
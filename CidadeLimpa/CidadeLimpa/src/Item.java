import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Item {

    int x;
    int y;

    int tamanho = 25;

    boolean coletado = false;

    public Item(int x, int y) {

        this.x = x;
        this.y = y;
    }

    public void desenhar(Graphics g) {

        if (coletado) {
            return;
        }

        g.setColor(Color.WHITE);
        g.fillRect(x, y, tamanho, tamanho);

        g.setColor(Color.BLUE);
        g.drawString("+", x + 8, y + 18);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamanho, tamanho);
    }
}
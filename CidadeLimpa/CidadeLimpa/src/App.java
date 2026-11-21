import javax.swing.JFrame;

public class App {

    public static void main(String[] args) {

        JFrame janela = new JFrame("Cidade Limpa");

        GamePanel jogo = new GamePanel();

        janela.add(jogo);
        janela.setSize(1000, 600);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLocationRelativeTo(null);
        janela.setResizable(false);
        janela.setVisible(true);

        jogo.iniciarJogo();
        jogo.requestFocusInWindow();
    }
}
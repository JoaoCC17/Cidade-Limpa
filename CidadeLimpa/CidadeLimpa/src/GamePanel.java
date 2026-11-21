import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class GamePanel extends JPanel implements KeyListener {

    Jogador jogador;

    ArrayList<Inimigo> inimigos;
    ArrayList<Item> itens;

    Boss boss;

    boolean esquerda = false;
    boolean direita = false;

    boolean atacando = false;

    int fase = 1;

    int invulnerabilidade = 0;

    boolean jogoVencido = false;
    boolean jogoPerdido = false;

    // SABONETE
    boolean saboneteAtivo = false;

    int saboneteX;
    int saboneteY;

    int direcaoSabonete = 1;

    int saboneteVelocidade = 10;

    // FINAL DO JOGO
    boolean encontrouPrefeito = false;
    boolean mostrandoRecompensa = false;
    boolean creditos = false;

    int contadorFinal = 0;
    int creditosY = 620;

    public GamePanel() {

        setFocusable(true);
        addKeyListener(this);

        jogador = new Jogador(100, 440);

        criarFase();

        setBackground(Color.DARK_GRAY);
    }

    public void iniciarJogo() {

        Thread jogo = new Thread(() -> {

            while (true) {

                if (!jogoPerdido) {

                    if (!creditos) {

                        atualizarMovimento();

                        jogador.atualizar();

                        atualizarInimigos();

                        atualizarItens();

                        atualizarBoss();

                        atualizarSabonete();

                        verificarColisoes();

                        if (fase == 4) {
                            verificarFinal();
                        }

                        if (invulnerabilidade > 0) {
                            invulnerabilidade--;
                        }

                    } else {

                        // Créditos descendo
                        creditosY--;

                        if (creditosY < -500) {
                            creditosY = 620;
                        }
                    }
                }

                repaint();

                try {
                    Thread.sleep(16);

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        jogo.start();
    }

    private void atualizarMovimento() {

        // Na fase final o jogador também pode andar
        if (esquerda) {
            jogador.moverEsquerda();
        }

        if (direita) {
            jogador.moverDireita();
        }
    }

    private void criarFase() {

        inimigos = new ArrayList<>();
        itens = new ArrayList<>();

        boss = null;

        saboneteAtivo = false;

        if (fase == 1) {

            inimigos.add(
                    new Inimigo(500, 460, "Lixador")
            );

            inimigos.add(
                    new Inimigo(750, 460, "Cuspidor Verde")
            );

        }

        else if (fase == 2) {

            inimigos.add(
                    new Inimigo(450, 460, "Lixador")
            );

            inimigos.add(
                    new Inimigo(650, 460, "Cuspidor Verde")
            );

            inimigos.add(
                    new Inimigo(850, 460, "Contaminador")
            );

            itens.add(
                    new Item(750, 430)
            );

        }

        else if (fase == 3) {

            boss = new Boss(750, 380);

            itens.add(
                    new Item(300, 430)
            );

        }

        else if (fase == 4) {

            // Fase final sem inimigos
            // O jogador percorre a cidade salva
            jogador.x = 100;
            jogador.y = 440;
        }
    }

    private void atualizarInimigos() {

        for (Inimigo inimigo : inimigos) {

            if (inimigo.vivo) {

                inimigo.atualizar(jogador.x);
            }
        }
    }

    private void atualizarBoss() {

        if (boss != null && boss.vivo) {

            boss.atualizar(jogador.x);
        }
    }

    private void atualizarItens() {

        for (Item item : itens) {

            if (!item.coletado &&
                jogador.getBounds().intersects(item.getBounds())) {

                item.coletado = true;

                jogador.ganharVida();
            }
        }
    }

    private void atualizarSabonete() {

        if (!saboneteAtivo) {
            return;
        }

        // O sabonete mantém a direção original
        saboneteX += saboneteVelocidade * direcaoSabonete;

        Rectangle saboneteBounds =
                new Rectangle(
                        saboneteX,
                        saboneteY,
                        15,
                        15
                );

        for (Inimigo inimigo : inimigos) {

            if (inimigo.vivo &&
                saboneteBounds.intersects(inimigo.getBounds())) {

                // 5 acertos
                inimigo.receberDano(3);

                saboneteAtivo = false;

                verificarVitoria();

                return;
            }
        }

        if (boss != null &&
            boss.vivo &&
            saboneteBounds.intersects(boss.getBounds())) {

            // Boss precisa de 20 acertos
            boss.receberDano();

            saboneteAtivo = false;

            verificarVitoria();

            return;
        }

        if (saboneteX < 0 || saboneteX > 1000) {

            saboneteAtivo = false;
        }
    }

    private void verificarColisoes() {

        if (fase == 4 || fase > 4) {
            return;
        }

        if (invulnerabilidade > 0) {
            return;
        }

        Rectangle jogadorBounds =
                jogador.getBounds();

        for (Inimigo inimigo : inimigos) {

            if (inimigo.vivo &&
                jogadorBounds.intersects(
                        inimigo.getBounds())) {

                jogador.perderVida();

                invulnerabilidade = 180;

                verificarDerrota();

                return;
            }
        }

        if (boss != null &&
            boss.vivo &&
            jogadorBounds.intersects(
                    boss.getBounds())) {

            jogador.perderVida();

            invulnerabilidade = 180;

            verificarDerrota();
        }
    }

    private void atacar() {

        if (atacando ||
            jogoPerdido ||
            creditos) {

            return;
        }

        atacando = true;

        Rectangle ataque;

        if (jogador.direcao == 1) {

            ataque = new Rectangle(
                    jogador.x + jogador.largura,
                    jogador.y + 15,
                    75,
                    30
            );

        } else {

            ataque = new Rectangle(
                    jogador.x - 75,
                    jogador.y + 15,
                    75,
                    30
            );
        }

        for (Inimigo inimigo : inimigos) {

            if (inimigo.vivo &&
                ataque.intersects(
                        inimigo.getBounds())) {

                // 3 acertos
                inimigo.receberDano(5);
            }
        }

        if (boss != null &&
            boss.vivo &&
            ataque.intersects(
                    boss.getBounds())) {

            // 20 acertos
            boss.receberDano();
        }

        verificarVitoria();

        new Thread(() -> {

            try {

                Thread.sleep(150);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            atacando = false;

        }).start();
    }

    private void jogarSabonete() {

        if (saboneteAtivo ||
            jogoPerdido ||
            creditos ||
            fase == 4) {

            return;
        }

        saboneteAtivo = true;

        saboneteX = jogador.x;

        saboneteY = jogador.y + 20;

        // Guarda a direção no momento do lançamento
        direcaoSabonete = jogador.direcao;
    }

    private void verificarVitoria() {

        if (fase == 1 || fase == 2) {

            boolean todosDerrotados = true;

            for (Inimigo inimigo : inimigos) {

                if (inimigo.vivo) {

                    todosDerrotados = false;

                    break;
                }
            }

            if (todosDerrotados) {

                fase++;

                jogador = new Jogador(
                        100,
                        440
                );

                jogador.vidas =
                        Math.max(
                                jogador.vidas,
                                1
                        );

                invulnerabilidade = 180;

                criarFase();
            }
        }

        else if (fase == 3) {

            if (boss != null &&
                !boss.vivo) {

                // Derrotou o Gosmentão!
                // Vai para a fase de comemoração.
                fase = 4;

                jogador = new Jogador(
                        100,
                        440
                );

                jogador.vidas = 5;

                invulnerabilidade = 0;

                criarFase();
            }
        }
    }

    private void verificarFinal() {

        // O jogador chega até o prefeito
        if (jogador.x >= 820 &&
            !encontrouPrefeito) {

            encontrouPrefeito = true;

            mostrandoRecompensa = true;

            contadorFinal = 0;
        }

        if (mostrandoRecompensa) {

            contadorFinal++;

            // Depois de aproximadamente 5 segundos
            if (contadorFinal >= 300) {

                mostrandoRecompensa = false;

                creditos = true;

                creditosY = 620;
            }
        }
    }

    private void verificarDerrota() {

        if (!jogador.estaVivo()) {

            jogoPerdido = true;
        }
    }

    private void reiniciarJogo() {

        fase = 1;

        jogoVencido = false;

        jogoPerdido = false;

        encontrouPrefeito = false;

        mostrandoRecompensa = false;

        creditos = false;

        jogador = new Jogador(
                100,
                440
        );

        invulnerabilidade = 180;

        criarFase();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // =========================
        // FASE FINAL
        // =========================

        if (fase == 4) {

            desenharCidadeFinal(g);

            desenharPessoas(g);

            desenharPrefeito(g);

            jogador.desenhar(g);

            if (mostrandoRecompensa) {

                desenharMensagemRecompensa(g);
            }

            if (creditos) {

                desenharCreditos(g);
            }

            return;
        }

        // =========================
        // CIDADE SUJA
        // =========================

        desenharCidadeSuja(g);

        // ITENS
        for (Item item : itens) {

            item.desenhar(g);
        }

        // INIMIGOS
        for (Inimigo inimigo : inimigos) {

            inimigo.desenhar(g);
        }

        // BOSS
        if (boss != null) {

            boss.desenhar(g);
        }

        // JOGADOR
        jogador.desenhar(g);

        // SABONETE
        if (saboneteAtivo) {

            g.setColor(Color.WHITE);

            g.fillOval(
                    saboneteX,
                    saboneteY,
                    15,
                    15
            );
        }

        desenharInterface(g);

        // ATAQUE DO RODO
        if (atacando) {

            g.setColor(Color.YELLOW);

            if (jogador.direcao == 1) {

                g.fillRect(
                        jogador.x + 40,
                        jogador.y + 20,
                        75,
                        6
                );

            } else {

                g.fillRect(
                        jogador.x - 75,
                        jogador.y + 20,
                        75,
                        6
                );
            }
        }

        // DERROTA
        if (jogoPerdido) {

            desenharDerrota(g);
        }
    }

    // ==================================================
    // CIDADE SUJA
    // ==================================================

    private void desenharCidadeSuja(Graphics g) {

        // Céu
        g.setColor(new Color(130, 130, 130));

        g.fillRect(
                0,
                0,
                getWidth(),
                getHeight()
        );

        // Prédios
        g.setColor(new Color(100, 100, 100));

        g.fillRect(40, 180, 120, 290);
        g.fillRect(190, 120, 140, 350);
        g.fillRect(370, 200, 110, 270);
        g.fillRect(520, 140, 130, 330);
        g.fillRect(690, 190, 110, 280);
        g.fillRect(840, 100, 130, 370);

        // Janelas
        g.setColor(new Color(180, 170, 80));

        for (int x = 55; x < 140; x += 25) {

            for (int y = 200; y < 440; y += 35) {

                g.fillRect(
                        x,
                        y,
                        12,
                        18
                );
            }
        }

        for (int x = 205; x < 310; x += 25) {

            for (int y = 140; y < 440; y += 35) {

                g.fillRect(
                        x,
                        y,
                        12,
                        18
                );
            }
        }

        // Rua
        g.setColor(new Color(50, 50, 50));

        g.fillRect(
                0,
                470,
                1000,
                30
        );

        // Calçada
        g.setColor(new Color(90, 90, 90));

        g.fillRect(
                0,
                500,
                1000,
                100
        );

        // Faixas
        g.setColor(Color.WHITE);

        for (int x = 0; x < 1000; x += 80) {

            g.fillRect(
                    x,
                    482,
                    40,
                    5
            );
        }

        // MUITO LIXO
        desenharLixo(g);
    }

    private void desenharLixo(Graphics g) {

        // Sacos
        g.setColor(Color.BLACK);

        g.fillOval(70, 450, 35, 25);
        g.fillOval(180, 455, 40, 25);
        g.fillOval(340, 450, 35, 25);
        g.fillOval(470, 455, 40, 25);
        g.fillOval(620, 450, 35, 25);
        g.fillOval(800, 450, 45, 25);
        g.fillOval(900, 455, 40, 25);

        // Garrafas
        g.setColor(Color.BLUE);

        g.fillRect(120, 445, 12, 30);
        g.fillRect(270, 440, 12, 35);
        g.fillRect(430, 440, 12, 35);
        g.fillRect(570, 440, 12, 35);
        g.fillRect(730, 440, 12, 35);
        g.fillRect(870, 440, 12, 35);

        // Latas
        g.setColor(Color.LIGHT_GRAY);

        g.fillOval(145, 465, 18, 12);
        g.fillOval(300, 465, 18, 12);
        g.fillOval(400, 460, 18, 12);
        g.fillOval(680, 465, 18, 12);
        g.fillOval(920, 465, 18, 12);

        // Papel
        g.setColor(Color.WHITE);

        g.fillRect(240, 465, 25, 15);
        g.fillRect(520, 460, 25, 15);
        g.fillRect(760, 465, 25, 15);
        g.fillRect(350, 470, 20, 12);

        // Placas de lixo
        g.setColor(Color.RED);

        g.fillRect(20, 430, 35, 20);
        g.fillRect(580, 425, 35, 20);
        g.fillRect(950, 425, 35, 20);
    }

    // ==================================================
    // CIDADE LIMPA
    // ==================================================

    private void desenharCidadeFinal(Graphics g) {

        // Céu azul
        g.setColor(new Color(100, 190, 245));

        g.fillRect(
                0,
                0,
                1000,
                600
        );

        // Prédios limpos
        g.setColor(new Color(190, 190, 190));

        g.fillRect(40, 180, 120, 290);
        g.fillRect(190, 120, 140, 350);
        g.fillRect(370, 200, 110, 270);
        g.fillRect(520, 140, 130, 330);
        g.fillRect(690, 190, 110, 280);
        g.fillRect(840, 100, 130, 370);

        // Janelas
        g.setColor(Color.YELLOW);

        for (int x = 55; x < 140; x += 25) {

            for (int y = 200; y < 440; y += 35) {

                g.fillRect(
                        x,
                        y,
                        12,
                        18
                );
            }
        }

        for (int x = 205; x < 310; x += 25) {

            for (int y = 140; y < 440; y += 35) {

                g.fillRect(
                        x,
                        y,
                        12,
                        18
                );
            }
        }

        // Rua limpa
        g.setColor(new Color(55, 55, 55));

        g.fillRect(
                0,
                470,
                1000,
                30
        );

        // Calçada
        g.setColor(new Color(180, 180, 180));

        g.fillRect(
                0,
                500,
                1000,
                100
        );

        // Faixas
        g.setColor(Color.WHITE);

        for (int x = 0; x < 1000; x += 80) {

            g.fillRect(
                    x,
                    482,
                    40,
                    5
            );
        }

        // Árvores
        desenharArvore(g, 120, 420);
        desenharArvore(g, 350, 420);
        desenharArvore(g, 650, 420);
        desenharArvore(g, 930, 420);

        // Lixeiras
        desenharLixeira(g, 250, 440);
        desenharLixeira(g, 550, 440);
        desenharLixeira(g, 780, 440);
    }

    private void desenharArvore(
            Graphics g,
            int x,
            int y) {

        // Tronco
        g.setColor(new Color(120, 70, 30));

        g.fillRect(
                x + 15,
                y,
                15,
                50
        );

        // Copa
        g.setColor(new Color(30, 150, 50));

        g.fillOval(
                x - 10,
                y - 30,
                50,
                50
        );

        g.fillOval(
                x + 10,
                y - 45,
                50,
                55
        );
    }

    private void desenharLixeira(
            Graphics g,
            int x,
            int y) {

        g.setColor(Color.BLUE);

        g.fillRect(
                x,
                y,
                30,
                40
        );

        g.setColor(Color.BLACK);

        g.fillRect(
                x - 3,
                y - 5,
                36,
                6
        );
    }

    // ==================================================
    // PESSOAS
    // ==================================================

    private void desenharPessoas(Graphics g) {

        desenharPessoa(
                g,
                250,
                430,
                "Obrigado!"
        );

        desenharPessoa(
                g,
                430,
                430,
                "Você salvou a cidade!"
        );

        desenharPessoa(
                g,
                600,
                430,
                "Valeu, Limpinho!"
        );
    }

    private void desenharPessoa(
            Graphics g,
            int x,
            int y,
            String fala) {

        // Corpo
        g.setColor(Color.BLUE);

        g.fillRect(
                x,
                y + 25,
                30,
                45
        );

        // Cabeça
        g.setColor(new Color(230, 180, 140));

        g.fillOval(
                x + 3,
                y,
                24,
                24
        );

        // Pernas
        g.setColor(Color.BLACK);

        g.fillRect(
                x + 5,
                y + 65,
                7,
                20
        );

        g.fillRect(
                x + 18,
                y + 65,
                7,
                20
        );

        // Fala
        g.setColor(Color.BLACK);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        13
                )
        );

        g.drawString(
                fala,
                x - 25,
                y - 10
        );
    }

    // ==================================================
    // PREFEITO
    // ==================================================

    private void desenharPrefeito(Graphics g) {

        int x = 850;
        int y = 400;

        // Corpo
        g.setColor(new Color(40, 60, 120));

        g.fillRect(
                x,
                y + 30,
                40,
                70
        );

        // Cabeça
        g.setColor(new Color(230, 180, 140));

        g.fillOval(
                x + 5,
                y,
                30,
                30
        );

        // Cabelo
        g.setColor(Color.BLACK);

        g.fillRect(
                x + 5,
                y,
                30,
                8
        );

        // Pernas
        g.fillRect(
                x + 7,
                y + 95,
                8,
                20
        );

        g.fillRect(
                x + 25,
                y + 95,
                8,
                20
        );

        // Texto
        g.setColor(Color.BLACK);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        18
                )
        );

        g.drawString(
                "PREFEITO",
                x - 5,
                y - 15
        );
    }

    // ==================================================
    // MENSAGEM DO PREFEITO
    // ==================================================

    private void desenharMensagemRecompensa(Graphics g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        190
                )
        );

        g.fillRect(
                100,
                120,
                800,
                280
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        g.drawString(
                "Prefeito:",
                180,
                175
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        22
                )
        );

        g.drawString(
                "Obrigado por salvar nossa cidade!",
                180,
                220
        );

        g.drawString(
                "Graças a você, as ruas estão limpas",
                180,
                260
        );

        g.drawString(
                "e a população pode viver melhor.",
                180,
                295
        );

        g.setColor(Color.YELLOW);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        25
                )
        );

        g.drawString(
                "Recompensa: Medalha de Herói Ambiental!",
                180,
                350
        );
    }

    // ==================================================
    // CRÉDITOS
    // ==================================================

    private void desenharCreditos(Graphics g) {

        // Fundo escuro transparente
        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        100
                )
        );

        g.fillRect(
                0,
                0,
                1000,
                600
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        42
                )
        );

        centralizarTexto(
                g,
                "FIM DE JOGO",
                creditosY
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        centralizarTexto(
                g,
                "CIDADE LIMPA",
                creditosY + 80
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        22
                )
        );

        centralizarTexto(
                g,
                "Um jogo sobre educação ambiental",
                creditosY + 140
        );

        centralizarTexto(
                g,
                "Desenvolvido em Java",
                creditosY + 190
        );

        centralizarTexto(
                g,
                "Linguagem de Programação Orientada a Objetos",
                creditosY + 240
        );

        centralizarTexto(
                g,
                "APS - Ciência da Computação",
                creditosY + 290
        );

        g.setColor(Color.GREEN);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        26
                )
        );

        centralizarTexto(
                g,
                "Obrigado por jogar!",
                creditosY + 370
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        20
                )
        );

        centralizarTexto(
                g,
                "Cuide da cidade. Cuide do planeta.",
                creditosY + 420
        );
    }

    private void centralizarTexto(
            Graphics g,
            String texto,
            int y) {

        int largura =
                g.getFontMetrics()
                 .stringWidth(texto);

        int x =
                (getWidth() - largura) / 2;

        g.drawString(
                texto,
                x,
                y
        );
    }

    // ==================================================
    // INTERFACE
    // ==================================================

    private void desenharInterface(Graphics g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        150
                )
        );

        g.fillRect(
                0,
                0,
                1000,
                70
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        20
                )
        );

        g.drawString(
                "Cidade Limpa",
                20,
                28
        );

        g.setFont(
                new Font(
                        "Arial",
                        Font.PLAIN,
                        16
                )
        );

        g.drawString(
                "Fase: " + fase,
                20,
                52
        );

        g.drawString(
                "Vidas: " + jogador.vidas,
                130,
                52
        );

        g.drawString(
                "← → mover | ↑ pular | ESPAÇO rodo | F sabonete | R reiniciar",
                280,
                30
        );

        if (fase == 3 &&
            boss != null &&
            boss.vivo) {

            g.drawString(
                    "Gosmentão: " +
                    boss.vida +
                    " HP",
                    700,
                    55
            );
        }
    }

    private void desenharDerrota(Graphics g) {

        g.setColor(
                new Color(
                        0,
                        0,
                        0,
                        190
                )
        );

        g.fillRect(
                0,
                0,
                getWidth(),
                getHeight()
        );

        g.setColor(Color.RED);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        50
                )
        );

        g.drawString(
                "VOCÊ PERDEU!",
                340,
                260
        );

        g.setColor(Color.WHITE);

        g.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        22
                )
        );

        g.drawString(
                "Pressione R para tentar novamente",
                310,
                320
        );
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (e.getKeyCode() ==
                KeyEvent.VK_LEFT) {

            esquerda = true;
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_RIGHT) {

            direita = true;
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_UP) {

            jogador.pular();
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_SPACE) {

            atacar();
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_F) {

            jogarSabonete();
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_R) {

            reiniciarJogo();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getKeyCode() ==
                KeyEvent.VK_LEFT) {

            esquerda = false;
        }

        if (e.getKeyCode() ==
                KeyEvent.VK_RIGHT) {

            direita = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
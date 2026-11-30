import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
public class Interface extends JFrame {

    // BLOCO 1: ATRIBUTOS E VARIÁVEIS
    // Guarda os componentes, imagens, cores e informações usadas pela interface.
    private Jogo jogo;
    private JButton[][] botoes;
    private int dificuldadeAtual;
    private JLabel contadorTentativas;
    private JLabel contadorAcertos;
    private JLabel contadorFaltantes;
    private ImageIcon agua;
    private ImageIcon[] magikarp;
    private ImageIcon[] slowpoke;
    private ImageIcon[] vaporeon;
    private ImageIcon[] dragonair;
    private ImageIcon[] gyarados;
    private ImageIcon erro;
    private final Color AZUL_ESCURO = new Color(23, 43, 77);
    private final Color VERMELHO = new Color(230, 57, 70);
    private final Color BRANCO = Color.WHITE;
    private final String LOGO = "logoPokemon.png";
    private final String MAGIKARP = "128.png";
    private final String POKEBOLA = "pokebola.png";
    private Cursor cursorPokebola;
    private final List<String> arquivosFaltando = new ArrayList<>();
    private File pastaImagens;
    private boolean pastaProcurada = false;

    // BLOCO 2: CONSTRUTOR E INICIALIZAÇÃO
    // Prepara a janela, carrega os recursos visuais e abre o menu inicial.
    public Interface() {
        setTitle("Pokemon - Batalha Naval");
        setSize(600, 650);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        agua = carregarIcone("agua.png");
        magikarp = dividirImagem("magikarp1.png", 1);
        slowpoke = dividirImagem("Slowpoke2.png", 2);
        vaporeon = dividirImagem("Vaporeon3.png", 3);
        dragonair = dividirImagem("Dragonier4.png", 4);
        gyarados = dividirImagem("Gyrados5.png", 5);
        erro = carregarIcone("X.png");
        configurarCursorPokebola();
        mostrarMenuInicial();
        avisarArquivosFaltando();
    }
    // BLOCO 3: LOCALIZAÇÃO E CARREGAMENTO DE IMAGENS
    // Procura a pasta de imagens, localiza os arquivos e carrega seus conteúdos.
    private String normalizar(String texto) {
        return Normalizer.normalize( texto, Normalizer.Form.NFC ).toLowerCase();
    }
    private File descobrirPastaImagens() {
        if (pastaProcurada) {
            return pastaImagens;
        }
        pastaProcurada = true;
        String[] bases = {
            "src", ".", "..", "../src", "bin"
        };
        for (String base : bases) {
            File dirBase = new File(base);
            File[] filhos = dirBase.listFiles();
            if (filhos == null) {
                continue;
            }
            for (File filho : filhos) {
                if (filho.isDirectory() && filho.getName().equalsIgnoreCase("imagens")) {
                    pastaImagens = filho;
                    return pastaImagens;
                }
            }
        }
        return null;
    }
    private File localizarArquivo(String nome) {
        File pasta = descobrirPastaImagens();
        if (pasta == null) {
            return null;
        }
        File[] arquivos = pasta.listFiles();
        if (arquivos == null) {
            return null;
        }
        String alvo = normalizar(nome);
        for (File arquivo : arquivos) {
            if (arquivo.isFile() && normalizar(arquivo.getName()).equals(alvo)) {
                return arquivo;
            }
        }
        return null;
    }
    private BufferedImage carregarImagem(String nome) {
        try {
            File arquivo = localizarArquivo(nome);
            if (arquivo != null) {
                BufferedImage img = ImageIO.read(arquivo);
                if (img != null) {
                    return img;
                }
            }
            String[] caminhos = {
                "/imagens/" + nome, "/Imagens/" + nome
            }
            ;
            for (String caminho : caminhos) {
                try (InputStream in = getClass().getResourceAsStream(caminho)) {
                    if (in != null) {
                        BufferedImage img = ImageIO.read(in);
                        if (img != null) {
                            return img;
                        }
                    }
                }
            }
        }
        catch (IOException e) {
            // Registra o arquivo como não encontrado.
        }
        if (!arquivosFaltando.contains(nome)) {
            arquivosFaltando.add(nome);
        }
        return null;
    }
    private ImageIcon carregarIcone(String nome) {
        BufferedImage img = carregarImagem(nome);
        if (img == null) {
            return null;
        }
        return new ImageIcon(img);
    }
    private void avisarArquivosFaltando() {
        if (arquivosFaltando.isEmpty()) {
            return;
        }
        StringBuilder mensagem = new StringBuilder();
        mensagem.append( "Não foi possível encontrar estas imagens:\n\n" );
        for (String nome : arquivosFaltando) {
            mensagem.append(" - ") .append(nome) .append("\n");
        }
        mensagem.append("\nPasta de execução:\n") .append(new File(".").getAbsolutePath());
        mensagem.append("\n\nPasta de imagens encontrada:\n") .append(pastaImagens != null ? pastaImagens.getAbsolutePath() : "(nenhuma)");
        JOptionPane.showMessageDialog( this, mensagem.toString(), "Imagens não encontradas", JOptionPane.WARNING_MESSAGE );
    }
    private void configurarCursorPokebola() {
        try {
            BufferedImage imagem = carregarImagem(POKEBOLA);
            if (imagem == null) return;
            cursorPokebola = Toolkit.getDefaultToolkit().createCustomCursor( imagem.getScaledInstance(32, 32, Image.SCALE_SMOOTH), new Point(4, 4), "Cursor Pokebola");
            setCursor(cursorPokebola);
        }
        catch (Exception e) {
            System.out.println("Não foi possível carregar o cursor.");
        }
    }
    // BLOCO 4: MENU INICIAL E ESCOLHA DE DIFICULDADE
    // Monta as telas iniciais e permite começar uma partida ou voltar ao menu.
    private void mostrarMenuInicial() {
        JPanel fundo = new JPanel();
        fundo.setBackground(AZUL_ESCURO);
        fundo.setLayout(new BorderLayout(10, 10));
        fundo.setBorder(new EmptyBorder(15, 20, 20, 20));
        JLabel logo = criarImagem(LOGO, 350, 230);
        JLabel magikarp = criarImagem(MAGIKARP, 180, 110);
        JLabel subtitulo = new JLabel( "Encontre todos os Pokemon!", SwingConstants.CENTER );
        subtitulo.setFont( new Font("Arial", Font.BOLD, 20) );
        subtitulo.setForeground(BRANCO);

        JPanel painelCentral = new JPanel();
        painelCentral.setOpaque(false);
        painelCentral.setLayout( new BoxLayout( painelCentral, BoxLayout.Y_AXIS ) );
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        magikarp.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelCentral.add(Box.createVerticalGlue());
        painelCentral.add(logo);
        painelCentral.add(Box.createVerticalStrut(5));
        painelCentral.add(magikarp);
        painelCentral.add(Box.createVerticalStrut(10));
        painelCentral.add(subtitulo);
        painelCentral.add(Box.createVerticalGlue());
        JButton botaoJogar = new JButton("JOGAR");
        estilizarBotao(botaoJogar);

        botaoJogar.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoJogar.setPreferredSize( new Dimension(220, 50) );
        botaoJogar.setMaximumSize( new Dimension(220, 50) );
        botaoJogar.addActionListener( e -> mostrarDificuldade() );
        JPanel painelInferior = new JPanel();
        painelInferior.setOpaque(false);
        painelInferior.add(botaoJogar);
        fundo.add(painelCentral, BorderLayout.CENTER);
        fundo.add(painelInferior, BorderLayout.SOUTH);
        setContentPane(fundo);
        reaplicarCursor();
        revalidate();
        repaint();
    }
    private void mostrarDificuldade() {
        JPanel fundo = new JPanel();
        fundo.setBackground(AZUL_ESCURO);
        fundo.setLayout(new BorderLayout(15, 15));
        fundo.setBorder( new EmptyBorder(30, 25, 30, 25) );
        JLabel titulo = new JLabel( "ESCOLHA A DIFICULDADE", SwingConstants.CENTER );
        titulo.setFont( new Font("Arial", Font.BOLD, 24) );
        titulo.setForeground(BRANCO);
        JPanel painelBotoes = new JPanel();
        painelBotoes.setOpaque(false);
        painelBotoes.setLayout( new BoxLayout( painelBotoes, BoxLayout.Y_AXIS ) );
        JButton botaoFacil = new JButton("FÁCIL - 6x6");
        JButton botaoDificil = new JButton("DIFÍCIL - 8x8");
        JButton botaoVoltar = new JButton("VOLTAR");

        estilizarBotao(botaoFacil);
        estilizarBotao(botaoDificil);
        estilizarBotao(botaoVoltar);
        limitarTamanho(botaoFacil, 280, 65);
        limitarTamanho(botaoDificil, 280, 65);
        limitarTamanho(botaoVoltar, 180, 45);

        JLabel marcadorFacil = criarMarcador();
        JLabel marcadorDificil = criarMarcador();
        JPanel linhaFacil = criarLinha( marcadorFacil, botaoFacil );
        JPanel linhaDificil = criarLinha( marcadorDificil, botaoDificil );
        configurarMarcadorAoPassarMouse( botaoFacil, marcadorFacil );
        configurarMarcadorAoPassarMouse( botaoDificil, marcadorDificil );

        painelBotoes.add(Box.createVerticalGlue());
        painelBotoes.add(linhaFacil);
        painelBotoes.add( Box.createVerticalStrut(25) );
        painelBotoes.add(linhaDificil);
        painelBotoes.add(Box.createVerticalGlue());
        JPanel painelInferior = new JPanel();
        painelInferior.setOpaque(false);
        painelInferior.add(botaoVoltar);

        botaoVoltar.addActionListener( e -> mostrarMenuInicial() );
        botaoFacil.addActionListener( e -> iniciarPartida(1) );
        botaoDificil.addActionListener( e -> iniciarPartida(2) );
        fundo.add(titulo, BorderLayout.NORTH);
        fundo.add(painelBotoes, BorderLayout.CENTER);
        fundo.add(painelInferior, BorderLayout.SOUTH);
        setContentPane(fundo);
        reaplicarCursor();
        revalidate();
        repaint();
    }
    // BLOCO 5: CRIAÇÃO DA PARTIDA E DO TABULEIRO
    // Inicializa o jogo, monta a grade de botões e organiza os contadores.
    private void iniciarPartida(int dificuldade) {
        dificuldadeAtual = dificuldade;
        jogo = new Jogo();
        jogo.configurarJogo(dificuldade);
        int tamanhoTabuleiro = jogo.getTamanhoTabuleiro();
        JPanel tabuleiro = new JPanel( new GridLayout( tamanhoTabuleiro, tamanhoTabuleiro ) );
        JPanel painelContadores = new JPanel( new GridLayout(1, 3, 5, 5) );
        painelContadores.setBackground(AZUL_ESCURO);
        contadorTentativas = criarContador();
        contadorAcertos = criarContador();
        contadorFaltantes = criarContador();
        painelContadores.add(contadorTentativas);
        painelContadores.add(contadorAcertos);
        painelContadores.add(contadorFaltantes);
        atualizarContadores();
        
        botoes = new JButton[tamanhoTabuleiro][tamanhoTabuleiro];
        for (int linha = 0; linha < tamanhoTabuleiro; linha++) {
            for (int coluna = 0; coluna < tamanhoTabuleiro; coluna++) {
                botoes[linha][coluna] = criarBotaoTabuleiro();
                tabuleiro.add(botoes[linha][coluna]);
                int linhaEscolhida = linha;
                int colunaEscolhida = coluna;
                botoes[linha][coluna].addActionListener( e -> processarTiro(linhaEscolhida, colunaEscolhida) );
            }
        }
        JPanel telaJogo = new JPanel( new BorderLayout(5, 8) );
        telaJogo.setBackground(AZUL_ESCURO);
        telaJogo.setBorder( new EmptyBorder(10, 10, 10, 10) );
        telaJogo.add( painelContadores, BorderLayout.NORTH );
        telaJogo.add( tabuleiro, BorderLayout.CENTER );
        setContentPane(telaJogo);
        reaplicarCursor();
        revalidate();
        repaint();
    }
    // Cria cada casa do tabuleiro com a mesma configuração visual.
    // BLOCO 6: AÇÕES E CONTROLE DA PARTIDA
    // Configura as casas, processa os tiros e encerra os disparos quando necessário.
    private JButton criarBotaoTabuleiro() {
        JButton botao = new BotaoAgua();
        botao.setHorizontalAlignment(SwingConstants.CENTER);
        botao.setVerticalAlignment(SwingConstants.CENTER);
        botao.setIconTextGap(0);
        botao.setOpaque(false);
        botao.setContentAreaFilled(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setMargin(new Insets(0, 0, 0, 0));
        return botao;
    }
    // Processa um disparo e atualiza apenas a casa atingida.
    private void processarTiro(int linha, int coluna) {
        String resultado = jogo.atirar(linha, coluna);
        if (resultado.equals("Coordenadas inválidas!") || resultado.equals("Você já atirou nessa posição!")) {
            JOptionPane.showMessageDialog(this, resultado);
            return;
        }
        atualizarContadores();
        int pokemon = jogo.getPokemonAt(linha, coluna);
        BotaoAgua botao = (BotaoAgua) botoes[linha][coluna];
        if (pokemon != 0) {
            int segmento = jogo.getSegmentoAt(linha, coluna);
            botao.revelar(obterImagemPokemon(pokemon, segmento));
        }
        else {
            botao.revelar(erro);
        }
        botao.setEnabled(false);
        boolean venceu = resultado.equals("Parabéns! Você venceu!");
        boolean perdeu = resultado.equals("Fim de jogo! Você perdeu!");
        if (venceu || perdeu) {
            bloquearTabuleiro();
            mostrarResultado( venceu, () -> iniciarPartida(dificuldadeAtual), this::mostrarMenuInicial );
        }
        // Acertos e erros comuns não abrem pop-ups.
    }
    // Impede novos disparos quando a partida termina.
    private void bloquearTabuleiro() {
        for (JButton[] linha : botoes) {
            for (JButton botao : linha) {
                botao.setEnabled(false);
            }
        }
    }
    // BLOCO 7: ELEMENTOS VISUAIS AUXILIARES
    // Cria e atualiza contadores, imagens, marcadores e configurações dos botões.
    private JLabel criarContador() {
        JLabel contador = new JLabel( "", SwingConstants.CENTER );
        contador.setForeground(BRANCO);
        contador.setBackground(AZUL_ESCURO);
        contador.setOpaque(true);
        contador.setFont( new Font("Arial", Font.BOLD, 13) );
        return contador;
    }
    private void atualizarContadores() {
        contadorTentativas.setText( "Tentativas: " + jogo.getTirosRestantes() );
        contadorAcertos.setText( "Acertos: " + jogo.getAcertos() );
        contadorFaltantes.setText( "Faltam: " + jogo.getPartesFaltantes() );
    }
    private ImageIcon obterImagemPokemon( int pokemon, int segmento ) {
        switch (pokemon) {
            case 1: return magikarp[segmento];
            case 2: return slowpoke[segmento];
            case 3: return vaporeon[segmento];
            case 4: return dragonair[segmento];
            case 5: return gyarados[segmento];
            default: return null;
        }
    }
    private ImageIcon[] dividirImagem(
            String nome,
            int quantidade
    ) {
        ImageIcon[] partes = new ImageIcon[quantidade];
        BufferedImage original = carregarImagem(nome);
        if (original == null) {
            for (int i = 0; i < quantidade; i++) {
                partes[i] = new ImageIcon(
                        new BufferedImage(
                                60,
                                60,
                                BufferedImage.TYPE_INT_ARGB
                        )
                );
            }
            return partes;
        }
        int larguraParte = original.getWidth() / quantidade;
        int altura = original.getHeight();
        for (int i = 0; i < quantidade; i++) {
            BufferedImage recorte = original.getSubimage(
                    i * larguraParte,
                    0,
                    larguraParte,
                    altura
            );
            Image redimensionada = recorte.getScaledInstance(
                    60,
                    60,
                    Image.SCALE_SMOOTH
            );
            partes[i] = new ImageIcon(redimensionada);
        }
        return partes;
    }

    private JLabel criarImagem( String nome, int largura, int altura ) {
        BufferedImage original = carregarImagem(nome);
        if (original == null) {
            return new JLabel("Imagem não encontrada");
        }
        Image imagem = original.getScaledInstance( largura, altura, Image.SCALE_SMOOTH );
        return new JLabel(new ImageIcon(imagem));
    }
    private JLabel criarMarcador() {
        JLabel marcador = criarImagem( POKEBOLA, 40, 40 );
        marcador.setPreferredSize( new Dimension(45, 45) );
        marcador.setVisible(false);
        return marcador;
    }
    private JPanel criarLinha( JLabel marcador, JButton botao ) {
        JPanel linha = new JPanel( new FlowLayout( FlowLayout.CENTER, 10, 5 ) );
        linha.setOpaque(false);
        linha.add(marcador);
        linha.add(botao);
        return linha;
    }
    private void configurarMarcadorAoPassarMouse( JButton botao, JLabel marcador ) {
        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                marcador.setVisible(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                marcador.setVisible(false);
            }
        });
    }
    private void estilizarBotao(JButton botao) {
        botao.setFont( new Font("Arial", Font.BOLD, 15) );
        botao.setBackground(VERMELHO);
        botao.setForeground(BRANCO);
        botao.setFocusPainted(false);
        botao.setBorder( new EmptyBorder(10, 15, 10, 15) );
        botao.setCursor(cursorPokebola);
    }
    private void limitarTamanho( JButton botao, int largura, int altura ) {
        Dimension tamanho = new Dimension( largura, altura );
        botao.setPreferredSize(tamanho);
        botao.setMaximumSize(tamanho);
        botao.setMinimumSize(tamanho);
    }
    private void reaplicarCursor() {
        if (cursorPokebola != null) {
            setCursor(cursorPokebola);
        }
    }
    // BLOCO 8: TELA DE VITÓRIA OU DERROTA
    // Exibe o resultado da partida e oferece opções para jogar novamente ou voltar.
    public void mostrarResultado( boolean venceu, Runnable jogarNovamente, Runnable voltarInicio ) {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        if (cursorPokebola != null) {
            dialog.setCursor(cursorPokebola);
        }
        JPanel painel = new JPanel();
        painel.setBackground(AZUL_ESCURO);
        painel.setBorder( BorderFactory.createLineBorder( venceu ? new Color(80, 200, 120) : VERMELHO, 4 ) );
        painel.setLayout( new BoxLayout( painel, BoxLayout.Y_AXIS ) );
        JLabel titulo = new JLabel( venceu ? "VOCÊ VENCEU!" : "GAME OVER", SwingConstants.CENTER );
        titulo.setFont( new Font("Arial", Font.BOLD, 27) );
        titulo.setForeground( venceu ? new Color(80, 220, 120) : VERMELHO );
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel imagemMagikarp = criarImagem( MAGIKARP, 120, 90 );
        imagemMagikarp.setAlignmentX( Component.CENTER_ALIGNMENT );
        JLabel mensagem = new JLabel( venceu ? "Você encontrou todos os Pokemon!" : "Suas tentativas acabaram!", SwingConstants.CENTER );
        mensagem.setFont( new Font("Arial", Font.PLAIN, 14) );
        mensagem.setForeground(BRANCO);
        mensagem.setAlignmentX( Component.CENTER_ALIGNMENT );
        JButton botaoNovamente = new JButton( venceu ? "JOGAR NOVAMENTE" : "TENTAR NOVAMENTE" );
        JButton botaoInicio = new JButton( "VOLTAR AO INÍCIO" );
        estilizarBotao(botaoNovamente);
        estilizarBotao(botaoInicio);
        limitarTamanho(botaoNovamente, 260, 45);
        limitarTamanho(botaoInicio, 260, 45);
        botaoNovamente.setAlignmentX( Component.CENTER_ALIGNMENT );
        botaoInicio.setAlignmentX( Component.CENTER_ALIGNMENT );
        botaoNovamente.addActionListener(e -> {
            dialog.dispose();
            if (jogarNovamente != null) jogarNovamente.run();
        });
        botaoInicio.addActionListener(e -> {
            dialog.dispose();
            if (voltarInicio != null) voltarInicio.run();
            else mostrarMenuInicial();
        });
        painel.add(Box.createVerticalStrut(20));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(10));
        painel.add(imagemMagikarp);
        painel.add(Box.createVerticalStrut(8));
        painel.add(mensagem);
        painel.add(Box.createVerticalStrut(20));
        painel.add(botaoNovamente);
        painel.add(Box.createVerticalStrut(10));
        painel.add(botaoInicio);
        painel.add(Box.createVerticalStrut(15));
        dialog.setContentPane(painel);
        dialog.setVisible(true);
    }
    // BLOCO 9: BOTÃO PERSONALIZADO DO TABULEIRO
    // Desenha a água e revela a imagem do Pokémon ou o símbolo de erro.
    private class BotaoAgua extends JButton {
        private ImageIcon resultado;
        private boolean clicado = false;
        public BotaoAgua() {
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin( new Insets(0, 0, 0, 0) );
            setBorder( BorderFactory.createLineBorder( new Color(100, 200, 255, 180), 5 ) );
            setBorderPainted(true);
        }
        public void revelar(ImageIcon imagem) {
            resultado = imagem;
            clicado = true;
            repaint();
        }
        @Override
    protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            // Desenha a água como fundo.
            if (agua != null && agua.getIconWidth() > 0) {
                float opacidade = clicado ? 0.25f : 1.0f;
                g2.setComposite( AlphaComposite.getInstance( AlphaComposite.SRC_OVER, opacidade ) );
                g2.drawImage( agua.getImage(), 0, 0, getWidth(), getHeight(), this );
            }
            // Desenha o Pokémon ou o X por cima.
            if (clicado && resultado != null && resultado.getIconWidth() > 0) {
                g2.setComposite( AlphaComposite.SrcOver );
                int larguraOriginal = resultado.getIconWidth();
                int alturaOriginal = resultado.getIconHeight();
                double escala = Math.min( (double) getWidth() / larguraOriginal, (double) getHeight() / alturaOriginal );
                int largura = (int) (larguraOriginal * escala);
                int altura = (int) (alturaOriginal * escala);
                int x = (getWidth() - largura) / 2;
                int y = (getHeight() - altura) / 2;
                g2.drawImage( resultado.getImage(), x, y, largura, altura, this );
            }
            g2.dispose();
        }
    }
}
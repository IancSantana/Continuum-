package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

public class TelaPerfis extends JFrame {
    private ArrayList<Perfil> perfis;
    private JPanel painelGridPerfis;
    private JLabel lblTitulo;
    private BotaoEstilizado btnGerenciar;
    private BotaoEstilizado btnTema;
    private boolean modoEdicao = false;

    private final String[] NOMES_CORES = {"Índigo", "Carmesim", "Esmeralda", "Violeta", "Âmbar", "Magenta"};
    private final String[] HEX_CORES = {"#6366F1", "#E11D48", "#10B981", "#8B5CF6", "#F59E0B", "#EC4899"};

    public TelaPerfis() {
        this.perfis = GerenciadorJson.carregarPerfis();

        setTitle("Continuum - Perfis & Ranking");
        setSize(940, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- TOPO ---
        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setOpaque(false);
        painelTopo.setBorder(new EmptyBorder(20, 28, 10, 28));

        JLabel lblLogo = new JLabel("CONTINUUM");
        lblLogo.setFont(Tema.FONTE_LOGO);
        lblLogo.setForeground(Tema.primario());

        btnTema = new BotaoEstilizado("", Tema.fundoSecundario(), Tema.textoPrincipal());
        btnTema.addActionListener(e -> {
            Tema.modoNoturno = !Tema.modoNoturno;
            GerenciadorJson.salvarConfig();
            atualizarVisual();
        });

        painelTopo.add(lblLogo, BorderLayout.WEST);
        painelTopo.add(btnTema, BorderLayout.EAST);
        add(painelTopo, BorderLayout.NORTH);

        // --- CENTRO ---
        JPanel painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setOpaque(false);

        lblTitulo = new JLabel("Quem está estudando agora?");
        lblTitulo.setFont(Tema.FONTE_TITULO_GRANDE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelGridPerfis = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 16));
        painelGridPerfis.setOpaque(false);

        btnGerenciar = new BotaoEstilizado("Gerenciar Perfis", Tema.fundoSecundario(), Tema.textoSecundario());
        btnGerenciar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGerenciar.addActionListener(e -> {
            modoEdicao = !modoEdicao;
            atualizarVisual();
        });

        painelCentral.add(Box.createVerticalGlue());
        painelCentral.add(lblTitulo);
        painelCentral.add(Box.createVerticalStrut(24));
        painelCentral.add(painelGridPerfis);
        painelCentral.add(Box.createVerticalStrut(28));
        painelCentral.add(btnGerenciar);
        painelCentral.add(Box.createVerticalGlue());

        add(painelCentral, BorderLayout.CENTER);

        atualizarVisual();
    }

    private void atualizarVisual() {
        getContentPane().setBackground(Tema.fundoJanela());
        lblTitulo.setForeground(Tema.textoPrincipal());
        lblTitulo.setText(modoEdicao ? "Clique em um perfil para editar" : "Quem está estudando agora?");

        btnGerenciar.setText(modoEdicao ? "Concluir Edição" : "Gerenciar Perfis");
        btnGerenciar.atualizarCores(
            modoEdicao ? Tema.primario() : Tema.fundoSecundario(),
            modoEdicao ? Color.WHITE : Tema.textoPrincipal()
        );

        btnTema.setText(Tema.modoNoturno ? "Modo Claro" : "Modo Noturno");
        btnTema.atualizarCores(Tema.fundoSecundario(), Tema.textoPrincipal());

        renderizarCardsPerfis();
    }

    private void renderizarCardsPerfis() {
        painelGridPerfis.removeAll();

        // Ordena uma cópia por XP para calcular o ranking comparativo (#1, #2, ...)
        ArrayList<Perfil> ranking = new ArrayList<>(perfis);
        ranking.sort(Comparator.comparingInt(Perfil::getXp).reversed());

        for (Perfil p : perfis) {
            int posicaoRanking = ranking.indexOf(p) + 1;
            painelGridPerfis.add(criarCardPerfil(p, posicaoRanking));
        }

        if (perfis.size() < 5) {
            painelGridPerfis.add(criarCardAdicionar());
        }

        painelGridPerfis.revalidate();
        painelGridPerfis.repaint();
    }

    private JPanel criarCardPerfil(Perfil perfil, int posicaoRanking) {
        // Lê as tarefas do perfil para exibir o resumo estatístico no card
        ArrayList<Tarefa> tarefas = GerenciadorJson.carregarTarefas(perfil.getId());
        int emAndamento = 0;
        int concluidas = 0;
        for (Tarefa t : tarefas) {
            if (t.isConcluida()) concluidas++;
            else emAndamento++;
        }

        final boolean[] hover = {false};

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Tema.fundoCard());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                g2.setStroke(new BasicStroke(hover[0] || modoEdicao ? 2f : 1f));
                g2.setColor(hover[0] ? Tema.primario() : Tema.bordaSutil());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(175, modoEdicao ? 275 : 245));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Badge Superior: Ranking + Nível
        JLabel lblRankNivel = new JLabel("#" + posicaoRanking + "  •  Nível " + perfil.getNivel());
        lblRankNivel.setFont(Tema.FONTE_BOTAO);
        lblRankNivel.setForeground(posicaoRanking == 1 ? Tema.dourado() : Tema.primario());
        lblRankNivel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Avatar
        JPanel avatar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(perfil.getColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(84, 84));
        avatar.setMaximumSize(new Dimension(84, 84));

        JLabel lblIniciais = new JLabel(modoEdicao ? "Editar" : perfil.getIniciais());
        lblIniciais.setFont(new Font(Tema.FAMILIA_FONTE, Font.BOLD, modoEdicao ? 16 : 28));
        lblIniciais.setForeground(Color.WHITE);
        avatar.add(lblIniciais);

        // Nome
        JLabel lblNome = new JLabel(perfil.getNome());
        lblNome.setFont(Tema.FONTE_TITULO_CARD);
        lblNome.setForeground(Tema.textoPrincipal());
        lblNome.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Barra de XP
        JPanel barraXp = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.fundoSecundario());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

                int larguraPreenchida = (int) ((perfil.getProgressoNivel() / 100.0) * getWidth());
                g2.setColor(Tema.primario());
                g2.fillRoundRect(0, 0, larguraPreenchida, getHeight(), 6, 6);
                g2.dispose();
            }
        };
        barraXp.setOpaque(false);
        barraXp.setPreferredSize(new Dimension(130, 6));
        barraXp.setMaximumSize(new Dimension(130, 6));

        JLabel lblXp = new JLabel(perfil.getXp() + " XP (" + perfil.getProgressoNivel() + "/100)");
        lblXp.setFont(Tema.FONTE_PEQUENA);
        lblXp.setForeground(Tema.textoSecundario());
        lblXp.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Estatísticas de tarefas
        JLabel lblStats = new JLabel(emAndamento + " ativas  •  " + concluidas + " feitas");
        lblStats.setFont(Tema.FONTE_PEQUENA);
        lblStats.setForeground(Tema.textoSecundario());
        lblStats.setAlignmentX(Component.CENTER_ALIGNMENT);

        MouseAdapter acaoMouse = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover[0] = true;
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover[0] = false;
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (modoEdicao) abrirOpcoesEdicaoPerfil(perfil);
                else entrarNoPerfil(perfil);
            }
        };

        card.addMouseListener(acaoMouse);
        avatar.addMouseListener(acaoMouse);

        card.add(lblRankNivel);
        card.add(Box.createVerticalStrut(10));
        card.add(avatar);
        card.add(Box.createVerticalStrut(10));
        card.add(lblNome);
        card.add(Box.createVerticalStrut(6));
        card.add(barraXp);
        card.add(Box.createVerticalStrut(4));
        card.add(lblXp);
        card.add(Box.createVerticalStrut(8));
        card.add(lblStats);

        if (modoEdicao) {
            BotaoEstilizado btnExcluir = new BotaoEstilizado("Excluir", Tema.fundoSecundario(), Tema.perigo());
            btnExcluir.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnExcluir.addActionListener(e -> excluirPerfil(perfil));
            card.add(Box.createVerticalStrut(8));
            card.add(btnExcluir);
        }

        return card;
    }

    private JPanel criarCardAdicionar() {
        final boolean[] hover = {false};

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Tema.fundoCard());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                g2.setStroke(new BasicStroke(hover[0] ? 2f : 1f));
                g2.setColor(hover[0] ? Tema.primario() : Tema.bordaSutil());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(175, modoEdicao ? 275 : 245));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblMais = new JLabel("+");
        lblMais.setFont(new Font(Tema.FAMILIA_FONTE, Font.PLAIN, 46));
        lblMais.setForeground(Tema.textoSecundario());
        lblMais.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTexto = new JLabel("Novo Perfil");
        lblTexto.setFont(Tema.FONTE_TITULO_CARD);
        lblTexto.setForeground(Tema.textoSecundario());
        lblTexto.setAlignmentX(Component.CENTER_ALIGNMENT);

        MouseAdapter hoverAdd = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover[0] = true;
                lblMais.setForeground(Tema.primario());
                lblTexto.setForeground(Tema.textoPrincipal());
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover[0] = false;
                lblMais.setForeground(Tema.textoSecundario());
                lblTexto.setForeground(Tema.textoSecundario());
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                adicionarNovoPerfil();
            }
        };

        card.addMouseListener(hoverAdd);
        card.add(Box.createVerticalGlue());
        card.add(lblMais);
        card.add(Box.createVerticalStrut(6));
        card.add(lblTexto);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private void adicionarNovoPerfil() {
        JTextField campoNome = new JTextField();
        JComboBox<String> comboCor = new JComboBox<>(NOMES_CORES);

        JPanel form = new JPanel(new GridLayout(4, 1, 5, 5));
        form.add(new JLabel("Nome do Perfil:"));
        form.add(campoNome);
        form.add(new JLabel("Cor do Avatar:"));
        form.add(comboCor);

        int res = JOptionPane.showConfirmDialog(this, form, "Novo Perfil", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String nome = campoNome.getText().trim();
            if (nome.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Digite um nome para o perfil!");
                return;
            }
            perfis.add(new Perfil(nome, HEX_CORES[comboCor.getSelectedIndex()]));
            GerenciadorJson.salvarPerfis(perfis);
            renderizarCardsPerfis();
        }
    }

    private void abrirOpcoesEdicaoPerfil(Perfil perfil) {
        JTextField campoNome = new JTextField(perfil.getNome());
        JComboBox<String> comboCor = new JComboBox<>(NOMES_CORES);

        for (int i = 0; i < HEX_CORES.length; i++) {
            if (HEX_CORES[i].equalsIgnoreCase(perfil.getCorHex())) {
                comboCor.setSelectedIndex(i);
                break;
            }
        }

        JPanel form = new JPanel(new GridLayout(4, 1, 5, 5));
        form.add(new JLabel("Modificar Nome:"));
        form.add(campoNome);
        form.add(new JLabel("Modificar Cor:"));
        form.add(comboCor);

        int res = JOptionPane.showConfirmDialog(this, form, "Editar Perfil", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION && !campoNome.getText().trim().isEmpty()) {
            perfil.setNome(campoNome.getText().trim());
            perfil.setCorHex(HEX_CORES[comboCor.getSelectedIndex()]);
            GerenciadorJson.salvarPerfis(perfis);
            renderizarCardsPerfis();
        }
    }

    private void excluirPerfil(Perfil perfil) {
        if (perfis.size() <= 1) {
            JOptionPane.showMessageDialog(this, "Mantenha pelo menos 1 perfil ativo.");
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this, "Excluir o perfil '" + perfil.getNome() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            perfis.remove(perfil);
            GerenciadorJson.salvarPerfis(perfis);
            GerenciadorJson.excluirArquivoTarefasDoPerfil(perfil.getId());
            renderizarCardsPerfis();
        }
    }

    private void entrarNoPerfil(Perfil perfil) {
        ArrayList<Tarefa> tarefasDoPerfil = GerenciadorJson.carregarTarefas(perfil.getId());
        verificarPendenciasAoEntrar(perfil, tarefasDoPerfil);

        this.dispose();
        new TelaPrincipal(perfil, tarefasDoPerfil).setVisible(true);
    }

    private void verificarPendenciasAoEntrar(Perfil perfil, ArrayList<Tarefa> tarefas) {
        for (Tarefa t : tarefas) {
            if (!t.isConcluida()) {
                long horasPassadas = Duration.between(t.getDataCriacao(), LocalDateTime.now()).toHours();
                String tempoTexto = (horasPassadas >= 24)
                    ? "começou ontem (há " + (horasPassadas / 24) + " dia(s))"
                    : "começou há " + Math.max(1, horasPassadas) + " hora(s)";

                String mensagem = "Olá, " + perfil.getNome() + "!\n"
                                + "Você terminou de '" + t.getTitulo() + "'?\n"
                                + "Você " + tempoTexto + ".\n"
                                + "Etapa atual: \"" + t.getOndeParei() + "\"";

                Object[] opcoes = {"Concluir (+30 XP)", "Avançar Etapa (+10 XP)", "Continuar depois"};
                int escolha = JOptionPane.showOptionDialog(this, mensagem, "Continuum - Bem-vindo", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);

                if (escolha == 0) {
                    t.setConcluida(true);
                    perfil.adicionarXp(30);
                    GerenciadorJson.salvarTarefas(perfil.getId(), tarefas);
                    GerenciadorJson.atualizarPerfil(perfil);
                } else if (escolha == 1) {
                    String feito = JOptionPane.showInputDialog(this, "O que você concluiu nessa etapa?", t.getOndeParei());
                    if (feito != null && !feito.trim().isEmpty()) {
                        String proximo = JOptionPane.showInputDialog(this, "Qual será a próxima etapa?", "Próximo módulo");
                        if (proximo == null || proximo.trim().isEmpty()) proximo = "Continuação";
                        t.avancarEtapa(feito.trim(), proximo.trim());
                        perfil.adicionarXp(10);
                        GerenciadorJson.salvarTarefas(perfil.getId(), tarefas);
                        GerenciadorJson.atualizarPerfil(perfil);
                    }
                }
                break;
            }
        }
    }
}
package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TelaPrincipal extends JFrame {
    private Perfil perfilAtivo;
    private GerenciadorTarefas gerenciador;
    private String filtroPesquisaAtivo = "";

    private CardLayout cardLayoutRaiz;
    private JPanel painelRaiz;
    private JPanel telaListaTarefas;
    private PainelModoConcentrado painelModoConcentrado;

    private JPanel containerCards;
    private JPanel painelTopo;
    private JPanel painelRodape;
    private JLabel lblTituloApp;
    private JLabel lblNivelXp;
    private JLabel lblResumo;
    private JCheckBox checkApenasPendentes;

    private BotaoEstilizado btnNovaTarefa;
    private BotaoEstilizado btnPesquisar;
    private BotaoEstilizado btnLimparPesquisa;
    private BotaoEstilizado btnModoConcentrado;
    private BotaoEstilizado btnTema;
    private BotaoEstilizado btnSalvarSair;
    private JComboBox<String> comboIntervaloPopup;

    private javax.swing.Timer timerCobranca;
    private boolean popupAbertoNoMomento = false;

    public TelaPrincipal(Perfil perfilAtivo, ArrayList<Tarefa> tarefasIniciais) {
        this.perfilAtivo = perfilAtivo;
        this.gerenciador = new GerenciadorTarefasImpl(perfilAtivo.getId(), tarefasIniciais);

        setTitle("Continuum - " + perfilAtivo.getNome());
        setSize(1020, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayoutRaiz = new CardLayout();
        painelRaiz = new JPanel(cardLayoutRaiz);

        telaListaTarefas = new JPanel(new BorderLayout());
        construirTopo();
        construirAreaCards();
        construirRodape();

        painelModoConcentrado = new PainelModoConcentrado(
            () -> cardLayoutRaiz.show(painelRaiz, "LISTA"),
            () -> avancarPrimeiraTarefaNoModoConcentrado()
        );

        painelRaiz.add(telaListaTarefas, "LISTA");
        painelRaiz.add(painelModoConcentrado, "CONCENTRADO");
        add(painelRaiz);

        configurarTimerPopups();
        aplicarTema();
        renderizarCards();
    }

    private void construirTopo() {
        painelTopo = new JPanel(new BorderLayout(12, 12));

        JPanel painelPerfilEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        painelPerfilEsquerda.setOpaque(false);

        JLabel badgeAvatar = new JLabel(perfilAtivo.getIniciais(), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(perfilAtivo.getColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badgeAvatar.setPreferredSize(new Dimension(38, 38));
        badgeAvatar.setForeground(Color.WHITE);
        badgeAvatar.setFont(Tema.FONTE_TITULO_CARD);

        JPanel infoUsuario = new JPanel();
        infoUsuario.setLayout(new BoxLayout(infoUsuario, BoxLayout.Y_AXIS));
        infoUsuario.setOpaque(false);

        lblTituloApp = new JLabel(perfilAtivo.getNome());
        lblTituloApp.setFont(Tema.FONTE_TITULO_CARD);

        lblNivelXp = new JLabel();
        lblNivelXp.setFont(Tema.FONTE_PEQUENA);
        lblNivelXp.setForeground(Tema.dourado());

        infoUsuario.add(lblTituloApp);
        infoUsuario.add(lblNivelXp);

        painelPerfilEsquerda.add(badgeAvatar);
        painelPerfilEsquerda.add(infoUsuario);

        JPanel painelControles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        painelControles.setOpaque(false);

        btnNovaTarefa = new BotaoEstilizado("+ Cadastrar", Tema.primario(), Color.WHITE);
        btnNovaTarefa.addActionListener(e -> abrirDialogoNovaTarefa());

        btnPesquisar = new BotaoEstilizado("Pesquisar", Tema.fundoSecundario(), Tema.textoPrincipal());
        btnPesquisar.addActionListener(e -> abrirDialogoPesquisa());

        btnLimparPesquisa = new BotaoEstilizado("Limpar Filtro", Tema.alerta(), Color.WHITE);
        btnLimparPesquisa.setVisible(false);
        btnLimparPesquisa.addActionListener(e -> {
            filtroPesquisaAtivo = "";
            btnLimparPesquisa.setVisible(false);
            renderizarCards();
        });

        btnModoConcentrado = new BotaoEstilizado("Modo Concentrado", Tema.dourado(), new Color(20, 20, 20));
        btnModoConcentrado.addActionListener(e -> entrarModoConcentrado());

        String[] opcoesTempo = {"Cobrar: 30 min", "Cobrar: 1 hora", "Demo: 15 seg", "Pausar alertas"};
        comboIntervaloPopup = new JComboBox<>(opcoesTempo);
        comboIntervaloPopup.setFont(Tema.FONTE_BOTAO);
        comboIntervaloPopup.addActionListener(e -> atualizarIntervaloTimer());

        btnTema = new BotaoEstilizado("", Tema.fundoSecundario(), Tema.textoPrincipal());
        btnTema.addActionListener(e -> alternarTema());

        btnSalvarSair = new BotaoEstilizado("Salvar e Trocar Perfil", Tema.fundoSecundario(), Tema.textoPrincipal());
        btnSalvarSair.addActionListener(e -> {
            gerenciador.salvarDados();
            GerenciadorJson.atualizarPerfil(perfilAtivo);
            timerCobranca.stop();
            painelModoConcentrado.parar();
            this.dispose();
            new TelaPerfis().setVisible(true);
        });

        painelControles.add(btnNovaTarefa);
        painelControles.add(btnPesquisar);
        painelControles.add(btnLimparPesquisa);
        painelControles.add(btnModoConcentrado);
        painelControles.add(comboIntervaloPopup);
        painelControles.add(btnTema);
        painelControles.add(btnSalvarSair);

        painelTopo.add(painelPerfilEsquerda, BorderLayout.WEST);
        painelTopo.add(painelControles, BorderLayout.EAST);

        telaListaTarefas.add(painelTopo, BorderLayout.NORTH);
    }

    private void construirAreaCards() {
        containerCards = new JPanel();
        containerCards.setLayout(new BoxLayout(containerCards, BoxLayout.Y_AXIS));
        containerCards.setBorder(new EmptyBorder(16, 22, 16, 22));

        JScrollPane scroll = new JScrollPane(containerCards);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        telaListaTarefas.add(scroll, BorderLayout.CENTER);
    }

    private void construirRodape() {
        painelRodape = new JPanel(new BorderLayout());

        lblResumo = new JLabel();
        lblResumo.setFont(Tema.FONTE_CORPO);

        checkApenasPendentes = new JCheckBox("Ocultar tarefas concluidas");
        checkApenasPendentes.setFont(Tema.FONTE_CORPO);
        checkApenasPendentes.setOpaque(false);
        checkApenasPendentes.setFocusPainted(false);
        checkApenasPendentes.addActionListener(e -> renderizarCards());

        painelRodape.add(lblResumo, BorderLayout.WEST);
        painelRodape.add(checkApenasPendentes, BorderLayout.EAST);

        telaListaTarefas.add(painelRodape, BorderLayout.SOUTH);
    }

    private void abrirDialogoPesquisa() {
        String termo = JOptionPane.showInputDialog(this, "Digite o titulo ou etapa para pesquisar:", filtroPesquisaAtivo);
        if (termo == null) return;

        try {
            ArrayList<Tarefa> resultados = gerenciador.pesquisarTarefas(termo);
            filtroPesquisaAtivo = termo.trim();
            btnLimparPesquisa.setVisible(true);
            renderizarListaEspecifica(resultados);
        } catch (TarefaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pesquisa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abrirDialogoNovaTarefa() {
        JTextField campoTitulo = new JTextField();
        JTextField campoNota = new JTextField();

        JPanel painelForm = new JPanel(new GridLayout(4, 1, 5, 5));
        painelForm.add(new JLabel("O que voce vai fazer ou estudar?"));
        painelForm.add(campoTitulo);
        painelForm.add(new JLabel("Primeira etapa / Ponto de partida:"));
        painelForm.add(campoNota);

        int res = JOptionPane.showConfirmDialog(this, painelForm, "Cadastrar Tarefa", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String titulo = campoTitulo.getText().trim();
            String nota = campoNota.getText().trim();
            if (nota.isEmpty()) nota = "Etapa 1 - Inicio";

            LocalDateTime agora = LocalDateTime.now();
            Tarefa nova = new Tarefa(titulo, nota, agora, agora, false, new ArrayList<>());

            try {
                gerenciador.cadastrarTarefa(nova);
                filtroPesquisaAtivo = "";
                btnLimparPesquisa.setVisible(false);
                renderizarCards();
            } catch (TarefaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro no Cadastro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void processarAvancoDeEtapa(Tarefa tarefa) {
        JTextField campoConcluido = new JTextField(tarefa.getOndeParei());
        JTextField campoProxima = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 1, 5, 5));
        form.add(new JLabel("O que voce acabou de concluir/estudar?"));
        form.add(campoConcluido);
        form.add(new JLabel("Qual e a proxima etapa agora?"));
        form.add(campoProxima);

        int res = JOptionPane.showConfirmDialog(this, form, "Avancar Etapa: " + tarefa.getTitulo(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String feito = campoConcluido.getText().trim();
            String proxima = campoProxima.getText().trim();
            if (feito.isEmpty()) feito = tarefa.getOndeParei();
            if (proxima.isEmpty()) proxima = "Proximo topico";

            try {
                gerenciador.avancarEtapaTarefa(tarefa, feito, proxima);
                recompensarUsuario(10, "Etapa concluida com sucesso!");
                renderizarCards();
            } catch (TarefaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void entrarModoConcentrado() {
        Tarefa pendente = getPrimeiraTarefaPendente();
        painelModoConcentrado.iniciar(pendente);
        cardLayoutRaiz.show(painelRaiz, "CONCENTRADO");
    }

    private void avancarPrimeiraTarefaNoModoConcentrado() {
        Tarefa pendente = getPrimeiraTarefaPendente();
        if (pendente == null) {
            JOptionPane.showMessageDialog(this, "Voce nao possui tarefas pendentes no momento.");
            return;
        }
        processarAvancoDeEtapa(pendente);
        painelModoConcentrado.atualizarTarefa(getPrimeiraTarefaPendente());
    }

    private Tarefa getPrimeiraTarefaPendente() {
        for (Tarefa t : gerenciador.listarTodas()) {
            if (!t.isConcluida()) return t;
        }
        return null;
    }

    private void recompensarUsuario(int pontos, String motivo) {
        boolean subiuNivel = perfilAtivo.adicionarXp(pontos);
        GerenciadorJson.atualizarPerfil(perfilAtivo);
        atualizarCabecalhoXp();

        if (subiuNivel) {
            ToastNotificacao.mostrar(this, "+" + pontos + " PONTOS  •  LEVEL UP!", "Voce alcancou o Nivel " + perfilAtivo.getNivel() + "!", Tema.dourado());
        } else {
            ToastNotificacao.mostrar(this, "+" + pontos + " PONTOS", motivo + " (" + perfilAtivo.getXp() + " XP total)", Tema.sucesso());
        }
    }

    private void abrirHistoricoTarefa(Tarefa tarefa) {
        ArrayList<String> etapas = tarefa.getHistoricoEtapas();
        if (etapas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhuma etapa registrada ainda para '" + tarefa.getTitulo() + "'.", "Historico", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < etapas.size(); i++) {
            sb.append((i + 1)).append(". ").append(etapas.get(i)).append("\n\n");
        }

        JTextArea areaTexto = new JTextArea(sb.toString());
        areaTexto.setEditable(false);
        areaTexto.setFont(Tema.FONTE_CORPO);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        areaTexto.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(areaTexto);
        scroll.setPreferredSize(new Dimension(440, 260));
        JOptionPane.showMessageDialog(this, scroll, "Historico: " + tarefa.getTitulo(), JOptionPane.PLAIN_MESSAGE);
    }

    private void configurarTimerPopups() {
        timerCobranca = new javax.swing.Timer(30 * 60 * 1000, e -> dispararPopupContinuo());
        timerCobranca.setInitialDelay(30 * 60 * 1000);
        timerCobranca.setRepeats(true);
        timerCobranca.start();
    }

    private void atualizarIntervaloTimer() {
        int idx = comboIntervaloPopup.getSelectedIndex();
        timerCobranca.stop();

        int novoTempoMs = 0;
        if (idx == 0) {
            novoTempoMs = 30 * 60 * 1000;
        } else if (idx == 1) {
            novoTempoMs = 60 * 60 * 1000;
        } else if (idx == 2) {
            novoTempoMs = 15 * 1000;
        }

        if (novoTempoMs > 0) {
            timerCobranca.setInitialDelay(novoTempoMs);
            timerCobranca.setDelay(novoTempoMs);
            timerCobranca.restart();
        }
    }

    private void dispararPopupContinuo() {
        if (popupAbertoNoMomento) return;

        Tarefa pendente = getPrimeiraTarefaPendente();
        if (pendente == null) return;

        popupAbertoNoMomento = true;
        Toolkit.getDefaultToolkit().beep();

        if (getExtendedState() == JFrame.ICONIFIED) {
            setExtendedState(JFrame.NORMAL);
        }
        setAlwaysOnTop(true);
        toFront();
        requestFocus();

        long mins = Duration.between(pendente.getUltimaAtualizacao(), LocalDateTime.now()).toMinutes();
        String tempo = (mins >= 60) ? (mins / 60) + "h" : mins + " min";

        String msg = "Check-in de Foco (" + perfilAtivo.getNome() + ")!\n"
                   + "Voce ainda esta em: \"" + pendente.getTitulo() + "\"?\n"
                   + "Etapa atual (" + tempo + " atras): " + pendente.getOndeParei();

        Object[] botoes = {"Finalizar Tarefa (+30 XP)", "Proxima Etapa (+10 XP)", "Continuar estudando"};
        int escolha = JOptionPane.showOptionDialog(
            this,
            msg,
            "Continuum - Acompanhamento",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            botoes,
            botoes[2]
        );

        setAlwaysOnTop(false);

        if (escolha == 0) {
            try {
                gerenciador.concluirTarefa(pendente);
                recompensarUsuario(30, "Tarefa finalizada!");
                renderizarCards();
            } catch (TarefaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        } else if (escolha == 1) {
            processarAvancoDeEtapa(pendente);
        }

        popupAbertoNoMomento = false;
    }

    private void alternarTema() {
        Tema.modoNoturno = !Tema.modoNoturno;
        GerenciadorJson.salvarConfig();
        aplicarTema();
        renderizarCards();
    }

    private void atualizarCabecalhoXp() {
        lblNivelXp.setText("Nivel " + perfilAtivo.getNivel() + "  •  " + perfilAtivo.getXp() + " XP (" + perfilAtivo.getProgressoNivel() + "/100)");
    }

    private void aplicarTema() {
        painelTopo.setBackground(Tema.fundoBarra());
        painelTopo.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, Tema.bordaSutil()),
            new EmptyBorder(14, 22, 14, 22)
        ));

        containerCards.setBackground(Tema.fundoJanela());

        painelRodape.setBackground(Tema.fundoBarra());
        painelRodape.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, Tema.bordaSutil()),
            new EmptyBorder(12, 22, 12, 22)
        ));

        lblTituloApp.setForeground(Tema.textoPrincipal());
        atualizarCabecalhoXp();
        lblResumo.setForeground(Tema.textoSecundario());
        checkApenasPendentes.setForeground(Tema.textoPrincipal());

        btnNovaTarefa.atualizarCores(Tema.primario(), Color.WHITE);
        btnPesquisar.atualizarCores(Tema.fundoSecundario(), Tema.textoPrincipal());
        btnTema.setText(Tema.modoNoturno ? "Modo Claro" : "Modo Noturno");
        btnTema.atualizarCores(Tema.fundoSecundario(), Tema.textoPrincipal());
        btnSalvarSair.atualizarCores(Tema.fundoSecundario(), Tema.textoPrincipal());
    }

    private void renderizarCards() {
        if (!filtroPesquisaAtivo.isEmpty()) {
            try {
                renderizarListaEspecifica(gerenciador.pesquisarTarefas(filtroPesquisaAtivo));
                return;
            } catch (TarefaException ignored) {
                filtroPesquisaAtivo = "";
                btnLimparPesquisa.setVisible(false);
            }
        }
        renderizarListaEspecifica(gerenciador.listarTodas());
    }

    private void renderizarListaEspecifica(ArrayList<Tarefa> listaParaExibir) {
        containerCards.removeAll();
        int pendentes = 0;
        int concluidas = 0;

        for (Tarefa t : gerenciador.listarTodas()) {
            if (t.isConcluida()) concluidas++;
            else pendentes++;
        }

        for (Tarefa t : listaParaExibir) {
            if (checkApenasPendentes.isSelected() && t.isConcluida()) continue;

            CardTarefa card = new CardTarefa(
                t,
                () -> processarAvancoDeEtapa(t),
                () -> abrirHistoricoTarefa(t),
                () -> {
                    try {
                        gerenciador.concluirTarefa(t);
                        recompensarUsuario(30, "Tarefa finalizada!");
                        renderizarCards();
                    } catch (TarefaException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                },
                () -> {
                    int conf = JOptionPane.showConfirmDialog(this, "Remover '" + t.getTitulo() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
                    if (conf == JOptionPane.YES_OPTION) {
                        try {
                            gerenciador.removerTarefa(t);
                            renderizarCards();
                        } catch (TarefaException ex) {
                            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            );

            containerCards.add(card);
            containerCards.add(Box.createVerticalStrut(12));
        }

        if (containerCards.getComponentCount() == 0) {
            JLabel vazio = new JLabel("Nenhuma tarefa por aqui. Clique em '+ Cadastrar' para comecar!");
            vazio.setFont(Tema.FONTE_CORPO);
            vazio.setForeground(Tema.textoSecundario());
            vazio.setAlignmentX(Component.CENTER_ALIGNMENT);
            containerCards.add(Box.createVerticalStrut(50));
            containerCards.add(vazio);
        }

        String sufixoFiltro = filtroPesquisaAtivo.isEmpty() ? "" : "   |   Filtro ativo: \"" + filtroPesquisaAtivo + "\"";
        lblResumo.setText("Em andamento: " + pendentes + "   |   Concluidas: " + concluidas + sufixoFiltro);
        containerCards.revalidate();
        containerCards.repaint();
    }
}
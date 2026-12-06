package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class CardTarefa extends JPanel {
    private boolean concluida;

    public CardTarefa(Tarefa tarefa, Runnable aoProximaEtapa, Runnable aoVerHistorico, Runnable aoConcluir, Runnable aoExcluir) {
        this.concluida = tarefa.isConcluida();

        setLayout(new BorderLayout(16, 8));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        setOpaque(false);
        setBorder(new EmptyBorder(14, 18, 14, 18));

        // --- ESQUERDA: Título, Etapa Atual e Progresso ---
        JPanel painelInfo = new JPanel();
        painelInfo.setLayout(new BoxLayout(painelInfo, BoxLayout.Y_AXIS));
        painelInfo.setOpaque(false);

        JLabel lblTitulo = new JLabel(tarefa.getTitulo());
        lblTitulo.setFont(Tema.FONTE_TITULO_CARD);
        lblTitulo.setForeground(concluida ? Tema.sucesso() : Tema.textoPrincipal());

        JLabel lblNota = new JLabel("Etapa atual: " + tarefa.getOndeParei());
        lblNota.setFont(Tema.FONTE_CORPO);
        lblNota.setForeground(Tema.textoSecundario());

        int qtdEtapas = tarefa.getHistoricoEtapas().size();
        String textoEtapas = qtdEtapas == 0 ? "Nenhuma etapa concluída ainda" : qtdEtapas + " etapa(s) concluída(s)";
        JLabel lblMeta = new JLabel(formatarTempo(tarefa) + "   •   " + textoEtapas);
        lblMeta.setFont(Tema.FONTE_PEQUENA);
        lblMeta.setForeground(concluida ? Tema.sucesso() : Tema.alerta());

        painelInfo.add(lblTitulo);
        painelInfo.add(Box.createVerticalStrut(4));
        painelInfo.add(lblNota);
        painelInfo.add(Box.createVerticalStrut(6));
        painelInfo.add(lblMeta);

        add(painelInfo, BorderLayout.CENTER);

        // --- DIREITA: Botões de Ação ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 20));
        painelBotoes.setOpaque(false);

        if (!concluida) {
            BotaoEstilizado btnProxEtapa = new BotaoEstilizado("Próxima Etapa (+10 XP)", Tema.primario(), Color.WHITE);
            btnProxEtapa.addActionListener(e -> aoProximaEtapa.run());
            painelBotoes.add(btnProxEtapa);
        }

        BotaoEstilizado btnHistorico = new BotaoEstilizado("Histórico (" + qtdEtapas + ")", Tema.fundoSecundario(), Tema.textoPrincipal());
        btnHistorico.addActionListener(e -> aoVerHistorico.run());
        painelBotoes.add(btnHistorico);

        if (!concluida) {
            BotaoEstilizado btnConcluir = new BotaoEstilizado("Finalizar", Tema.sucesso(), Color.WHITE);
            btnConcluir.addActionListener(e -> aoConcluir.run());
            painelBotoes.add(btnConcluir);
        }

        BotaoEstilizado btnExcluir = new BotaoEstilizado("Excluir", Tema.fundoSecundario(), Tema.perigo());
        btnExcluir.addActionListener(e -> aoExcluir.run());
        painelBotoes.add(btnExcluir);

        add(painelBotoes, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(concluida ? Tema.fundoCardConcluido() : Tema.fundoCard());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

        g2.setColor(concluida ? new Color(34, 197, 94, 90) : Tema.bordaSutil());
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

        g2.dispose();
        super.paintComponent(g);
    }

    private String formatarTempo(Tarefa t) {
        if (t.isConcluida()) return "Concluída";
        long minutos = Duration.between(t.getUltimaAtualizacao(), LocalDateTime.now()).toMinutes();
        if (minutos < 1) return "Atualizado agora";
        if (minutos < 60) return "Parado há " + minutos + " min";
        long horas = minutos / 60;
        if (horas < 24) return "Parado há " + horas + "h";
        return "Parado há " + (horas / 24) + " dia(s)";
    }
}
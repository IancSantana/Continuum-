package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.GeneralPath;

public class PainelModoConcentrado extends JPanel {
    private Timer timerAnimacao;
    private Timer timerSegundos;
    private float faseOnda = 0.0f;
    private int segundosFoco = 0;

    private JLabel lblTarefaEmFoco;
    private JLabel lblEtapaAtual;
    private JLabel lblCronometro;

    public PainelModoConcentrado(Runnable aoSair, Runnable aoConcluirEtapaNoFoco) {
        setLayout(new BorderLayout());
        setBackground(new Color(12, 14, 19));

        // --- TOPO: Botão Sair ---
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 18));
        topo.setOpaque(false);

        BotaoEstilizado btnSair = new BotaoEstilizado("Voltar às Tarefas", new Color(34, 38, 48), Color.WHITE);
        btnSair.addActionListener(e -> {
            parar();
            aoSair.run();
        });
        topo.add(btnSair);
        add(topo, BorderLayout.NORTH);

        // --- BASE: Informações da Sessão ---
        JPanel base = new JPanel();
        base.setLayout(new BoxLayout(base, BoxLayout.Y_AXIS));
        base.setOpaque(false);
        base.setBorder(new EmptyBorder(10, 20, 34, 20));

        lblTarefaEmFoco = new JLabel("Foco Profundo");
        lblTarefaEmFoco.setFont(new Font(Tema.FAMILIA_FONTE, Font.BOLD, 22));
        lblTarefaEmFoco.setForeground(new Color(245, 240, 225));
        lblTarefaEmFoco.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblEtapaAtual = new JLabel("Mantenha a atenção na etapa atual");
        lblEtapaAtual.setFont(Tema.FONTE_CORPO);
        lblEtapaAtual.setForeground(new Color(180, 175, 160));
        lblEtapaAtual.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblCronometro = new JLabel("00:00");
        lblCronometro.setFont(new Font(Tema.FAMILIA_FONTE, Font.BOLD, 28));
        lblCronometro.setForeground(Tema.dourado());
        lblCronometro.setAlignmentX(Component.CENTER_ALIGNMENT);

        BotaoEstilizado btnAvancar = new BotaoEstilizado("Concluir Etapa Atual (+10 XP)", Tema.dourado(), new Color(20, 20, 20));
        btnAvancar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAvancar.addActionListener(e -> aoConcluirEtapaNoFoco.run());

        base.add(lblTarefaEmFoco);
        base.add(Box.createVerticalStrut(6));
        base.add(lblEtapaAtual);
        base.add(Box.createVerticalStrut(14));
        base.add(lblCronometro);
        base.add(Box.createVerticalStrut(18));
        base.add(btnAvancar);

        add(base, BorderLayout.SOUTH);

        // Timer de animação (~33 FPS)
        timerAnimacao = new Timer(30, e -> {
            faseOnda += 0.012f;
            if (faseOnda >= 1.0f) faseOnda = 0.0f;
            repaint();
        });

        // Timer do cronômetro (1 segundo)
        timerSegundos = new Timer(1000, e -> {
            segundosFoco++;
            int min = segundosFoco / 60;
            int seg = segundosFoco % 60;
            lblCronometro.setText(String.format("%02d:%02d", min, seg));
        });
    }

    public void iniciar(Tarefa tarefaFoco) {
        segundosFoco = 0;
        lblCronometro.setText("00:00");
        atualizarTarefa(tarefaFoco);
        timerAnimacao.start();
        timerSegundos.start();
    }

    public void atualizarTarefa(Tarefa tarefaFoco) {
        if (tarefaFoco != null) {
            lblTarefaEmFoco.setText(tarefaFoco.getTitulo());
            lblEtapaAtual.setText("Etapa atual: " + tarefaFoco.getOndeParei());
        } else {
            lblTarefaEmFoco.setText("Sessão de Foco Livre");
            lblEtapaAtual.setText("Nenhuma pendência ativa no momento");
        }
    }

    public void parar() {
        timerAnimacao.stop();
        timerSegundos.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth() / 2;
        int cy = (getHeight() / 2) - 45;

        // 1. Halo dourado suave atrás do cérebro
        RadialGradientPaint brilho = new RadialGradientPaint(
            new Point(cx, cy),
            120f,
            new float[]{0.0f, 1.0f},
            new Color[]{new Color(245, 185, 45, 55), new Color(245, 185, 45, 0)}
        );
        g2.setPaint(brilho);
        g2.fillOval(cx - 120, cy - 120, 240, 240);

        // 2. Ondas douradas pequenas irradiando do centro (3 anéis defasados)
        for (int i = 0; i < 3; i++) {
            float progresso = (faseOnda + (i * 0.33f)) % 1.0f;
            int raio = (int) (36 + progresso * 95);
            int alpha = (int) ((1.0f - progresso) * 160);

            g2.setStroke(new BasicStroke(2.2f * (1.0f - progresso * 0.5f)));
            g2.setColor(new Color(251, 191, 36, Math.max(0, Math.min(255, alpha))));
            g2.drawOval(cx - raio, cy - raio, raio * 2, raio * 2);
        }

        // 3. Desenho Vetorial do Cérebro no Centro
        desenharCerebro(g2, cx, cy);

        g2.dispose();
    }

    private void desenharCerebro(Graphics2D g2, int cx, int cy) {
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        GeneralPath esq = new GeneralPath();
        esq.moveTo(cx - 2, cy - 28);
        esq.curveTo(cx - 22, cy - 32, cx - 36, cy - 18, cx - 32, cy - 4);
        esq.curveTo(cx - 42, cy + 4, cx - 38, cy + 22, cx - 22, cy + 25);
        esq.curveTo(cx - 16, cy + 33, cx - 4, cy + 31, cx - 2, cy + 22);
        esq.closePath();

        GeneralPath dir = new GeneralPath();
        dir.moveTo(cx + 2, cy - 28);
        dir.curveTo(cx + 22, cy - 32, cx + 36, cy - 18, cx + 32, cy - 4);
        dir.curveTo(cx + 42, cy + 4, cx + 38, cy + 22, cx + 22, cy + 25);
        dir.curveTo(cx + 16, cy + 33, cx + 4, cy + 31, cx + 2, cy + 22);
        dir.closePath();

        g2.setColor(new Color(245, 185, 45, 45));
        g2.fill(esq);
        g2.fill(dir);

        g2.setColor(new Color(252, 211, 77));
        g2.draw(esq);
        g2.draw(dir);

        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx - 24, cy - 16, 14, 12, 30, 170);
        g2.drawArc(cx - 26, cy + 2, 16, 12, 140, 180);
        g2.drawArc(cx + 10, cy - 16, 14, 12, -20, 170);
        g2.drawArc(cx + 10, cy + 2, 16, 12, -140, 180);
    }
}
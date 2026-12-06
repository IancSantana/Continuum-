package src;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Objects;

public class Tarefa extends EntidadeBase {
    private String titulo;
    private String ondeParei;
    private LocalDateTime ultimaAtualizacao;
    private boolean concluida;
    private ArrayList<String> historicoEtapas;

    public Tarefa(String titulo, String ondeParei, LocalDateTime dataCriacao, LocalDateTime ultimaAtualizacao, boolean concluida, ArrayList<String> historicoEtapas) {
        super(null, dataCriacao);
        this.titulo = titulo;
        this.ondeParei = ondeParei;
        this.ultimaAtualizacao = (ultimaAtualizacao != null) ? ultimaAtualizacao : this.dataCriacao;
        this.concluida = concluida;
        this.historicoEtapas = (historicoEtapas != null) ? historicoEtapas : new ArrayList<>();
    }

    public Tarefa(String id, String titulo, String ondeParei, LocalDateTime dataCriacao, LocalDateTime ultimaAtualizacao, boolean concluida, ArrayList<String> historicoEtapas) {
        super(id, dataCriacao);
        this.titulo = titulo;
        this.ondeParei = ondeParei;
        this.ultimaAtualizacao = (ultimaAtualizacao != null) ? ultimaAtualizacao : this.dataCriacao;
        this.concluida = concluida;
        this.historicoEtapas = (historicoEtapas != null) ? historicoEtapas : new ArrayList<>();
    }

    public String getTitulo() { return titulo; }
    public String getOndeParei() { return ondeParei; }
    public void setOndeParei(String ondeParei) {
        this.ondeParei = ondeParei;
        this.ultimaAtualizacao = LocalDateTime.now();
    }
    public LocalDateTime getUltimaAtualizacao() { return ultimaAtualizacao; }
    public boolean isConcluida() { return concluida; }
    public ArrayList<String> getHistoricoEtapas() { return historicoEtapas; }

    public void avancarEtapa(String oQueFoiFeito, String proximoPasso) {
        String carimbo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        historicoEtapas.add("[" + carimbo + "] Concluido: " + oQueFoiFeito);
        this.ondeParei = proximoPasso;
        this.ultimaAtualizacao = LocalDateTime.now();
    }

    public void setConcluida(boolean concluida) {
        if (concluida && !this.concluida) {
            String carimbo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
            historicoEtapas.add("[" + carimbo + "] Tarefa finalizada (" + this.ondeParei + ")");
        }
        this.concluida = concluida;
        this.ultimaAtualizacao = LocalDateTime.now();
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), titulo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!super.equals(obj)) return false;
        Tarefa other = (Tarefa) obj;
        return Objects.equals(titulo, other.titulo);
    }
}
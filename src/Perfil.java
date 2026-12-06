package src;
import java.awt.Color;
import java.time.LocalDateTime;
import java.util.Objects;

public class Perfil extends EntidadeBase {
    private String nome;
    private String corHex;
    private int xp;

    public Perfil(String nome, String corHex) {
        super();
        this.nome = nome;
        this.corHex = corHex;
        this.xp = 0;
    }

    public Perfil(String id, String nome, String corHex, int xp) {
        super(id, LocalDateTime.now());
        this.nome = nome;
        this.corHex = corHex;
        this.xp = Math.max(0, xp);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCorHex() { return corHex; }
    public void setCorHex(String corHex) { this.corHex = corHex; }
    public int getXp() { return xp; }

    public int getNivel() {
        return (xp / 100) + 1;
    }

    public int getProgressoNivel() {
        return xp % 100;
    }

    public boolean adicionarXp(int pontos) {
        int nivelAntes = getNivel();
        this.xp += pontos;
        return getNivel() > nivelAntes;
    }

    public Color getColor() {
        try {
            return Color.decode(corHex);
        } catch (Exception e) {
            return new Color(99, 102, 241);
        }
    }

    public String getIniciais() {
        if (nome == null || nome.trim().isEmpty()) return "?";
        String[] partes = nome.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return ("" + partes[0].charAt(0) + partes[partes.length - 1].charAt(0)).toUpperCase();
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), nome);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!super.equals(obj)) return false;
        Perfil other = (Perfil) obj;
        return Objects.equals(nome, other.nome);
    }
}
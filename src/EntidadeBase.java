package src;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public abstract class EntidadeBase {
    protected String id;
    protected LocalDateTime dataCriacao;

    public EntidadeBase() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.dataCriacao = LocalDateTime.now();
    }

    public EntidadeBase(String id, LocalDateTime dataCriacao) {
        this.id = (id != null && !id.isEmpty()) ? id : UUID.randomUUID().toString().substring(0, 8);
        this.dataCriacao = (dataCriacao != null) ? dataCriacao : LocalDateTime.now();
    }

    public String getId() { return id; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        EntidadeBase other = (EntidadeBase) obj;
        return Objects.equals(id, other.id);
    }
}
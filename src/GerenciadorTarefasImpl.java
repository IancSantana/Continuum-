package src;
import java.util.ArrayList;

public class GerenciadorTarefasImpl implements GerenciadorTarefas {
    private String perfilId;
    private ArrayList<Tarefa> tarefas;

    public GerenciadorTarefasImpl(String perfilId, ArrayList<Tarefa> tarefasIniciais) {
        this.perfilId = perfilId;
        this.tarefas = (tarefasIniciais != null) ? tarefasIniciais : new ArrayList<>();
    }

    @Override
    public void cadastrarTarefa(Tarefa tarefa) throws TarefaException {
        if (tarefa == null || tarefa.getTitulo() == null || tarefa.getTitulo().trim().isEmpty()) {
            throw new TarefaException("O titulo da tarefa nao pode ficar vazio.");
        }
        for (Tarefa t : tarefas) {
            if (t.getTitulo().equalsIgnoreCase(tarefa.getTitulo().trim()) && !t.isConcluida()) {
                throw new TarefaException("Ja existe uma tarefa pendente com o titulo '" + tarefa.getTitulo() + "'.");
            }
        }
        tarefas.add(0, tarefa);
        salvarDados();
    }

    @Override
    public ArrayList<Tarefa> pesquisarTarefas(String termo) throws TarefaException {
        if (termo == null || termo.trim().isEmpty()) {
            throw new TarefaException("Digite um termo para pesquisar.");
        }
        String busca = termo.trim().toLowerCase();
        ArrayList<Tarefa> encontradas = new ArrayList<>();

        for (Tarefa t : tarefas) {
            boolean bateTitulo = t.getTitulo().toLowerCase().contains(busca);
            boolean bateEtapa = t.getOndeParei() != null && t.getOndeParei().toLowerCase().contains(busca);
            if (bateTitulo || bateEtapa) {
                encontradas.add(t);
            }
        }

        if (encontradas.isEmpty()) {
            throw new TarefaException("Nenhuma tarefa encontrada contendo: '" + termo + "'.");
        }
        return encontradas;
    }

    @Override
    public void avancarEtapaTarefa(Tarefa tarefa, String feito, String proximo) throws TarefaException {
        if (tarefa == null || !tarefas.contains(tarefa)) {
            throw new TarefaException("Tarefa nao encontrada no sistema.");
        }
        if (tarefa.isConcluida()) {
            throw new TarefaException("Nao e possivel avancar etapas de uma tarefa ja concluida.");
        }
        tarefa.avancarEtapa(feito, proximo);
        salvarDados();
    }

    @Override
    public void concluirTarefa(Tarefa tarefa) throws TarefaException {
        if (tarefa == null || !tarefas.contains(tarefa)) {
            throw new TarefaException("Tarefa nao encontrada para conclusao.");
        }
        if (tarefa.isConcluida()) {
            throw new TarefaException("Esta tarefa ja esta marcada como concluida.");
        }
        tarefa.setConcluida(true);
        salvarDados();
    }

    @Override
    public void removerTarefa(Tarefa tarefa) throws TarefaException {
        if (tarefa == null || !tarefas.remove(tarefa)) {
            throw new TarefaException("Nao foi possivel remover: tarefa inexistente.");
        }
        salvarDados();
    }

    @Override
    public ArrayList<Tarefa> listarTodas() {
        return tarefas;
    }

    @Override
    public void salvarDados() {
        GerenciadorJson.salvarTarefas(perfilId, tarefas);
    }
}
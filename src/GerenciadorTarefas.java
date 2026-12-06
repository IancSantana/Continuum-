package src;
import java.util.ArrayList;

public interface GerenciadorTarefas {
    void cadastrarTarefa(Tarefa tarefa) throws TarefaException;
    ArrayList<Tarefa> pesquisarTarefas(String termo) throws TarefaException;
    void avancarEtapaTarefa(Tarefa tarefa, String feito, String proximo) throws TarefaException;
    void concluirTarefa(Tarefa tarefa) throws TarefaException;
    void removerTarefa(Tarefa tarefa) throws TarefaException;
    ArrayList<Tarefa> listarTodas();
    void salvarDados();
}
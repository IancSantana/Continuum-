package src;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GerenciadorJson {
    private static final String ARQUIVO_PERFIS = "perfis.json";
    private static final String ARQUIVO_CONFIG = "config.json";
    private static final String SEPARADOR_ETAPAS = "|||";

    public static void salvarConfig() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO_CONFIG), StandardCharsets.UTF_8))) {
            writer.write("{\n  \"modoNoturno\": " + Tema.modoNoturno + "\n}");
        } catch (IOException e) {
            System.err.println("Erro ao salvar config: " + e.getMessage());
        }
    }

    public static void carregarConfig() {
        File arquivo = new File(ARQUIVO_CONFIG);
        if (!arquivo.exists()) return;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String linha;
            while ((linha = reader.readLine()) != null) {
                sb.append(linha).append("\n");
            }
            Tema.modoNoturno = sb.toString().contains("\"modoNoturno\": true");
        } catch (IOException ignored) {}
    }

    public static void salvarPerfis(ArrayList<Perfil> perfis) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO_PERFIS), StandardCharsets.UTF_8))) {
            writer.write("[\n");
            for (int i = 0; i < perfis.size(); i++) {
                Perfil p = perfis.get(i);
                writer.write("  {\n");
                writer.write("    \"id\": \"" + escapar(p.getId()) + "\",\n");
                writer.write("    \"nome\": \"" + escapar(p.getNome()) + "\",\n");
                writer.write("    \"corHex\": \"" + escapar(p.getCorHex()) + "\",\n");
                writer.write("    \"xp\": " + p.getXp() + "\n");
                writer.write("  }");
                if (i < perfis.size() - 1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
        } catch (IOException e) {
            System.err.println("Erro ao salvar perfis: " + e.getMessage());
        }
    }

    public static ArrayList<Perfil> carregarPerfis() {
        ArrayList<Perfil> lista = new ArrayList<>();
        File arquivo = new File(ARQUIVO_PERFIS);

        if (!arquivo.exists()) {
            lista.add(new Perfil("Estudante", "#6366F1"));
            salvarPerfis(lista);
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String linha;
            while ((linha = reader.readLine()) != null) {
                sb.append(linha).append("\n");
            }

            Pattern padraoObjeto = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher matcher = padraoObjeto.matcher(sb.toString());

            while (matcher.find()) {
                String bloco = matcher.group(1);
                String id = extrairCampoString(bloco, "id");
                String nome = extrairCampoString(bloco, "nome");
                String cor = extrairCampoString(bloco, "corHex");
                int xp = extrairCampoInt(bloco, "xp");

                if (!id.isEmpty() && !nome.isEmpty()) {
                    lista.add(new Perfil(id, nome, cor.isEmpty() ? "#6366F1" : cor, xp));
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler perfis: " + e.getMessage());
        }
        return lista;
    }

    public static void atualizarPerfil(Perfil perfilAtualizado) {
        ArrayList<Perfil> todos = carregarPerfis();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).equals(perfilAtualizado) || todos.get(i).getId().equals(perfilAtualizado.getId())) {
                todos.set(i, perfilAtualizado);
                break;
            }
        }
        salvarPerfis(todos);
    }

    public static void excluirArquivoTarefasDoPerfil(String perfilId) {
        File arquivo = new File("tarefas_" + perfilId + ".json");
        if (arquivo.exists()) {
            arquivo.delete();
        }
    }

    public static void salvarTarefas(String perfilId, ArrayList<Tarefa> tarefas) {
        String nomeArquivo = "tarefas_" + perfilId + ".json";
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(nomeArquivo), StandardCharsets.UTF_8))) {
            writer.write("[\n");
            for (int i = 0; i < tarefas.size(); i++) {
                Tarefa t = tarefas.get(i);
                String etapasUnidas = String.join(SEPARADOR_ETAPAS, t.getHistoricoEtapas());

                writer.write("  {\n");
                writer.write("    \"id\": \"" + escapar(t.getId()) + "\",\n");
                writer.write("    \"titulo\": \"" + escapar(t.getTitulo()) + "\",\n");
                writer.write("    \"ondeParei\": \"" + escapar(t.getOndeParei()) + "\",\n");
                writer.write("    \"dataCriacao\": \"" + t.getDataCriacao().toString() + "\",\n");
                writer.write("    \"ultimaAtualizacao\": \"" + t.getUltimaAtualizacao().toString() + "\",\n");
                writer.write("    \"concluida\": " + t.isConcluida() + ",\n");
                writer.write("    \"etapas\": \"" + escapar(etapasUnidas) + "\"\n");
                writer.write("  }");
                if (i < tarefas.size() - 1) writer.write(",");
                writer.write("\n");
            }
            writer.write("]");
        } catch (IOException e) {
            System.err.println("Erro ao salvar tarefas: " + e.getMessage());
        }
    }

    public static ArrayList<Tarefa> carregarTarefas(String perfilId) {
        File arquivo = new File("tarefas_" + perfilId + ".json");
        ArrayList<Tarefa> lista = new ArrayList<>();

        if (!arquivo.exists()) {
            salvarTarefas(perfilId, lista);
            return lista;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String linha;
            while ((linha = reader.readLine()) != null) {
                sb.append(linha).append("\n");
            }

            Pattern padraoObjeto = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
            Matcher matcherObjeto = padraoObjeto.matcher(sb.toString());

            while (matcherObjeto.find()) {
                String bloco = matcherObjeto.group(1);
                String id = extrairCampoString(bloco, "id");
                String titulo = extrairCampoString(bloco, "titulo");
                String ondeParei = extrairCampoString(bloco, "ondeParei");
                String dataCriacaoStr = extrairCampoString(bloco, "dataCriacao");
                String ultimaAttStr = extrairCampoString(bloco, "ultimaAtualizacao");
                boolean concluida = bloco.contains("\"concluida\": true");
                String etapasStr = extrairCampoString(bloco, "etapas");

                ArrayList<String> etapas = new ArrayList<>();
                if (!etapasStr.isEmpty()) {
                    for (String item : etapasStr.split(Pattern.quote(SEPARADOR_ETAPAS))) {
                        if (!item.trim().isEmpty()) etapas.add(item);
                    }
                }

                if (titulo != null && !dataCriacaoStr.isEmpty()) {
                    LocalDateTime criacao = LocalDateTime.parse(dataCriacaoStr);
                    LocalDateTime att = !ultimaAttStr.isEmpty() ? LocalDateTime.parse(ultimaAttStr) : criacao;
                    lista.add(new Tarefa(id, titulo, ondeParei, criacao, att, concluida, etapas));
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler tarefas: " + e.getMessage());
        }

        return lista;
    }

    private static String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }

    private static String extrairCampoString(String bloco, String chave) {
        Pattern p = Pattern.compile("\"" + chave + "\":\\s*\"(.*?)\"");
        Matcher m = p.matcher(bloco);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : "";
    }

    private static int extrairCampoInt(String bloco, String chave) {
        Pattern p = Pattern.compile("\"" + chave + "\":\\s*(\\d+)");
        Matcher m = p.matcher(bloco);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
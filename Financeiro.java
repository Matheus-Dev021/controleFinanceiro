import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Main {
    private static List<Double> despesas = new ArrayList<>();
    private static List<Double> receitas = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            while (true) {
                System.out.println("1. Adicionar Despesa\n2. Adicionar Receita\n3. Ver Saldo\n4. Rastrear Ação\n5. Sair");
                int opcao = scanner.nextInt();
                scanner.nextLine(); // Consumir a quebra de linha pendente

                if (opcao == 1) {
                    System.out.print("Valor despesa: ");
                    double valor = scanner.nextDouble();
                    scanner.nextLine(); // Consumir quebra de linha
                    despesas.add(valor);
                } else if (opcao == 2) {
                    System.out.print("Valor receita: ");
                    double valor = scanner.nextDouble();
                    scanner.nextLine(); // Consumir quebra de linha
                    receitas.add(valor);
                } else if (opcao == 3) {
                    double saldo = receitas.stream().mapToDouble(Double::doubleValue).sum() -
                                   despesas.stream().mapToDouble(Double::doubleValue).sum();
                    System.out.printf("Saldo: R$ %.2f%n", saldo);
                } else if (opcao == 4) {
                    System.out.print("Símbolo da ação (ex: AAPL): ");
                    String symbol = scanner.nextLine().trim().toUpperCase();
                    try {
                        double preco = getStockPrice(symbol);
                        System.out.printf("Preço atual de %s: $%.2f%n", symbol, preco);
                    } catch (IOException e) {
                        System.out.println("Erro ao buscar preço: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Símbolo inválido ou erro na resposta da API.");
                    }
                } else if (opcao == 5) {
                    System.out.println("Saindo...");
                    break;
                } else {
                    System.out.println("Opção inválida.");
                }
            }
        } finally {
            scanner.close();
        }
    }

    private static double getStockPrice(String symbol) throws IOException {
        OkHttpClient client = new OkHttpClient();
        String apiKey = "sua-api-key"; // Substitua pela sua chave real
        String url = "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=" + symbol + "&apikey=" + apiKey;
        Request request = new Request.Builder().url(url).build();
        Response response = client.newCall(request).execute();

        if (!response.isSuccessful()) {
            throw new IOException("Erro na requisição HTTP: " + response.code());
        }

        String jsonData = response.body().string();
        JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();

        JsonObject globalQuote = jsonObject.getAsJsonObject("Global Quote");
        if (globalQuote == null || !globalQuote.has("05. price")) {
            throw new IOException("Dados da ação não encontrados.");
        }

        return globalQuote.get("05. price").getAsDouble();
    }
}
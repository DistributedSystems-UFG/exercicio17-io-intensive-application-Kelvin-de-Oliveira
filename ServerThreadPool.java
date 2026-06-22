import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ServerThreadPool {
    static final int PORT        = 5003;
    static final int POOL_SIZE   = 100;    // número fixo de threads
    static final String DATA_FILE = "data.txt";

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE);
        System.out.println("Thread-pool server listening on port " + PORT
            + " (pool size: " + POOL_SIZE + ")");

        while (true) {
            Socket client = server.accept();
            // submete a tarefa ao pool — não cria thread nova, reutiliza uma existente
            pool.submit(() -> handleRequest(client));
        }
    }

    static void handleRequest(Socket client) {
        try (
            BufferedReader in  = new BufferedReader(new InputStreamReader(client.getInputStream()));
            PrintWriter    out = new PrintWriter(client.getOutputStream(), true)
        ) {
            String query = in.readLine();
            out.println(searchFile(query));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    static String searchFile(String query) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.toLowerCase().startsWith(query.toLowerCase())) {
                reader.close();
                return line;
            }
        }
        reader.close();
        return "NOT_FOUND";
    }
}
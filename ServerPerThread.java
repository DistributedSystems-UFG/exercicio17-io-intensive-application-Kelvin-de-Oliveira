import java.io.*;
import java.net.*;

public class ServerPerThread {
    static final int PORT = 5002;
    static final String DATA_FILE = "data.txt";

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(PORT);
        System.out.println("Per-thread server listening on port " + PORT);

        while (true) {
            Socket client = server.accept();
            // cria uma nova thread para cada requisição
            new Thread(() -> handleRequest(client)).start();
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
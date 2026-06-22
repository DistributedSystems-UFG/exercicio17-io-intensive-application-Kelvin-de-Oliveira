import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class Client {

    static final int TOTAL_REQUESTS    = 5000;
    static final int CONCURRENT_CLIENTS = 200;   // clientes simultâneos
    static final String QUERY          = "Brazil";

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java Client <host> <port>");
            System.exit(1);
        }
        String host = args[0];
        int    port = Integer.parseInt(args[1]);

        System.out.printf("Benchmarking %s:%d with %d requests (%d concurrent)%n",
            host, port, TOTAL_REQUESTS, CONCURRENT_CLIENTS);

        ExecutorService pool = Executors.newFixedThreadPool(CONCURRENT_CLIENTS);
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger errors  = new AtomicInteger(0);

        long start = System.currentTimeMillis();

        CountDownLatch latch = new CountDownLatch(TOTAL_REQUESTS);

        for (int i = 0; i < TOTAL_REQUESTS; i++) {
            pool.submit(() -> {
                try {
                    Socket socket = new Socket(host, port);
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                    out.println(QUERY);
                    String response = in.readLine();
                    if (response != null && !response.equals("NOT_FOUND"))
                        success.incrementAndGet();
                    socket.close();
                } catch (Exception e) {
                    errors.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // espera todas as requisições terminarem
        long elapsed = System.currentTimeMillis() - start;

        pool.shutdown();

        double rps = TOTAL_REQUESTS / (elapsed / 1000.0);
        System.out.println("─".repeat(45));
        System.out.printf("Total time  : %d ms%n", elapsed);
        System.out.printf("Success     : %d%n", success.get());
        System.out.printf("Errors      : %d%n", errors.get());
        System.out.printf("Throughput  : %.1f req/s%n", rps);
        System.out.println("─".repeat(45));
    }
}
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class LoadTester {
    public static void main(String[] args) throws Exception {
        String type = args.length > 0 ? args[0] : "db";
        String url = "http://localhost:8080/api/sale/" + type + "/1";
        int requests = 100;
        int threads = 100;

        System.out.println("=========================================");
        System.out.println("Running Load Test: " + type.toUpperCase());
        System.out.println("Requests: " + requests + ", Threads: " + threads);
        System.out.println("Target: " + url);
        System.out.println("=========================================");

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger fail = new AtomicInteger(0);

        long start = System.currentTimeMillis();

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        for (int i = 0; i < requests; i++) {
            executor.submit(() -> {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .POST(HttpRequest.BodyPublishers.noBody())
                            .build();
                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                    if (response.statusCode() == 200) {
                        success.incrementAndGet();
                    } else if (response.statusCode() == 409) {
                        fail.incrementAndGet(); // Optimistic Lock Failure
                        // System.out.println("Optimistic Lock Conflict!");
                    } else {
                        fail.incrementAndGet();
                    }
                } catch (Exception e) {
                    fail.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.MINUTES);

        long end = System.currentTimeMillis();
        long duration = end - start;

        System.out.println("\nTest Finished.");
        System.out.println("Duration: " + duration + " ms");
        System.out.println("Successful Sales: " + success.get());
        System.out.println("Failed/StockOut: " + fail.get());
        System.out.println("Throughput: " + (requests / (duration / 1000.0)) + " req/sec");
        System.out.println("=========================================");
    }
}

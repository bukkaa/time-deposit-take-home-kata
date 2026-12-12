package org.ikigaidigital;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.undertow.Undertow;
import org.ikigaidigital.adapter.out.persistence.PostgresContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class ApiTest {
    private static final Clock TODAY = Clock.fixed(Instant.parse("2025-03-01T12:00:00Z"), ZoneOffset.UTC);
    private static final ObjectMapper JSON = new ObjectMapper();

    private static final HttpClient client = HttpClient.newHttpClient();
    private static Undertow server;
    private static String baseUrl;

    @BeforeAll
    static void start() {
        server = App.start(PostgresContainer.dataSource(), TODAY, "localhost", 0);
        InetSocketAddress address = (InetSocketAddress) server.getListenerInfo().get(0).getAddress();
        baseUrl = "http://localhost:" + address.getPort();
    }

    @AfterAll
    static void stop() {
        server.stop();
    }

    @BeforeEach
    void seed() {
        PostgresContainer.clear();
        PostgresContainer.execute("""
            INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
            VALUES (1, 'basic', '2025-01-01', 1200.00)
            """);
        PostgresContainer.execute("""
            INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
            VALUES (10, 1, 25.00, '2025-02-15')
            """);
    }

    @Test
    void returnsDepositsInTheContractShape() throws Exception {
        HttpResponse<String> response = get("/time-deposits");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type")).contains("application/json");
        assertThat(response.body()).isEqualTo(
            "[{\"id\":1,\"planType\":\"basic\",\"balance\":1200.00,\"openedDate\":\"2025-01-01\","
                + "\"lastInterestAppliedDate\":null,"
                + "\"withdrawals\":[{\"id\":10,\"amount\":25.00,\"date\":\"2025-02-15\"}]}]");
    }

    @Test
    void updatesBalancesAsOfTheGivenDate() throws Exception {
        HttpResponse<String> response = post("/time-deposits/balance-updates?date=2025-02-20");

        assertThat(response.statusCode()).isEqualTo(204);
        assertThat(get("/time-deposits").body())
            .contains("\"balance\":1201.00", "\"lastInterestAppliedDate\":\"2025-02-20\"");
    }

    @Test
    void updatesBalancesAsOfTodayWithoutADate() throws Exception {
        assertThat(post("/time-deposits/balance-updates").statusCode()).isEqualTo(204);

        assertThat(get("/time-deposits").body())
            .contains("\"balance\":1201.00", "\"lastInterestAppliedDate\":\"2025-03-01\"");
    }

    @ParameterizedTest
    @ValueSource(strings = {"01-03-2025", "2025-13-01", "+12025-03-01", ""})
    void rejectsADateThatIsNotYearMonthDay(String date) throws Exception {
        HttpResponse<String> response = post("/time-deposits/balance-updates?date=" + date.replace("+", "%2B"));

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.headers().firstValue("Content-Type")).contains("application/problem+json");
        assertThat(JSON.readTree(response.body()).get("detail").asText()).isEqualTo("Invalid date: " + date);
        assertThat(get("/time-deposits").body()).contains("\"balance\":1200.00");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/swagger", "/openapi.yaml", "/swagger-ui/swagger-ui-bundle.js"})
    void servesSwaggerUiAndTheContract(String path) throws Exception {
        assertThat(get(path).statusCode()).isEqualTo(200);
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(URI.create(baseUrl + path)).build(),
            HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build(),
            HttpResponse.BodyHandlers.ofString());
    }
}

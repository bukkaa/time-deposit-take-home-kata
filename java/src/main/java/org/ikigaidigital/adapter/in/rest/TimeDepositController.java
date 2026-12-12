package org.ikigaidigital.adapter.in.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import io.undertow.util.Methods;
import io.undertow.util.StatusCodes;
import org.ikigaidigital.application.GetAllTimeDepositsUseCase;
import org.ikigaidigital.application.UpdateAllBalancesUseCase;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;

public class TimeDepositController {
    /** LocalDate.parse also accepts signed years, which the contract does not. */
    private static final Pattern YEAR_MONTH_DAY = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final ObjectMapper json = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final GetAllTimeDepositsUseCase getAll;
    private final UpdateAllBalancesUseCase updateAll;

    public TimeDepositController(GetAllTimeDepositsUseCase getAll, UpdateAllBalancesUseCase updateAll) {
        this.getAll = getAll;
        this.updateAll = updateAll;
    }

    /** The whole API: these two routes and nothing else. */
    public List<Route> routes() {
        return List.of(
            new Route(Methods.GET, "/time-deposits", this::getTimeDeposits),
            new Route(Methods.POST, "/time-deposits/balance-updates", this::updateBalances));
    }

    private void getTimeDeposits(HttpServerExchange exchange) throws JsonProcessingException {
        List<TimeDepositResponse> body = getAll.execute().stream().map(TimeDepositResponse::from).toList();
        send(exchange, StatusCodes.OK, "application/json", body);
    }

    private void updateBalances(HttpServerExchange exchange) throws JsonProcessingException {
        Deque<String> date = exchange.getQueryParameters().get("date");
        if (date == null) {
            updateAll.execute();
        } else {
            String value = date.getFirst();
            try {
                updateAll.execute(parse(value));
            } catch (DateTimeParseException e) {
                Problem problem = new Problem(StatusCodes.BAD_REQUEST_STRING, StatusCodes.BAD_REQUEST,
                    "Invalid date: " + value);
                send(exchange, StatusCodes.BAD_REQUEST, "application/problem+json", problem);
                return;
            }
        }
        exchange.setStatusCode(StatusCodes.NO_CONTENT);
    }

    private static LocalDate parse(String value) {
        if (!YEAR_MONTH_DAY.matcher(value).matches()) {
            throw new DateTimeParseException("Not yyyy-MM-dd", value, 0);
        }
        return LocalDate.parse(value);
    }

    private void send(HttpServerExchange exchange, int status, String contentType, Object body)
            throws JsonProcessingException {
        String content = json.writeValueAsString(body);
        exchange.setStatusCode(status);
        exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, contentType);
        exchange.getResponseSender().send(content);
    }
}

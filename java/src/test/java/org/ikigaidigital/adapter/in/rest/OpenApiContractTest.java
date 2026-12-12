package org.ikigaidigital.adapter.in.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiContractTest {
    @Test
    void servesExactlyTheTwoEndpointsOfTheContract() throws IOException {
        JsonNode paths = new ObjectMapper(new YAMLFactory())
            .readTree(getClass().getResourceAsStream("/openapi.yaml"))
            .get("paths");
        List<String> contract = new ArrayList<>();
        paths.fields().forEachRemaining(path -> path.getValue().fieldNames().forEachRemaining(
            method -> contract.add(method.toUpperCase(Locale.ROOT) + " " + path.getKey())));

        List<String> served = new TimeDepositController(null, null).routes().stream()
            .map(route -> route.method() + " " + route.path())
            .toList();

        assertThat(served).hasSize(2).containsExactlyInAnyOrderElementsOf(contract);
    }
}

package org.ikigaidigital.adapter.in.rest;

import io.undertow.server.HttpHandler;
import io.undertow.util.HttpString;

public record Route(HttpString method, String path, HttpHandler handler) {
}

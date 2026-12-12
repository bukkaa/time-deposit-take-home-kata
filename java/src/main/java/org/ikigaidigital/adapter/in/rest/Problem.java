package org.ikigaidigital.adapter.in.rest;

/** RFC 9457 problem details. */
record Problem(String title, int status, String detail) {
}

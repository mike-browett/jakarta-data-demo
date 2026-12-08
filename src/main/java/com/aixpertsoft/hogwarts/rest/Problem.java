package com.aixpertsoft.hogwarts.rest;

/** An error as JSON: the HTTP status, a code a client can test, a message for people. */
public record Problem(int status, String code, String message) {
}

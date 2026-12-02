package com.club.web;

import com.club.common.ApiResponse;
import com.club.common.Json;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class ApiResponses {
    private ApiResponses() {
    }

    public static void ok(HttpServletResponse response, Object data) throws IOException {
        Json.write(response, 200, ApiResponse.ok(data));
    }

    public static void ok(HttpServletResponse response) throws IOException {
        Json.write(response, 200, ApiResponse.ok());
    }

    public static void error(HttpServletResponse response, int status, String message) throws IOException {
        Json.write(response, status, ApiResponse.error(status, message));
    }
}

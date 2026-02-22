package com.in2it.cats.adapter.v2.service;

import jakarta.servlet.http.HttpServletResponse;

public interface DLQService {

    void downloadDLQData(String connectionName, HttpServletResponse response);
}

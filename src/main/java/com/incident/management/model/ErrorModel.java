package com.incident.management.model;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

public record ErrorModel(String title, int status, List<Map<String,String>> errors) {
}

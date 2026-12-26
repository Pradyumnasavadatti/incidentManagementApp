package com.incident.management.model;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResponse<T> (List<T> content, int pageNumber, int pageSize, int totalPages, long totalItems){
    public PageResponse(List<T> content,  Page<?> page){
        this(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}

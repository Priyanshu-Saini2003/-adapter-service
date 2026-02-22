package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaginatedDataLakeResponse {
    private List<DataLakeCategoryDTO> content;
    private int pageNumber;
    private int pageSize;
    private int totalPages;
    private long totalElements;

    public PaginatedDataLakeResponse(List<DataLakeCategoryDTO> content, int pageNumber, int pageSize, int totalPages, long totalElements) {
        this.content = content;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalPages = totalPages;
        this.totalElements = totalElements;
    }
}
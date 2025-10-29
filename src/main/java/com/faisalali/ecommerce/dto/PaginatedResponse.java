package com.faisalali.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaginatedResponse<T> {

    private List<T> data;          // actual product list
    private long totalElements;    // total records in DB for this query
    private int totalPages;        // total pages based on limit
    private int currentPage;       // current page number
    private int pageSize;          // records per page
}

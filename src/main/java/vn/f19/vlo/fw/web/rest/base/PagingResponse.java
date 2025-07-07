package vn.f19.vlo.fw.web.rest.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagingResponse<T> {
    private List<T> content;
    private long total;
    private int page;
    private int size;
    private int totalPages;
} 
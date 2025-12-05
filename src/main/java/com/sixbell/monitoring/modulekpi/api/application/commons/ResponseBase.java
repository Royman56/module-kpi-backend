package com.sixbell.monitoring.modulekpi.api.application.commons;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class ResponseBase<T> {

    private T content;
    private KPage page;

    public static <T> ResponseBase<T> of(T content) {
        var responseBase = new ResponseBase<T>();
        responseBase.setContent(content);
        return responseBase;
    }

    public static <T> ResponseBase<List<T>> of(Page<T> page) {
        var responseBase = new ResponseBase<List<T>>();
        responseBase.setContent(page.getContent());
        responseBase.setPage(new KPage(page.getSize(), (page.getNumber() + 1),
                page.getTotalElements(), page.getTotalPages()));
        return responseBase;
    }

    public record KPage(Integer size, Integer number, Long totalElements, Integer totalPages) {
    }
}
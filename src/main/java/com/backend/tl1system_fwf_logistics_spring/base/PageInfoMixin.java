package com.backend.tl1system_fwf_logistics_spring.base;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public abstract class PageInfoMixin<T> {

    @JsonProperty("total")
    private long total;

    @JsonProperty("data")
    private List<T> list;

    @JsonProperty("pageNum")
    private int pageNum;

    @JsonProperty("pageSize")
    private int pageSize;

    @JsonProperty("pages")
    private int pages;

    @JsonProperty("prePage")
    private int prePage;

    @JsonProperty("nextPage")
    private int nextPage;

    @JsonProperty("isFirstPage")
    private boolean isFirstPage;

    @JsonProperty("isLastPage")
    private boolean isLastPage;

    @JsonProperty("hasPreviousPage")
    private boolean hasPreviousPage;

    @JsonProperty("hasNextPage")
    private boolean hasNextPage;

    @JsonProperty("size")
    private int size;

    @JsonProperty("startRow")
    private long startRow;

    @JsonProperty("endRow")
    private long endRow;

    @JsonProperty("navigatePages")
    private int navigatePages;

    @JsonProperty("navigatepageNums")
    private int[] navigatepageNums;

    @JsonProperty("navigateFirstPage")
    private int navigateFirstPage;

    @JsonProperty("navigateLastPage")
    private int navigateLastPage;

}

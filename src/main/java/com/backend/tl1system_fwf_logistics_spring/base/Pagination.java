package com.backend.tl1system_fwf_logistics_spring.base;


public class Pagination {
    private long page;
    private long limit;

    private long nextPage;
    private long previousPage;

    private long totalCount;
    private long totalPages;

    private long pagesToShow;
    private long startPage;
    private long endPage;

    private long offset;

    public Pagination() {
        this(1, 5, 0, 0, 5);
    }

    public Pagination(long limit2, long page2) {
        this.limit = limit2;
        this.page = page2;
    }

    public Pagination(long page, long limit, long totalCount, long totalPages, long pagesToShow) {
        this.page = page;
        this.limit = limit;
        this.totalCount = totalCount;
        this.totalPages = totalPages;
        this.pagesToShow = pagesToShow;
    }

    public long getPage() {
        return page;
    }

    public void setPage(long currentPage) {
        this.page = (currentPage <= 1) ? 1 : currentPage;
    }

    public long getLimit() {
        return limit;
    }

    public void setLimit(long limit) {
        this.limit = limit;
    }

    public long getTotalPages() {
        return (int) Math.ceil((double) this.totalCount / limit);
    }

    public void setTotalPages(long totalPages) {
        this.totalPages = totalPages;
    }

    public long getOffset() {
        return (this.page - 1) * this.limit;
    }

    public long getNextPage() {
        return page >= getTotalPages() ? getTotalPages() : page + 1;
    }

    public long getPreviousPage() {
        return (page <= 1) ? 1 : page - 1;
    }

    public long getStartPage() {
        return startPage;
    }

    public long getEndPage() {
        return endPage;
    }

    public long getPagesToShow() {
        return pagesToShow;
    }

    public void setPagesToShow(long pagesToShow) {
        this.pagesToShow = pagesToShow;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(long totalCount) {
        this.totalCount = totalCount;
        this.setStartPageEndPage(getTotalPages());
    }

    private void setStartPageEndPage(long totalPages) {
        long halfPagesToShow = pagesToShow / 2;

        if (totalPages <= pagesToShow) {
            startPage = 1;
            endPage = totalPages;
        } else if (page - halfPagesToShow <= 0) {
            startPage = 1;
            endPage = pagesToShow;
        } else if (page + halfPagesToShow == totalPages) {
            startPage = page - halfPagesToShow;
            endPage = totalPages;
        } else if (page + halfPagesToShow > totalPages) {
            startPage = totalPages - pagesToShow + 1;
            endPage = totalPages;
        } else {
            startPage = page - halfPagesToShow;
            endPage = page + halfPagesToShow;
        }
    }

    @Override
    public String toString() {
        return "Paging [page=" + page + ", limit=" + limit + ", nextPage=" + nextPage + ", previousPage=" + previousPage
                + ", totalCount=" + totalCount + ", totalPages=" + totalPages + ", pagesToShow=" + pagesToShow
                + ", startPage=" + startPage + ", endPage=" + endPage + ", offset=" + offset + "]";
    }
}

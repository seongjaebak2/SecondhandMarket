package com.forum.project.dto;

import lombok.Getter;

@Getter
public class Pagination {

    private int totalRecordCount; // 전체 데이터 수
    private int totalPageCount;   // 전체 페이지 수
    private int startPage;        // 현재 페이지 블록의 시작 번호 (예: 1, 11, 21...)
    private int endPage;          // 현재 페이지 블록의 끝 번호 (예: 10, 20, 30...)
    private int pageSize;         // 페이지당 보여줄 게시글 수 (DB Limit)
    private int pageBlockSize;    // 페이지 블록의 크기 (화면에 보여줄 페이지 번호 개수. 예: 10)
    private int currentPage;      // 현재 페이지 번호 (클라이언트 요청)
    private int offset;           // SQL의 OFFSET (시작 인덱스)

    // 기본 상수 설정
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int DEFAULT_PAGE_BLOCK_SIZE = 10;

    public Pagination(int totalRecordCount, int currentPage) {
        // 기본 페이징 설정으로 오버로드
        this(totalRecordCount, currentPage, DEFAULT_PAGE_SIZE, DEFAULT_PAGE_BLOCK_SIZE);
    }

    public Pagination(int totalRecordCount, int currentPage, int pageSize, int pageBlockSize) {
        this.totalRecordCount = totalRecordCount;
        this.pageSize = pageSize;
        this.pageBlockSize = pageBlockSize;

        // 1. 전체 페이지 수 계산
        this.totalPageCount = (int) Math.ceil((double) totalRecordCount / pageSize);

        // 2. 현재 페이지 번호 유효성 검사 (1페이지 미만 또는 총 페이지 초과 방지)
        this.currentPage = Math.max(1, Math.min(currentPage, Math.max(1, totalPageCount)));

        // 3. SQL OFFSET 계산 (LIMIT 시작점)
        this.offset = (this.currentPage - 1) * pageSize;

        // 4. 시작 페이지 번호 계산
        this.startPage = ((this.currentPage - 1) / pageBlockSize) * pageBlockSize + 1;

        // 5. 끝 페이지 번호 계산
        this.endPage = Math.min(this.startPage + pageBlockSize - 1, totalPageCount);

        // 데이터가 없을 경우 (totalRecordCount=0) 처리
        if (totalRecordCount == 0) {
            this.totalPageCount = 1;
            this.currentPage = 1;
            this.startPage = 1;
            this.endPage = 1;
            this.offset = 0;
        }
    }
    public boolean hasPreviousPage() {
        return startPage > 1;
    }
    public boolean hasNextPage() {
        return endPage < totalPageCount;
    }
}
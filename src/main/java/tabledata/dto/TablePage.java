package tabledata.dto;

import java.util.List;
import java.util.Map;

public class TablePage {
	
	// **기능별 주석** 페이지 조회 결과
	// 현재 페이지에 표시할 데이터 목록
	private List<Map<String, Object>> rowList;
	
	// 전체 데이터 건수
	private int totalCount;
	
	// 현재 페이지
	private int currentPage;
	
	//전체 페이지 수
	private int totalPages;
	
	// 화면에 표시할 첫 페이지 번호
	private int startPage;
	
	// 화면에 표시할 마지막 페이지 번호
	private int endPage;
	
	// 한 페이지에 표시할 데이터 수
	private int pageSize;
	
	// DB 조회 시작 위치
	private int offset;

	public List<Map<String, Object>> getRowList() {
		return rowList;
	}

	public void setRowList(List<Map<String, Object>> rowList) {
		this.rowList = rowList;
	}

	public int getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(int totalCount) {
		this.totalCount = totalCount;
	}

	public int getCurrentPage() {
		return currentPage;
	}

	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}

	public int getTotalPages() {
		return totalPages;
	}

	public void setTotalPages(int totalPages) {
		this.totalPages = totalPages;
	}

	public int getStartPage() {
		return startPage;
	}

	public void setStartPage(int startPage) {
		this.startPage = startPage;
	}

	public int getEndPage() {
		return endPage;
	}

	public void setEndPage(int endPage) {
		this.endPage = endPage;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}
	
	
}

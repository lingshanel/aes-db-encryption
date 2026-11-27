package tabledata.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TableRowRequest {
	
	// 선택한 테이블 이름
	// Service에서 허용된 테이블인지 다시 검증
	private String tableName;
	
	// 저장 후 다시 표시할 컬럼 이름
	// 저장 후 기존 조회 화면으로 돌아가기 위한 값
	private String returnColumnName;
	
	// 수정, 삭제 후 다시 표시할 페이지 번호
	// 요청에서 누락된 상태를 구분하기 위해 Integer 사용
	private Integer returnPage;
	
	// 수정 대상 행의 PK. 생성 요청에서는 null
	private Integer gid;
	
	// 삭제 대상 행의 PK 목록. 생성과 수정 요청에서는 null
	private List<Integer> gids;
	
	// gid 를 제외한 실제 컬럼 이름과 입력값
	// 일반 HashMap 은 컬럼 순서를 보장하지않음.
	// LinkedHashMap 은 JSP 와 DB 에서 전달된 컬럼 순서를 유지
	private Map<String, String> values = new LinkedHashMap<>();

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public String getReturnColumnName() {
		return returnColumnName;
	}

	public void setReturnColumnName(String returnColumnName) {
		this.returnColumnName = returnColumnName;
	}

	public Integer getGid() {
		return gid;
	}

	public void setGid(Integer gid) {
		this.gid = gid;
	}
	
	public List<Integer> getGids() {
		return gids;
	}

	public void setGids(List<Integer> gids) {
		this.gids = gids;
	}


	public Map<String, String> getValues() {
		return values;
	}

	public void setValues(Map<String, String> values) {
		this.values = values;
	}

	public Integer getReturnPage() {
		return returnPage;
	}

	public void setReturnPage(Integer returnPage) {
		this.returnPage = returnPage;
	}
	
}

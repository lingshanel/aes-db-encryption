package tabledata.service;

import java.util.List;
import java.util.Map;

import tabledata.dto.TablePage;


public interface TableDataService {

	
	// **기능별 주석** 생성(Create)
	// 입력한 전체 컬럼 값으로 새로운 행을 생성한다.
    public int insertTableRow(String tableName, Map<String,String> values);
    
	// **기능별 주석** 조회(Read)
	// 조회 가능한 테이블 목록을 조회한다
	public List<String> selectTableList();
	
    // **기능별 주석** 수정(Update)
    // 선택한 gid의 전체 컬럼 값을 수정한다.
    public int updateTableRow(
    		String tableName,
    		//수정 요청에서 gid 누락됐는지 확인하기 위해 int 대신 Integer 사용.
    		//int 사용 시 누락된 값을 null 로 받을 수 없어 0과 누락상태를 명확히 구분하기 어려움
    		Integer gid,  
    		Map<String, String> values);
    
    // **기능별 주석** 삭제(Delete)
    // 선택한 gid 목록에 해당하는 행을 삭제한다.
    public int deleteTableRows(
    		String tableName,
    		List<Integer> gids); 
	
	// 선택한 테이블의 컬럼 목록을 조회한다
	public List<Map<String, Object>> selectTableColumnList(String tableName);
	
	// 선택한 테이블의 실제 데이터를 조회한다.
	public List<Map<String, Object>> selectTableRows(String tableName);
	
	// 선택한 테이블의 현재 페이지 데이터와 페이지 정보를 조회한다.
	public TablePage selectTablePage(String tableName, int page);
	
	// 행 생성 후 이동할 마지막 페이지 번호를 조회한다.
	public int selectTableLastPage(String tableName);
	

    

    

}

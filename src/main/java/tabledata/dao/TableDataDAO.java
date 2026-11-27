package tabledata.dao;

import java.util.List;
import java.util.Map;

import org.egovframe.rte.psl.dataaccess.EgovAbstractMapper;
import org.springframework.stereotype.Repository;

@Repository("tableDataDAO")
public class TableDataDAO extends EgovAbstractMapper {
	

	// 선택한 테이블의 컬럼 목록을 조회
	public List<Map<String, Object>> selectTableColumnList(String tableName){
		return selectList("tableData.selectTableColumnList", tableName);
	}
	
	// 선택한 테이블의 실제 데이터 조회
	public List<Map<String, Object>> selectTableRows(Map<String, Object>params){
		return selectList("tableData.selectTableRows", params);
	}
	
	// 선택한 테이블의 전체 행 개수를 조회한다.
	public int selectTableRowCount(String tableName) {
		return selectOne("tableData.selectTableRowCount", tableName);
	}
	
	// 선택한 테이블의 현재 페이지 데이터를 조회한다.
	public List<Map<String, Object>> selectTablePageRows(Map<String, Object> params){
 		return selectList("tableData.selectTablePageRows", params);
	}
	
	// **기능별 주석** 생성(Create)
	// 입력한 전체 컬럼 값으로 새로운 행을 생성한다.
	public int insertTableRow(Map<String, Object> params) {
		
		return insert("tableData.insertTableRow", params);
	}
	
	// **기능별 주석** 조회(Read)
	//선택 가능한 테이블 이름 목록 조회
	public List<String> selectTableList(){
		return selectList("tableData.selectTableList");
	}
	
	// **기능별 주석** 수정(Update)
	// gid를 기준으로 선택한 행의 전체 컬럼 값을 수정한다.
	public int updateTableRow(Map<String, Object> params) {
		return update("tableData.updateTableRow", params);
	}
	
	// **기능별 주석** 삭제(Delete)
	// 선택한 gid 목록에 해당하는 행을 삭제한다
	public int deleteTableRows(Map<String, Object> params) {
		return delete("tableData.deleteTableRows", params);
	}
	
}

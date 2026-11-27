package crypto.dto;

import java.util.List;

/*테이블 컬럼의 암복호화 요청 정보 전달 DTO*/

public class CryptoRequestDto {

	/*암복호화 테이블명*/
	private String tableName;
	/*암복호화 테이블컬럼명*/
	private List<String> columns;
	/*수행할 작업종류 : Encrypt or Decrypt*/
	private String operation;
	/*암복호화 대상 행의 gid 목록*/
	private List<Integer> gids;
	
	
	public String getTableName() {
		return tableName;
	}
	public void setTableName(String tableName) {
		this.tableName = tableName;
	}
	
	public List<String> getColumns() {
		return columns;
	}
	public void setColumns(List<String> columns) {
		this.columns = columns;
	}
	
	public String getOperation() {
		return operation;
	}
	public void setOperation(String operation) {
		this.operation = operation;
	}
	public List<Integer> getGids() {
		return gids;
	}
	public void setGids(List<Integer> gids) {
		this.gids = gids;
	}
	
	
	
}

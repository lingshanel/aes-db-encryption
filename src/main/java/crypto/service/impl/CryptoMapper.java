package crypto.service.impl;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

public interface CryptoMapper {

	/*선택한 테이블 gid와 암복호화 대상 컬럼 값 조회*/
	public List<Map<String,Object>>selectTargetRows(
			@Param("tableName") String tableName,
			@Param("columns") List<String> columns,
			@Param("gids") List<Integer> gids
			);
	
	/*gid로 행을 찾아 암복호화한 컬럼 값을 같은 행에 수정*/
	public int updateTargetRow(
			@Param("tableName") String tableName,
			@Param("gid") Object gid,
			@Param("values") Map<String,Object>values
			);
	
	
}

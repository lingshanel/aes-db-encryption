package tabledata.service.impl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tabledata.dao.TableDataDAO;
import tabledata.dto.TablePage;
import tabledata.service.TableDataService;

@Service("tableDataService")
public class TableDataServiceImpl implements TableDataService {
	
	// **기능별 주석** 페이지 설정
	// 한 페이지에 표시할 데이터 수
	private static final int PAGE_SIZE = 30;
	
	// 화면에 표시할 페이지 번호 수
	private static final int PAGE_BUTTON_COUNT = 5;

    // **기능별 주석** 의존성 주입
    @Resource(name = "tableDataDAO")
    private TableDataDAO tableDataDAO;

    // **기능별 주석** 조회(Read)
    @Override
    public List<String> selectTableList(){
		return tableDataDAO.selectTableList();
    }
    
    
    // 선택한 테이블명을 검증한 후 컬럼 목록을 조회한다.
    @Override
    public List<Map<String, Object>> selectTableColumnList(String tableName){
		String validatedTableName = validateTableName(tableName);
		return tableDataDAO.selectTableColumnList(validatedTableName);
    }
    
    // 선택한 테이블명을 검증한 후 실제 행 데이터를 조회한다.
    @Override
    public List<Map<String, Object>> selectTableRows(String tableName){
    	
    	String validatedTableName = validateTableName(tableName);
    	
    	Map<String,Object> params = new HashMap<>();
    	
    	params.put("tableName", validatedTableName);
    	
		return tableDataDAO.selectTableRows(params);
    }
    
    // 선택한 테이블의 현재 페이지 데이터와 페이지 정보를 조회한다.
    @Override
    public TablePage selectTablePage(String tableName, int page){
    	
    	// 1. 테이블명 검증
    	String validatedTableName = validateTableName(tableName);
    	
    	// 2. 전체 데이터 건수 조회
    	int totalCount = tableDataDAO.selectTableRowCount(validatedTableName);
    	
    	// 3. 전체 페이지 수 계산
    	int totalPages = calculateTotalPages(totalCount);
    	
    	// 4. 요청 페이지를 실제 페이지 범위 안으로 보정
    	int currentPage = Math.max(1, Math.min(page, totalPages));
    	
    	// 5. DB 조회 시작 위치 계산
    	int offset = (currentPage -1) * PAGE_SIZE;
    	
	    	// 6. 현재 페이지를 가운데에 두고 표시할 첫 페이지 번호 계산
	    	int startPage = Math.max(
	    			1,
	    			currentPage - (PAGE_BUTTON_COUNT / 2));
	    	
	    	// 7. 현재 페이지를 가운데에 두고 표시할 마지막 페이지 번호 계산
	    	int endPage = Math.min(
	    			totalPages,
	    			currentPage + (PAGE_BUTTON_COUNT / 2));
    	
    	// 8. 현재 페이지 데이터 조회 조건 구성
    	Map<String,Object> params = new HashMap<>();
    	
    	params.put("tableName", validatedTableName);
    	params.put("pageSize", PAGE_SIZE);
    	params.put("offset", offset);
    	
    	// 9. 현재 페이지 데이터 조회
    	List<Map<String, Object>> rowList = tableDataDAO.selectTablePageRows(params);
    	
    	// 10. 페이지 조회 결과 구성
    	TablePage tablePage = new TablePage();
    	
    	tablePage.setRowList(rowList);
    	tablePage.setTotalCount(totalCount);
    	tablePage.setCurrentPage(currentPage);
    	tablePage.setTotalPages(totalPages);
    	tablePage.setStartPage(startPage);
    	tablePage.setEndPage(endPage);
    	tablePage.setPageSize(PAGE_SIZE);
    	tablePage.setOffset(offset);
    	
    	return tablePage;
    }
    
    // 행 생성 후 이동할 마지막 페이지 번호를 조회한다.
    @Override
    public int selectTableLastPage(String tableName) {
    	
    	// 1. 테이블명 검증
    	String validatedTableName = validateTableName(tableName);
    	
    	// 2. 생성 후 전체 데이터 건수 조회
    	int totalCount = tableDataDAO.selectTableRowCount(validatedTableName);
    	
    	// 3. 생성된 행이 위치한 마지막 페이지 반환
    	return calculateTotalPages(totalCount);
    }
    
    
    // **기능별 주석** 생성(Create)
    @Override
    @Transactional
    public int insertTableRow(String tableName, Map<String, String> values) {
    	
    	//1. 테이블명 검증
    	String validatedTableName = validateTableName(tableName);
    	
    	//2. 입력값 확인
    	if(values == null || values.isEmpty()) {
    		throw new IllegalArgumentException("입력값이 없습니다.");
    	}
    	
    	// 3. 선택한 테이블의 실제 컬럼 목록 조회
		List<Map<String,Object>> columnList = tableDataDAO.selectTableColumnList(validatedTableName);
    	
    	// 4. 검증된 컬럼값 구성
    	Map<String, String> validatedValues = new LinkedHashMap<>();
    	
    	for(Map<String, Object> column : columnList) {
    		
    		String columnName = String.valueOf(column.get("column_name"));
    		
    		String dataType = String.valueOf(column.get("data_type"));
    		
    		// 5. gid 와 text가 아닌 컬럼 제외
    		if("gid".equals(columnName)||!"text".equals(dataType)) {
    			continue;
    		}
    		
    		// 6. 빈 입력값을 null 로 변환
    		String value = normalizeColumnValue(values.get(columnName));
    		
    		
    		validatedValues.put(columnName, value);
    	}
    	
    	// 7. 허용되지 않은 컬럼 요청 차단.
    	for(String submittedColumn : values.keySet()) {
    		
    		if(!validatedValues.containsKey(submittedColumn)) {
    			throw new IllegalArgumentException("허용되지 않은 컬럼입니다" + submittedColumn);
    		}
    	}
    	
    	// 8. INSERT에 사용할 값 구성
    	Map<String, Object> params = new HashMap<>();
    	
    	params.put("tableName", validatedTableName);
    	
    	params.put("values", validatedValues);
    	
    	// 9. 전체 행 생성)
		int insertedRows = tableDataDAO.insertTableRow(params);
		
		// 10. 생성 결과 확인
		if(insertedRows != 1) {
			throw new IllegalStateException("행 생성에 실패했습니다.");
		}
		
		return insertedRows;
    }
    
    // **기능별 주석** 수정(Update)
    // 선택한 gid의 전체 text 컬럼 값을 수정한다
    @Override
    @Transactional
    public int updateTableRow(
    		String tableName,
    		Integer gid,
    		Map<String,String> values) {
    	
    	// 1. 테이블명 검증
    	String validatedTableName = validateTableName(tableName);
    	
    	// 2. 수정할 gid 확인
    	if(gid==null || gid <=0) {
    		throw new IllegalArgumentException("수정할 행의 gid가 올바르지 않습니다.");
    	}
    	
    	// 3. 입력값 확인
    	if(values == null || values.isEmpty()) {
    		throw new IllegalArgumentException("수정할 입력값이 없습니다.");
    	}
    	
    	// 4. 선택한 테이블의 실제 컬럼 목록 조회
    	List<Map<String, Object>>columnList = tableDataDAO.selectTableColumnList(validatedTableName);
    	
    	// 5. 검증된 컬럼값 구성
    	Map<String, String> validatedValues = new LinkedHashMap<>();
    	
    	for(Map<String,Object> column : columnList) {
    		String columnName= String.valueOf(column.get("column_name"));
    		
    		String dataType= String.valueOf(column.get("data_type"));
    		

        	// 6. gid와 text가 아닌 컬럼 제외
        	if("gid".equals(columnName) || !"text".equals(dataType)) {
        		continue;
        	}
        	
        	// 7. 빈 입력값을 null로 변환
        	String value = normalizeColumnValue(values.get(columnName));
        	
        	validatedValues.put(columnName, value);
    	}
    	
    	// 8. 허용되지 않은 컬럼 요청 차단
    	for(String submittedColumn : values.keySet()) {
    		if(!validatedValues.containsKey(submittedColumn)) {
    			throw new IllegalArgumentException("허용되지 않은 컬럼입니다: " + submittedColumn);
    		}
    	}
    	
    	// 9. Update에 사용할 값 구성
    	Map<String,Object> params = new HashMap<>();
    	
    	params.put("tableName", validatedTableName);
    	params.put("gid", gid);
    	params.put("values", validatedValues);
    	
    	// 10. 선택한 행 수행
    	int updatedRows = tableDataDAO.updateTableRow(params);
    	
    	// 11. 수정 결과 확인
    	if(updatedRows != 1) {
    		throw new IllegalArgumentException("존재하지 않는 수정 대상 행입니다.");
    	}
    	
    	return updatedRows;
    	
    }
    
    // **기능별 주석** 삭제(Delete)
    // 선택한 gid 목록에 해당하는 행을 삭제한다
    @Override
    @Transactional
    public int deleteTableRows(
    		String tableName,
    		List<Integer> gids) {
    	// 1. 테이블명 검증
    	String validatedTableName = validateTableName(tableName);
    	// 2. 삭제할 gid 목록 확인
    	if(gids == null || gids.isEmpty()) {
    		throw new IllegalArgumentException("삭제할 행이 선택되지 않았습니다.");
    	}
    	// 3. 중복 gid 확인을 위한 저장소 생성
    	Set<Integer> uniqueGids = new HashSet<>();
    	// 4. 각 gid의 값과 중복 여부 확인
    	for(Integer gid : gids) {
    		
    		if(gid == null || gid<=0) {
    			throw new IllegalArgumentException("삭제할 행의 gid가 올바르지 않습니다.");
    		}
    		
    		if(!uniqueGids.add(gid)) {
    			throw new IllegalArgumentException("중복된 gid가 포함되어 있습니다" + gid);
    		}
    	}
    	// 5. Delete에 사용할 값 구성
    	Map<String, Object> params = new HashMap<>();
    	
    	params.put("tableName", validatedTableName);
    	params.put("gids", gids);
    	// 6. 선택한 행 목록 삭제
    	int deletedRows = tableDataDAO.deleteTableRows(params);
    	
    	if(deletedRows != gids.size()) {
    		throw new IllegalArgumentException("존재하지 않는 삭제 대상 행이 포함되어 있습니다.");
    	}
    	return deletedRows;
    }
    
    
    // **기능별 주석** 페이지 계산
    // 전체 데이터 건수로 전체 페이지 수를 계산한다
    private int calculateTotalPages(int totalCount) {
    	return Math.max(1, (totalCount+PAGE_SIZE -1) / PAGE_SIZE);
    }
    
    // **기능별 주석** 공통 검증
    private String validateTableName(String tableName) {
    	
    	if(tableName == null||tableName.trim().isEmpty()) {
    		throw new IllegalArgumentException("테이블명이 비어 있습니다");
    	}
    	
    	String normalizedTableName = tableName.trim();
    	
    	if(!normalizedTableName.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
    		throw new IllegalArgumentException("잘못된 테이블명 형식입니다."); 
    	}

		List<String> allowedTables = tableDataDAO.selectTableList();
    	
    	if(!allowedTables.contains(normalizedTableName)) {
    		throw new IllegalArgumentException("허용되지 않은 테이블입니다 : " + normalizedTableName);
    	}
    	
    	
    	return normalizedTableName;
    }  
    
    // 빈 문자열과 공백 문자열을 null 로 변환한다.
    private String normalizeColumnValue(String value) {
    	if(value == null || value.trim().isEmpty()) {
    		return null;
    	}
    	
    	return value;
    }
}

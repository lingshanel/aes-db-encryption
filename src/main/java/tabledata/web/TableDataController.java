package tabledata.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import crypto.service.CryptoService;
import tabledata.dto.TablePage;
import tabledata.dto.TableRowRequest;
import tabledata.service.TableDataService;

@Controller
public class TableDataController {
	
	// **기능별 주석** 의존성 주입
	// 서비스 주입 코드
	@Resource(name = "tableDataService")
	private TableDataService tableDataService;
	
	@Resource(name ="cryptoService")
	private CryptoService cryptoService;
	
	// **기능별 주석** 생성(Create)
	// 입력한 전체 컬럼 값으로 새로운 행을 생성한다.
	@RequestMapping(
			value = "/insertTableRow.do",
			method = RequestMethod.POST)
	public String insertTableRow(
			TableRowRequest request,
			RedirectAttributes redirectAttributes) {
		
		// 1. 전체 행 생성 요청
		tableDataService.insertTableRow(
				request.getTableName(),
				request.getValues());
		
		// 2. 생성된 행이 위치한 마지막 페이지 조회
		int lastPage = tableDataService.selectTableLastPage(request.getTableName());
		
		// 3. 생성 후 기존 테이블 화면으로 이동
		redirectAttributes.addAttribute("tableName", request.getTableName());
		
		// 4. 기존 조회 컬럼이 있으면 다시 선택
		if(request.getReturnColumnName() != null && !request.getReturnColumnName().trim().isEmpty()) {
			redirectAttributes.addAttribute("columnName", request.getReturnColumnName());
		}
		
		// 5. 생성된 행이 있는 마지막 페이지로 이동
		redirectAttributes.addAttribute("page", lastPage);
		return "redirect:/esbLog0.do";
	}
	
	// **기능별 주석** 조회(Read)
	// 연계 모니터링 목록 화면을 표시한다.
	@RequestMapping("/esbLog0.do")
	public String esbLog0(@RequestParam(value = "tableName", required = false) String tableName,
			@RequestParam(value = "columnName", required = false) String columnName,
			@RequestParam(value = "page", defaultValue ="1") int page, Model model) {

		// 1. 테이블 목록 조회
		List<String> tableList = tableDataService.selectTableList();
		model.addAttribute("tableList", tableList);

		// 2. 테이블 선택 여부 확인
		if (tableName != null && !tableName.trim().isEmpty()) {

			String selectedTableName = tableName.trim();

			// 3. 선택한 테이블이 실제 조회 가능한 테이블인지 확인.
			if (tableList.contains(selectedTableName)) {

				// 4. 선택한 테이블의 컬럼 목록 조회.
				List<Map<String, Object>> columnList = tableDataService.selectTableColumnList(selectedTableName);

				model.addAttribute("selectedTableName", selectedTableName);
				model.addAttribute("columnList", columnList);

				// 5. 컬럼 선택 여부 확인
				if (columnName != null && !columnName.trim().isEmpty()) {

					String selectedColumnName = columnName.trim();
					Map<String, Object> selectedColumn = null;

					// 6. 선택한 컬럼이 실제 컬럼인지 확인
					for (Map<String, Object> column : columnList) {

						String actualColumnName = String.valueOf(column.get("column_name"));

						if (selectedColumnName.equals(actualColumnName)) {
							selectedColumn = column;
							break;
						}
					}

					// 7. 실제 컬럼일 때 선택한 테이블의 데이터 조회
					if (selectedColumn != null) {

						TablePage tablePage = tableDataService.selectTablePage(selectedTableName, page);
						List<Map<String, Object>> rowList = tablePage.getRowList();

						// 8. 선택 컬럼과 실제 데이터를 JSP 에 전달
						Map<Object, String> cryptoStatusMap = new LinkedHashMap<>();
						
						for (Map<String, Object> row : rowList) {
							
							Object gid = row.get("gid");
							Object rawValue = row.get(selectedColumnName);
							
							String value = rawValue == null
									? null
									: String.valueOf(rawValue);
							
							cryptoStatusMap.put(
									gid,
									cryptoService.getCryptoStatus(value));
						}
						
						// 9. 선택 컬럼과 실제 데이터를 JSP에 전달
						model.addAttribute("selectedColumnName", selectedColumnName);
						model.addAttribute("selectedColumn", selectedColumn);
						model.addAttribute("tablePage", tablePage);
						model.addAttribute("rowList", rowList);
						model.addAttribute("cryptoStatusMap", cryptoStatusMap);
					}
				}
			}
		}

		// esbLog0.jsp 반환
		return "esbLog0";
	}

	// **기능별 주석** 수정(Update)
	// 선택한 gid의 전체 컬럼 값을 수정한다.
	@RequestMapping(
			value = "/updateTableRow.do",
			method = RequestMethod.POST)
	public String updateTableRow(
			TableRowRequest request,
			RedirectAttributes redirectAttributes) {
		
		// 1. 선택한 행 수정 요청
		tableDataService.updateTableRow(
				request.getTableName(),
				request.getGid(),
				request.getValues());
		
		// 2. 수정 후 기존 테이블 화면으로 이동.
		redirectAttributes.addAttribute("tableName", request.getTableName());
		
		// 3. 기존 조회 컬럼이 있으면 다시 선택
		if(request.getReturnColumnName()!= null && !request.getReturnColumnName().isEmpty()) {
			redirectAttributes.addAttribute("columnName",request.getReturnColumnName());
		}
		
		// 4. 수정 전 조회하던 페이지로 이동
		redirectAttributes.addAttribute("page", resolveReturnPage(request.getReturnPage()));
		
		return "redirect:/esbLog0.do";
	}

	// **기능별 주석** 삭제(Delete)
	// 선택한 gid 목록에 해당하는 행을 삭제한다.
	@RequestMapping(
			value = "/deleteTableRows.do",
			method = RequestMethod.POST)
	public String deleteTableRows(
			TableRowRequest request,
			RedirectAttributes redirectAttributes) {
		
		// 1. 선택한 행 목록 삭제 요청
		tableDataService.deleteTableRows(
				request.getTableName(),
				request.getGids());
		
		// 2. 삭제 후 기존 테이블 화면으로 이동
		redirectAttributes.addAttribute("tableName", request.getTableName());
		
		// 3. 기존 조회 컬럼이 있으면 다시 선택.
		if(request.getReturnColumnName() != null && !request.getReturnColumnName().isEmpty()) {
			redirectAttributes.addAttribute("columnName", request.getReturnColumnName());
		}
		
		// 4. 삭제 전 조회하던 페이지로 이동
		redirectAttributes.addAttribute("page", resolveReturnPage(request.getReturnPage()));
		
		return "redirect:/esbLog0.do";
	}
	
	// **기능별 주석** 화면 이동
	// 연계 모니터링 상세 화면을 표시한다.
	@RequestMapping("/esbLog1.do")
	public String esbLog1() {
		return "esbLog1";
	}



	// **기능별 주석** 테스트 조회
	// 테이블 목록 및 선택한 테이블 정보 조회
	/*
	@RequestMapping("/test.do")
	public String test(@RequestParam(value = "tableName", required = false) String tableName, Model model) {

		// 선택 가능한 테이블 목록 조회
		List<String> tableList = tableDataService.selectTableList();

		model.addAttribute("tableList", tableList);

		// 사용자가 테이블을 선택한 경우에만 조회
		if (tableName != null && !tableName.trim().isEmpty()) {

			// 선택한 테이블의 컬럼 구조 조회 (열)
			List<Map<String, Object>> columnList = tableDataService.selectTableColumnList(tableName);

			// 선택한 테이블의 실제 데이터 조회 (행)
			List<Map<String, Object>> rowList = tableDataService.selectTableRows(tableName);

			// JSP에서 사용할 값 저장
			model.addAttribute("selectedTableName", tableName);
			model.addAttribute("columnList", columnList);
			model.addAttribute("rowList", rowList);

			// /WEB-INF/jsp/test.jsp
		}
		return "test";

	}

*/

	
	
	// **기능별 주석** 페이지 요청 보정
	// 복귀 페이지가 없거나 1보다 작으면 첫 페이지를 사용한다.
	private int resolveReturnPage(Integer returnPage) {
		if(returnPage == null || returnPage <1) {
			return 1;
		}
		return returnPage;
	}
	
}

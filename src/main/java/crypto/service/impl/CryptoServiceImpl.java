package crypto.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.nio.charset.StandardCharsets;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import crypto.dto.CryptoRequestDto;
import crypto.service.CryptoService;
import crypto.util.AES256Util;
import tabledata.service.TableDataService;

/*테이블 컬럼 암복호화 처리 Service 구현체*/
@Service("cryptoService")
public class CryptoServiceImpl implements CryptoService {

	/* AES256 암복호화에 사용하는 32바이트 임의 고정 키 입니다 */

	// 암호화된 데이터 식별 접두사
	private static final String ENCRYPTED_PREFIX = "ENC:";

	private String resolveSecretKey() {
		String secretKey = System.getenv("AES_DB_SECRET_KEY");
		if (secretKey == null || secretKey.getBytes(StandardCharsets.UTF_8).length != 32) {
			throw new IllegalStateException("AES_DB_SECRET_KEY must be exactly 32 bytes in UTF-8.");
		}
		return secretKey;
	}

	@Resource(name = "cryptoMapper")
	private CryptoMapper cryptoMapper;

	// ENC: 접두사와 실제 AES-GCM 복호화 성공 여부를 확인한다.
	private String decryptIfValid(String value) {

		if (value == null || !value.startsWith(ENCRYPTED_PREFIX)) {
			return null;
		}

		String ciphertext = value.substring(ENCRYPTED_PREFIX.length());

		if (ciphertext.isEmpty()) {
			return null;
		}

		try {
			return AES256Util.decrypt(ciphertext, resolveSecretKey());
		} catch (Exception e) {
			// 사용자가 입력한 ENC: 평문 또는 잘못된 암호문
			return null;
		}
	}

	// 컬럼 값의 실제 암호화 상태를 반환한다.
	@Override
	public String getCryptoStatus(String value) {

		if (value == null || value.isEmpty()) {
			return "EMPTY";
		}

		if (decryptIfValid(value) != null) {
			return "ENCRYPTED";
		}

		return "PLAIN";
	}

	// 선택한 데이터가 요청한 암복호화 작업에 적합한지 확인한다.
	private void validateCryptoOperation(List<Map<String, Object>> rowList, List<String> columns, String operation) {

		boolean hasPlainText = false;
		boolean hasEncryptedText = false;

		for (Map<String, Object> row : rowList) {
			for (String column : columns) {

				Object rawValue = row.get(column);

				String value = rawValue == null ? null : String.valueOf(rawValue);

				String status = getCryptoStatus(value);

				if ("PLAIN".equals(status)) {
					hasPlainText = true;
				}

				if ("ENCRYPTED".equals(status)) {
					hasEncryptedText = true;
				}

			}
		}

		// 평문과 암호문이 함께 선택된 요청 차단
		if (hasPlainText && hasEncryptedText) {
			throw new IllegalArgumentException("평문과 암호문은 함께 처리할 수 없습니다.");
		}

		// 암호화할 평문이 없는 요청 차단
		if ("ENCRYPT".equalsIgnoreCase(operation) && !hasPlainText) {
			throw new IllegalArgumentException("암호화할 평문 데이터가 없습니다");
		}

		// 복호화할 암호문이 없는 요청 차단
		if ("DECRYPT".equalsIgnoreCase(operation) && !hasEncryptedText) {
			throw new IllegalArgumentException("복호화할 암호문 데이터가 없습니다.");
		}
	}

	private String transformValue(String value, String operation) {

		// null , 빈 문자열 변경하지않음
		if (value == null || value.isEmpty()) {
			return value;
		}

		// 실제 복호화에 성공한 경우에만 암호문으로 판단한다.
		String decryptedValue = decryptIfValid(value);

		try {

			if ("ENCRYPT".equalsIgnoreCase(operation)) {

				// 이미 암호화된 값은 다시 암호화 X
				if (decryptedValue != null) {
					return value;
				}

				// ENC:로 시작하더라도 실제 암호문이 아니면 평문으로 암호화한다.
				return ENCRYPTED_PREFIX + AES256Util.encrypt(value, resolveSecretKey());
			}

			// 실제 암호문이 아닌 값은 복호화하지 않는다.
			if (decryptedValue == null) {
				return value;
			}

			return decryptedValue;

		} catch (Exception e) {
			// RuntimeException 으로 변환해 트랜젝션이 롤백되도록 처리

			throw new IllegalStateException("암복호화 처리 중 오류가 발생했습니다", e);
		}
	}

	@Override
	@Transactional
	public int processCrypto(CryptoRequestDto requestDto) {

		validateBasicRequest(requestDto);
		validateTableAndColumns(requestDto);

		String tableName = requestDto.getTableName().trim();
		String operation = requestDto.getOperation().trim();

		// 검증이 완료된 암복호화 대상 gid 목록
		List<Integer> gids = requestDto.getGids();

		List<String> columns = new ArrayList<>();

		for (String column : requestDto.getColumns()) {
			columns.add(column.trim());

		}

		/* 선택한 테이블에서 선택한 gid 와 암복호화 대상 컬럼 값 조회 */
		List<Map<String, Object>> rowList = cryptoMapper.selectTargetRows(tableName, columns, gids);

		// 요청한 gid와 실제 조회된 행의 개수가 같은지 확인
		if (rowList.size() != gids.size()) {
			throw new IllegalArgumentException("존재하지 않는 암복호화 대상 행이 포함되어 있습니다.");
		}

		// 선택 데이터가 요청한 작업에 적합한지 확인
		validateCryptoOperation(rowList, columns, operation);

		// 카운트 선언
		int updatedCount = 0;

		// 조회된 행을 하나씩 순회
		for (Map<String, Object> row : rowList) {

			// 같은 행을 Update 할 때 사용할 기본키
			Object gid = row.get("gid");

			// 현재 행에서 실제로 변경할 컬럼과 값 저장
			Map<String, Object> updateValues = new LinkedHashMap<>();

			// 사용자가 선택한 컬럼을 하나씩 순회
			for (String column : columns) {

				Object rawValue = row.get(column);

				// null 은 변경하지않음
				if (rawValue == null) {
					continue;
				}

				String value = String.valueOf(rawValue);

				// 빈 문자열은 변경하지않음
				if (value.isEmpty()) {
					continue;
				}

				String transformedValue = transformValue(value, operation);

				if (!value.equals(transformedValue)) {
					updateValues.put(column, transformedValue);
				}
			} // for (String column :columns) 종료

			// 한 행의 모든 컬럼 처리가 끝난 뒤 UPDATE
			if (!updateValues.isEmpty()) {

				if (gid == null) {
					throw new IllegalStateException("UPDATE 대상 행의 gid가 없습니다");
				}

				updatedCount += cryptoMapper.updateTargetRow(tableName, gid, updateValues);
			}
		} // for(Map<String,Object> row : rowList)종료
			// 모든 행 처리가 끝난 뒤 반환
		return updatedCount;
	}

	private void validateBasicRequest(CryptoRequestDto requestDto) {

		// Dto 객체 자체가 없을 때
		if (requestDto == null) {
			throw new IllegalArgumentException("요청 정보가 없습니다");
		}

		// Dto의 테이블명이 없거나 빈 문자열일 때
		if (requestDto.getTableName() == null || requestDto.getTableName().trim().isEmpty()) {
			throw new IllegalArgumentException("테이블명이 비어 있습니다.");
		}

		// Dto의 테이블 컬럼이 없거나 빈 목록일 때
		if (requestDto.getColumns() == null || requestDto.getColumns().isEmpty()) {
			throw new IllegalArgumentException("선택한 컬럼이 없습니다.");
		}

		// Dto의 컬럼 목록 하나씩 순회
		for (String column : requestDto.getColumns()) {

			// 컬럼이 비어있거나 컬럼이 빈 목록일때
			if (column == null || column.trim().isEmpty()) {
				throw new IllegalArgumentException("컬럼명이 비어있습니다.");
			}
		}

		// 암복호화 대상 gid 목록이 없을 떄
		if (requestDto.getGids() == null || requestDto.getGids().isEmpty()) {
			throw new IllegalArgumentException("선택한 행이 없습니다");
		}

		// 중복 gid 확인을 위한 저장소 생성
		Set<Integer> uniqueGids = new HashSet<>();

		// 요청으로 전달된 gid의 값과 중복 여부 확인
		for (Integer gid : requestDto.getGids()) {
			if (gid == null || gid <= 0) {
				throw new IllegalArgumentException("암복호화 대상 gid가 올바르지 않습니다.");
			}

			if (!uniqueGids.add(gid)) {
				throw new IllegalArgumentException("중복된 gid가 포함되어 있습니다: " + gid);
			}
		}

		// operation 에 Dto 의 Operation 데이터 저장
		String operation = requestDto.getOperation();

		// operation 이 비어있거나 operation이 Encrypt 나 Decrypt 가 아닐때
		if (operation == null
				|| !"Encrypt".equalsIgnoreCase(operation.trim()) && !"Decrypt".equalsIgnoreCase(operation.trim())) {
			throw new IllegalArgumentException("operation은 Encrypt or Decrypt여야 합니다.");
		}

	}

	private void validateTableAndColumns(CryptoRequestDto requestDto) {
		String tableName = requestDto.getTableName().trim();

		// 기존 AES256Service 에서 테이블 검증 하고 실제 컬럼 정보 조회
		List<Map<String, Object>> columnList = tableDataService.selectTableColumnList(tableName);

		// 요청으로 전달된 컬럼 하나씩 실제 컬럼 정보와 비교
		for (String requestedColumn : requestDto.getColumns()) {

			String columnName = requestedColumn.trim();
			boolean selectableColumn = false;

			for (Map<String, Object> columnInfo : columnList) {

				String actualColumnName = String.valueOf(columnInfo.get("column_name"));
				boolean selectable = Boolean.TRUE.equals(columnInfo.get("selectable"));

				// 실제 존재하며 암복호화 선택 가능한 컬럼인지 확인
				if (columnName.equals(actualColumnName) && selectable) {
					selectableColumn = true;
					break;
				}
			}

			if (!selectableColumn) {
				throw new IllegalArgumentException("암복호화할 수 없는 컬럼입니다." + columnName);
			}
		}
	}

	/* 허용된 테이블과 실제 컬럼 정보 검증에 사용 */
	@Resource(name = "tableDataService")
	private TableDataService tableDataService;
}

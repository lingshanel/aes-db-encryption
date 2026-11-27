package crypto.service;

import crypto.dto.CryptoRequestDto;

public interface CryptoService {
	
	/*선택한 테이블 컬럼 암복호화 처리, 변경된 행 개수 반환*/
	public int processCrypto(CryptoRequestDto requestDto);
	
	/*컬럼 값의 실제 암호화 상태를 판정한다.*/
	public String getCryptoStatus(String value);
}

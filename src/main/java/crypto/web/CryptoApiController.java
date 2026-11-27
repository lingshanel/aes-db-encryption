package crypto.web;

import javax.annotation.Resource;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import crypto.dto.CryptoRequestDto;
import crypto.dto.CryptoResponseDto;
import crypto.service.CryptoService;

/* 테이블 컬럼 암복호화 REST API Controller*/
@RestController
@RequestMapping("api/crypto")
public class CryptoApiController {

	// 암복호화 처리 Service 주입
	@Resource(name = "cryptoService")
	private CryptoService cryptoService;

	// 암복호화 요청 처리
	@PostMapping("/process.do")
	public CryptoResponseDto processCrypto(@RequestBody CryptoRequestDto requestDto) {

		int updatedCount = cryptoService.processCrypto(requestDto);

		CryptoResponseDto responseDto = new CryptoResponseDto();

		responseDto.setSuccess(true);
		responseDto.setMessage("암복호화 처리가 완료되었습니다");
		responseDto.setUpdatedCount(updatedCount);

		return responseDto;
	}

	// 요청값 검증 실패 응답 처리 (400 응답/ 클라이언트 오류)
	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public CryptoResponseDto handleIllegalArgumentException(IllegalArgumentException e) {

		CryptoResponseDto responseDto = new CryptoResponseDto();

		responseDto.setSuccess(false);
		responseDto.setMessage(e.getMessage());
		responseDto.setUpdatedCount(0);

		return responseDto;
	}

	// 암복호화 또는 DB 처리 실패 응답 (500 응답 / 서버 오류)
	@ExceptionHandler(IllegalStateException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public CryptoResponseDto handleIllegalStateException(IllegalStateException e) {

		CryptoResponseDto responseDto = new CryptoResponseDto();

		responseDto.setSuccess(false);
		responseDto.setMessage(e.getMessage());
		responseDto.setUpdatedCount(0);

		return responseDto;
	}
}

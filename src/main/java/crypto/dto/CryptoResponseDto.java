package crypto.dto;

public class CryptoResponseDto {

	/*테이블 컬럼의 암복호화 처리 결과 전달 DTO*/
	
	/*요청성공여부*/
	private boolean success;
	/*요청처리결과메시지*/
	private String message;
	/*실제로 값이 변경된 행 개수*/
	private int updatedCount;
	
	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getUpdatedCount() {
		return updatedCount;
	}

	public void setUpdatedCount(int updatedCount) {
		this.updatedCount = updatedCount;
	}
	
}

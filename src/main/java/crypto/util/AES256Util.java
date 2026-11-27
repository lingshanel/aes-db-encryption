package crypto.util;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AES256Util {
	// 암복호화 기능만 제공하는 도구 클래스라 final 사용하여 AES256Util 을 상속하지 못하게 제한.
	// 상속X 객체생성 X 클래스 이름으로 직접 사용하는 암호화 도구 클래스
	
	// new AES256Util() 객체 생성 방지
	private AES256Util() {
		throw new AssertionError("인스턴스를 생성할 수 없습니다.");
	}

	private static final int KEY_LENGTH = 32; // 암복호화 계산에 사용하는 비밀키 길이 32 바이트
	private static final int IV_LENGTH = 12; // SecureRandom 으로 만드는 랜덤 IV 길이 12 바이트
	private static final int TAG_LENGTH = 128; // 위변조를 검사하는 인증 태그 길이 128비트 = 16바이트

	
	//암호화
	public static String encrypt(String plainText, String key) throws Exception {
		// 호출한 두 값 전달 받고 : plainText, key

		// null 처리
		if(plainText == null) {
			throw new IllegalArgumentException("평문은 null일 수 없습니다.");
		}
		// key 값이 null 이거나 비어있을때
		if (key == null || key.isEmpty()) {
			throw new IllegalArgumentException("키는 비워둘 수 없습니다.");
		}

		byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8); // 키 UTF-8 으로 변환s

		// keyBytes 배열의 길이가 32바이트가 아닐때
		if (keyBytes.length != KEY_LENGTH) {
			throw new IllegalArgumentException("AES-256 키는 반드시 32 바이트여야 합니다.");
		}

		// 32바이트 keyBytes를 AES 암호화에 사용할 SecretKey 객체로 생성하여 저장
		SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");

		byte[] iv = new byte[IV_LENGTH]; // 12 바이트 크기의 IV_LENGTH 배열 생성
		new SecureRandom().nextBytes(iv); // IV 배열을 랜덤값으로 채움

		// AES 알고리즘을 GCM 운용 모드와 NoPadding 설정으로 사용할 Cipher 객체 생성
		// GCM = 암호화와 함께 위변조 검증에 사용할 인증 태그를 생성
		Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
		GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, iv); // 인증 태그 길이 128비트와 12바이트 IV 를 담은 GCM 설정 생성
		cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec); // 암호화 모드 설정하고 앞에서 만든 비밀키, GCM설정(IV, 인증 태그 길이 )을 적용

		// byte[] encryptedBytes = cipher.doFinal(plainText.getBytes()); 원본 문자열 암호화

		// 원본 문자열 암호화
		// encryptedBytes = 암호문 본체 + 인증 태그
		byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

		
		// IV와 암호문을 담을 새로운 빈 바이트 배열 생성
		byte[] result = new byte[IV_LENGTH + encryptedBytes.length];

		// result 배열 앞부분에 IV 복사
		System.arraycopy(iv, // 복사할 원본 배열
				0, // iv 배열의 0번부터 복사
				result, // 복사될 대상 배열
				0, // result 배열의 0번부터 저장
				IV_LENGTH // 12바이트 복사
		);

		// IV 다음 위치에 암호문과 인증 태그 복사
		System.arraycopy(encryptedBytes, // 복사할 원본 배열
				0, // encryptedBytes의 0번부터 복사
				result, // 복사될 대상 배열
				IV_LENGTH, // result의 12번 위치부터 저장
				encryptedBytes.length // 전체 암호화 결과 복사
		);

		return Base64.getEncoder().encodeToString(result); // IV + 암호문 본체 + 인증 태그 를 Base64 문자열로 변환

	}

	
	//복호화
	public static String decrypt(String ciphertext, String key) throws Exception {

		// null, 빈 문자열 처리
		if (ciphertext == null || ciphertext.isEmpty()) {
	        throw new IllegalArgumentException("암호문은 비워둘 수 없습니다.");
	    }
		
		// key 값이 null 이거나 비어있을때
		if (key == null || key.isEmpty()) {
			throw new IllegalArgumentException("키는 비워둘 수 없습니다.");
		}

		byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8); // 키 UTF-8 으로 변환

		// keyBytes 배열의 길이가 32바이트가 아닐때
		if (keyBytes.length != KEY_LENGTH) {
			throw new IllegalArgumentException("AES-256 키는 반드시 32 바이트여야 합니다.");
		}

		// 32바이트 keyBytes를 AES 키로 지정하고,
		// 복호화에 사용할 SecretKey 객체로 생성
		SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");

		// 1. Base64 문자열 -> 바이트 배열로 변환
		byte[] decoded = Base64.getDecoder().decode(ciphertext);

		// 최소 길이 검사 : IV 12바이트 + 인증 태그 16바이트(128비트/8)
		// Base64 디코딩 결과가 GCM 데이터의 최소 크기인 28바이트 보다 작은지 검사
		// if(decoded.length < 28) 과 같은 뜻.
		if (decoded.length < IV_LENGTH + (TAG_LENGTH / 8)) {
			throw new IllegalArgumentException("올바르지 않은 암호문 형식입니다.");
		}
		
		// 2. 앞 12바이트 = IV 추출
		// copyOfRange 는 지정한 부분 복사.
		// 0부터 11까지 암호화할 때 생성했던 IV 12번 인덱스 까지 복사해서
		// 새로운 iv 바이트배열에 복사.
		// 이 값은 암호화할 때 생성했던 IV
		byte[] iv = Arrays.copyOfRange(decoded, 0, IV_LENGTH);

		// 3. 나머지 암호문 + TAG 추출
		// IV 12번 인덱스 부터 마지막 인덱스까지 복사
		// 이 값은 암호화 할 때 생성했던 암호화 본문 + 태그 값임.
		byte[] encrypted = Arrays.copyOfRange(decoded, IV_LENGTH, decoded.length);

		// 4. GCM 파라미터 복원
		// 고정된 인증 태그 길이 128비트와
		// decoded에서 추출한 IV를 이용해 GCM 설정 객체 생성
		GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);

		// 5. AES 알고리즘을 GCM 운용 모드와 NoPadding 설정으로 사용할 Cipher 객체 생성
		// GCM = 복호화와 함께 인증 태그를 확인하여 위변조 여부를 검증
		Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

		// 6. 복호화 모드 지정, 비밀키, GCM 설정 적용
		cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);

		// 7. 실제 복호화 수행 과 인증 태그 검증.
		byte[] decryptedBytes = cipher.doFinal(encrypted);

		// 8. 복호화된 바이트를 UTF-8기준으로 문자열로 디코딩/복원하여 반환.
		return new String(decryptedBytes, StandardCharsets.UTF_8);
	}

}

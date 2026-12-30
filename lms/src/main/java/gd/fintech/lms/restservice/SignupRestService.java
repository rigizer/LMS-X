package gd.fintech.lms.restservice;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.restmapper.SignupRestMapper;
import gd.fintech.lms.vo.Address;

@Service
@Transactional
@RequiredArgsConstructor
public class SignupRestService {
	// 한 번에 보여줄 주소 수
	// 전국에서 도로명과 건물번호 본번이 같은 주소는 최대 170건이므로, 둘 다 정확히 입력하면 잘리지 않음
	static final int ADDRESS_LIMIT = 200;
	
	// 문자로 저장된 건물번호를 숫자 크기 순서로 비교
	private static final Comparator<String> BUILDING_ORDER = Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());
	
	// hasMore : 결과가 많아 일부만 담았으면 true
	public record AddressResult(List<Address> list, boolean hasMore) {}
	
	private final SignupRestMapper signupRestMapper;
	
	// 아이디 중복검사
	public String checkAccountId(String accountId) {
		// 아이디가 없으면 true, 있으면 false
		return String.valueOf(signupRestMapper.selectAccountId(accountId) == null);
	}
	
	// 이메일 중복검사
	public String checkEmail(String email) {
		// 회원과 승인 대기 정보에 모두 없으면 true
		boolean isUsable = signupRestMapper.selectStudentEmail(email) == null && signupRestMapper.selectStudentQueueEmail(email) == null
				&& signupRestMapper.selectTeacherEmail(email) == null && signupRestMapper.selectTeacherQueueEmail(email) == null
				&& signupRestMapper.selectManagerEmail(email) == null && signupRestMapper.selectManagerQueueEmail(email) == null
				&& signupRestMapper.selectAdminEmail(email) == null;
		return String.valueOf(isUsable);
	}
	
	// 주소 검색
	public AddressResult getAddress(Address address){
		String street = address.getStreet().strip();
		if (street.codePointCount(0, street.length()) < 2) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "도로명을 두 글자 이상 입력해 주세요.");
		}
		// LIKE의 와일드카드를 일반 글자로 검색
		address.setStreet(street.replaceAll("[!%_]", "!$0"));
		
		// 한 건 더 읽어서 남은 결과가 있는지 확인
		List<Address> list = signupRestMapper.selectAddress(address, ADDRESS_LIMIT + 1);
		boolean hasMore = list.size() > ADDRESS_LIMIT;
		
		// 같은 주소는 한 번만 담고, 같은 도로에서는 건물번호 순서로 정렬
		return new AddressResult(list.stream().limit(ADDRESS_LIMIT).distinct()
				.sorted(Comparator.comparing(Address::getStreet)
						.thenComparing(Address::getBuilding1, BUILDING_ORDER)
						.thenComparing(Address::getBuilding2, BUILDING_ORDER))
				.toList(), hasMore);
	}
}

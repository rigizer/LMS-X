package gd.fintech.lms.restservice;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.restmapper.SignupRestMapper;
import gd.fintech.lms.vo.Address;

class SignupRestServiceTest {
	private final SignupRestMapper mapper = Mockito.mock(SignupRestMapper.class);
	private final SignupRestService service = new SignupRestService(mapper);
	
	private static Address address(String street, String building1) {
		Address address = new Address();
		address.setStreet(street);
		address.setBuilding1(building1);
		address.setBuilding2("0");
		return address;
	}
	
	private static List<Address> addresses(int count) {
		return IntStream.rangeClosed(1, count).mapToObj(i -> address("세종대로", String.valueOf(i))).toList();
	}
	
	private void setResult(List<Address> list) {
		Mockito.when(mapper.selectAddress(any(), anyInt())).thenReturn(list);
	}
	
	@ParameterizedTest
	@ValueSource(strings = { "", " ", "대", " 대 ", "\u3000대\t", "%", "_" })
	void 두_글자_미만은_조회하지_않고_거부(String street) {
		assertThatThrownBy(() -> service.getAddress(address(street, "null"))).isInstanceOf(NoticeException.class);
		Mockito.verifyNoInteractions(mapper);
	}
	
	@ParameterizedTest
	@CsvSource({ "' 전주 ',전주", "%%,!%!%", "대%,대!%", "__,!_!_", "대!,대!!" })
	void 공백을_빼고_와일드카드는_일반_글자로_검색(String street, String expected) {
		service.getAddress(address(street, "null"));
		ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
		Mockito.verify(mapper).selectAddress(captor.capture(), eq(SignupRestService.ADDRESS_LIMIT + 1));
		assertThat(captor.getValue().getStreet()).isEqualTo(expected);
	}
	
	@Test
	void 제한까지는_모두_담음() {
		setResult(addresses(SignupRestService.ADDRESS_LIMIT));
		SignupRestService.AddressResult result = service.getAddress(address("세종대로", "null"));
		assertThat(result.list()).hasSize(SignupRestService.ADDRESS_LIMIT);
		assertThat(result.hasMore()).isFalse();
	}
	
	@Test
	void 제한을_넘으면_일부만_담고_표시() {
		setResult(addresses(SignupRestService.ADDRESS_LIMIT + 1));
		SignupRestService.AddressResult result = service.getAddress(address("세종대로", "null"));
		assertThat(result.list()).hasSize(SignupRestService.ADDRESS_LIMIT);
		assertThat(result.hasMore()).isTrue();
	}
	
	@Test
	void 같은_주소는_한_번만_담고_건물번호_순서로_정렬() {
		setResult(List.of(address("세종대로", "110"), address("세종대로", "9"), address("세종대로", "110"), address("세종", "300")));
		assertThat(service.getAddress(address("세종", "null")).list()).extracting(Address::getStreet, Address::getBuilding1)
				.containsExactly(tuple("세종", "300"), tuple("세종대로", "9"),
						tuple("세종대로", "110"));
	}
}

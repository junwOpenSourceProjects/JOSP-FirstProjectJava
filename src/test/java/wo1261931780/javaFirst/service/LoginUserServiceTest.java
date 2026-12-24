package wo1261931780.javaFirst.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.javaFirst.dao.LoginUserMapper;
import wo1261931780.javaFirst.entity.LoginUser;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUserServiceTest {

	@Mock
	private LoginUserMapper loginUserMapper;

	private LoginUserService loginUserServiceUnderTest;

	@BeforeEach
	void setUp() {
		loginUserServiceUnderTest = new LoginUserService();
		ReflectionTestUtils.setField(loginUserServiceUnderTest, "baseMapper", loginUserMapper);
	}

	@Test
	void insertOrUpdateDelegatesToMapper() {
		LoginUser user = new LoginUser();
		user.setUsername("admin");
		when(loginUserMapper.insertOrUpdate(user)).thenReturn(true);

		assertThat(loginUserServiceUnderTest.insertOrUpdate(user)).isTrue();
	}

	@Test
	void batchInsertReturnsAffectedRows() {
		List<LoginUser> list = List.of(new LoginUser());
		when(loginUserMapper.batchInsert(list)).thenReturn(1);

		assertThat(loginUserServiceUnderTest.batchInsert(list)).isEqualTo(1);
	}
}

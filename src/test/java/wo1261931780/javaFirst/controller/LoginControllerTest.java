package wo1261931780.javaFirst.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.javaFirst.config.ShowResult;
import wo1261931780.javaFirst.entity.LoginUser;
import wo1261931780.javaFirst.service.LoginUserService;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

	@Mock
	private LoginUserService loginUserService;

	private LoginController loginController;

	@BeforeEach
	void setUp() {
		loginController = new LoginController();
		ReflectionTestUtils.setField(loginController, "loginUserService", loginUserService);
	}

	private LoginUser storedUser(String rawPassword) {
		LoginUser user = new LoginUser();
		user.setId(1L);
		user.setUsername("admin");
		user.setName("管理员");
		user.setPassword(new BCryptPasswordEncoder().encode(rawPassword));
		return user;
	}

	@Test
	void registerEncodesPasswordAndInsertsNewUser() {
		LoginUser input = new LoginUser();
		input.setUsername("newuser");
		input.setPassword("123456");
		input.setName("张三");
		AtomicReference<String> encodedPassword = new AtomicReference<>();
		when(loginUserService.getOne(any(), eq(false))).thenReturn(null);
		when(loginUserService.insertOrUpdate(any())).thenAnswer(invocation -> {
			LoginUser toSave = invocation.getArgument(0);
			encodedPassword.set(toSave.getPassword());
			return true;
		});

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(1);
		assertThat(result.getData().getUsername()).isEqualTo("newuser");
		assertThat(result.getData().getId()).isNotNull();
		assertThat(result.getData().getPassword()).isNull();
		verify(loginUserService).insertOrUpdate(any());
		assertThat(encodedPassword.get()).isNotEqualTo("123456");
		assertThat(new BCryptPasswordEncoder().matches("123456", encodedPassword.get())).isTrue();
	}

	@Test
	void registerRejectsDuplicateUsername() {
		LoginUser input = new LoginUser();
		input.setUsername("admin");
		input.setPassword("123456");
		when(loginUserService.getOne(any(), eq(false))).thenReturn(storedUser("secret"));

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("用户名已存在");
		verify(loginUserService, never()).insertOrUpdate(any());
	}

	@Test
	void loginWithIdAndCorrectPasswordSucceeds() {
		LoginUser input = new LoginUser();
		input.setId(1L);
		input.setUsername("admin");
		input.setPassword("secret");
		LoginUser stored = storedUser("secret");
		when(loginUserService.getById(1L)).thenReturn(stored);
		when(loginUserService.getOne(any(), eq(false))).thenReturn(stored);

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(1);
		assertThat(result.getData().getUsername()).isEqualTo("admin");
		assertThat(result.getData().getPassword()).isNull();
		verify(loginUserService, never()).insertOrUpdate(any());
	}

	@Test
	void loginWithIdAndWrongPasswordFails() {
		LoginUser input = new LoginUser();
		input.setId(1L);
		input.setUsername("admin");
		input.setPassword("wrong");
		LoginUser stored = storedUser("secret");
		when(loginUserService.getById(1L)).thenReturn(stored);
		when(loginUserService.getOne(any(), eq(false))).thenReturn(stored);

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("账号或密码错误");
	}

	@Test
	void loginWithIdWhenUserDoesNotExistFails() {
		LoginUser input = new LoginUser();
		input.setId(99L);
		input.setUsername("ghost");
		input.setPassword("secret");
		when(loginUserService.getById(99L)).thenReturn(null);

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("用户不存在");
		verify(loginUserService, never()).getOne(any(), eq(false));
	}

	@Test
	void blankCredentialsAreRejectedBeforeQueryingService() {
		LoginUser input = new LoginUser();
		input.setUsername("admin");
		input.setPassword(" ");

		ShowResult<LoginUser> result = loginController.userLogin(input);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("用户名或密码不能为空");
		verifyNoInteractions(loginUserService);
	}
}

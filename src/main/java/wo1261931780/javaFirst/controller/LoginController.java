package wo1261931780.javaFirst.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import wo1261931780.javaFirst.config.ShowResult;
import wo1261931780.javaFirst.entity.LoginUser;
import wo1261931780.javaFirst.service.LoginUserService;

/**
 * Login and registration endpoints using BCrypt password hashing.
 */
@RequestMapping("/user")
@RestController
public class LoginController {
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Autowired
	private LoginUserService loginUserService;

	@PostMapping("/login")
	public ShowResult<LoginUser> userLogin(@RequestBody LoginUser loginUser) {
		if (loginUser == null || StrUtil.isBlank(loginUser.getUsername()) || StrUtil.isBlank(loginUser.getPassword())) {
			return ShowResult.sendError("用户名或密码不能为空");
		}
		if (loginUser.getId() != null) {
			LoginUser byId = loginUserService.getById(loginUser.getId());
			if (StrUtil.isEmptyIfStr(byId)) {
				return ShowResult.sendError("用户不存在");
			}
		}
		LambdaQueryWrapper<LoginUser> query = new LambdaQueryWrapper<>();
		query.eq(LoginUser::getUsername, loginUser.getUsername());
		LoginUser existing = loginUserService.getOne(query, false);

		if (loginUser.getId() != null) {
			if (existing == null || existing.getPassword() == null
					|| !passwordEncoder.matches(loginUser.getPassword(), existing.getPassword())) {
				return ShowResult.sendError("账号或密码错误");
			}
			existing.setPassword(null);
			return ShowResult.sendSuccess(existing);
		}

		if (existing != null) {
			return ShowResult.sendError("用户名已存在");
		}
		loginUser.setId(IdWorker.getId());
		loginUser.setPassword(passwordEncoder.encode(loginUser.getPassword()));
		loginUserService.insertOrUpdate(loginUser);
		loginUser.setPassword(null);
		return ShowResult.sendSuccess(loginUser);
	}
}

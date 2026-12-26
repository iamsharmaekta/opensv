package org.opensv.security;

import org.opensv.api.BadRequestException;
import org.opensv.domain.UserAccount;
import org.opensv.persistence.UserAccountRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthController(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@PostMapping("/login")
	public SessionUser login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
		UserAccount user = userAccountRepository.findByEmail(request.email().trim().toLowerCase())
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));
		if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new BadRequestException("Invalid email or password");
		}
		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
				user.getEmail(),
				null,
				java.util.List.of(new SimpleGrantedAuthority("ROLE_" + user.getRoleName())));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		HttpSession session = httpRequest.getSession(true);
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
		return toSession(user);
	}

	@PostMapping("/logout")
	public void logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		SecurityContextHolder.clearContext();
	}

	@GetMapping("/me")
	public SessionUser me() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		UserAccount user = userAccountRepository.findByEmail(email)
				.orElseThrow(() -> new BadRequestException("Session user is missing"));
		return toSession(user);
	}

	private static SessionUser toSession(UserAccount user) {
		return new SessionUser(user.getId().toString(), user.getEmail(), user.getDisplayName(), user.getRoleName());
	}

	public record LoginRequest(@NotBlank String email, @NotBlank String password) {
	}

	public record SessionUser(String id, String email, String displayName, String roleName) {
	}
}

package com.learningtracker.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learningtracker.api.LoginRequest;
import com.learningtracker.api.MeResponse;
import com.learningtracker.api.RegisterRequest;
import com.learningtracker.domain.User;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AimAccess aimAccess;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			AimAccess aimAccess) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.aimAccess = aimAccess;
	}

	public void register(RegisterRequest request) {
		String email = request.email().trim().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw new AppException(ErrorKind.CONFLICT, "Email is already registered");
		}
		User user = new User(
				request.name().trim(),
				email,
				passwordEncoder.encode(request.password()));
		userRepository.save(user);
	}

	public String login(LoginRequest request) {
		String email = request.email().trim().toLowerCase();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new AppException(ErrorKind.UNAUTHORIZED, "Invalid email or password"));
		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new AppException(ErrorKind.UNAUTHORIZED, "Invalid email or password");
		}
		return jwtService.createToken(user);
	}

	public MeResponse me(String email) {
		User user = aimAccess.requireUser(email);
		return new MeResponse(user.getId(), user.getName(), user.getEmail());
	}
}

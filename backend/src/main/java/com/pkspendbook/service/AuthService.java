package com.pkspendbook.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.pkspendbook.dto.AuthResponse;
import com.pkspendbook.dto.UserProfileDto;
import com.pkspendbook.entity.PkspendbookUser;
import com.pkspendbook.repository.PkspendbookUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final GoogleTokenVerifier googleTokenVerifier;
    private final PkspendbookUserRepository userRepository;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(
            GoogleTokenVerifier googleTokenVerifier,
            PkspendbookUserRepository userRepository,
            JwtService jwtService,
            UserMapper userMapper) {
        this.googleTokenVerifier = googleTokenVerifier;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    public AuthResponse authenticateWithGoogle(String idToken) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(idToken);
        String googleId = payload.getSubject();
        String email = payload.getEmail();
        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");

        PkspendbookUser user = userRepository
                .findByGoogleId(googleId)
                .orElseGet(() -> {
                    PkspendbookUser u = new PkspendbookUser();
                    u.setGoogleId(googleId);
                    u.setEmail(email);
                    return u;
                });

        user.setEmail(email);
        user.setName(name);
        user.setPictureUrl(picture);
        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        UserProfileDto profile = userMapper.toDto(user);
        return new AuthResponse(token, profile);
    }
}

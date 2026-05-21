package com.pkspendbook.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.pkspendbook.config.PkspendbookProperties;
import java.util.Collections;
import org.springframework.stereotype.Service;

@Service
public class GoogleTokenVerifier {

    private final PkspendbookProperties properties;

    public GoogleTokenVerifier(PkspendbookProperties properties) {
        this.properties = properties;
    }

    public GoogleIdToken.Payload verify(String idTokenString) {
        if (properties.getGoogleClientId() == null || properties.getGoogleClientId().isBlank()) {
            throw new IllegalStateException("PKSPENDBOOK_GOOGLE_CLIENT_ID is not configured");
        }
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                            new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(properties.getGoogleClientId()))
                    .build();
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                throw new IllegalArgumentException("Invalid Google ID token");
            }
            return idToken.getPayload();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to verify Google ID token", e);
        }
    }
}

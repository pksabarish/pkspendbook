package com.pkspendbook.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pkspendbook")
public class PkspendbookProperties {

    private String googleClientId = "";
    private String jwtSecret = "";
    private long jwtExpirationMs = 86400000;
    private Twilio twilio = new Twilio();

    public String getGoogleClientId() {
        return googleClientId;
    }

    public void setGoogleClientId(String googleClientId) {
        this.googleClientId = googleClientId;
    }

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }

    public void setJwtExpirationMs(long jwtExpirationMs) {
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public Twilio getTwilio() {
        return twilio;
    }

    public void setTwilio(Twilio twilio) {
        this.twilio = twilio;
    }

    public static class Twilio {
        private String accountSid = "";
        private String authToken = "";
        private String whatsappFrom = "";

        public String getAccountSid() {
            return accountSid;
        }

        public void setAccountSid(String accountSid) {
            this.accountSid = accountSid;
        }

        public String getAuthToken() {
            return authToken;
        }

        public void setAuthToken(String authToken) {
            this.authToken = authToken;
        }

        public String getWhatsappFrom() {
            return whatsappFrom;
        }

        public void setWhatsappFrom(String whatsappFrom) {
            this.whatsappFrom = whatsappFrom;
        }
    }
}

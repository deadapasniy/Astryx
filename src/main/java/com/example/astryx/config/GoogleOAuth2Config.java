package com.example.astryx.config;

/**
 * ClientRegistrationRepository створюється автоматично Spring Boot з application.properties.
 * OAuth2 логін активується у SecurityConfig якщо client-id != "GOOGLE_CLIENT_ID_NOT_SET".
 *
 * Щоб увімкнути Google OAuth2:
 *  1. Перейдіть: console.cloud.google.com → APIs & Services → Credentials
 *  2. Create OAuth 2.0 Client ID (Web application)
 *  3. Authorized redirect URI: http://localhost:8080/login/oauth2/code/google
 *  4. Замініть значення в application.properties:
 *     spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID
 *     spring.security.oauth2.client.registration.google.client-secret=YOUR_SECRET
 */
public class GoogleOAuth2Config {
}

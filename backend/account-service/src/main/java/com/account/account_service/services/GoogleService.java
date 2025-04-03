package com.account.account_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.OAuthUserInfo;
import com.account.account_service.exceptions.business.AuthenticationException;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.*;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

@Service
public class GoogleService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GoogleService.class);

    @Value("${oauth.google.client-id}")
    private String googleClientId;

    @Value("${oauth.google.client-secret}")
    private String googleClientSecret;

    @Value("${oauth.google.redirect-uri}")
    private String googleRedirectUri;

    @Value("${oauth.google.token-uri:https://oauth2.googleapis.com/token}")
    private String googleTokenUri;

    @Value("${oauth.google.userinfo-uri:https://www.googleapis.com/oauth2/v1/userinfo}")
    private String googleUserInfoUri;

    public OAuthUserInfo exchangeCodeForUserInfo(String authorizationCode) {
        LOGGER.info("Exchanging code for user info");
        try {
            // Get tokens from OAuth provider
            GoogleTokenResponse tokenResponse = exchangeCodeForTokens(authorizationCode);

            // Get user info using the access token
            return getUserInfoFromGoogle(tokenResponse.getAccessToken());
        } catch (Exception e) {
            LOGGER.error("Failed to exchange code for user info", e);
            throw new AuthenticationException("Google authentication failed: " + e.getMessage());
        }
    }

    private GoogleTokenResponse exchangeCodeForTokens(String authorizationCode) throws IOException {
        try {
            LOGGER.info("Start: Exchanging code for tokens");

            return new GoogleAuthorizationCodeTokenRequest(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance(),
                    googleClientId,
                    googleClientSecret,
                    authorizationCode,
                    googleRedirectUri)
                    .execute();

        } catch (HttpResponseException e) {
            LOGGER.error("Google API error: {} ", e.getMessage());
            throw e;
        }
    }

    private OAuthUserInfo getUserInfoFromGoogle(String accessToken) {
        try {
            LOGGER.info("Start: Getting user info from Google");

            // Create HTTP transport
            HttpTransport transport = new NetHttpTransport();
            HttpRequestFactory requestFactory = transport.createRequestFactory();

            // Build the request
            GenericUrl url = new GenericUrl(googleUserInfoUri);
            HttpRequest request = requestFactory.buildGetRequest(url);
            request.getHeaders().setAuthorization("Bearer " + accessToken);

            // Execute the request
            HttpResponse response = request.execute();
            String responseBody = response.parseAsString();

            // Parse JSON response
            JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();

            LOGGER.info("User info response: {}", jsonObject);

            // Map to our DTO
            OAuthUserInfo userInfo = new OAuthUserInfo();
            userInfo.setId(getStringProperty(jsonObject, "sub"));
            userInfo.setEmail(getStringProperty(jsonObject, "email"));
            userInfo.setName(getStringProperty(jsonObject, "name"));
            userInfo.setPictureUrl(getStringProperty(jsonObject, "picture"));
            userInfo.setLocale(getStringProperty(jsonObject, "locale"));
            userInfo.setProvider("google");

            return userInfo;
        } catch (Exception e) {
            LOGGER.error("Failed to get user info from Google", e);
            throw new AuthenticationException("Failed to get user info from Google: " + e.getMessage());
        }
    }

    private String getStringProperty(JsonObject jsonObject, String propertyName) {
        JsonElement element = jsonObject.get(propertyName);
        return element != null && !element.isJsonNull() ? element.getAsString() : null;
    }
}
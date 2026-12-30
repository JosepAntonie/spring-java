package com.jos.ant.auth.infrastructure.adapter.out.keycloak.util;

import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthAuthorizeResponse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.util.MultiValueMap;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthUtilTest
{
    @Test
    void authorizeRequest()
    {
        AuthAuthorizeResponse result = AuthUtil.authorizeRequest( "client-id", "http://localhost:8080/redirect-uri" );
        assertNotNull( result );
        assertTrue( result.redirectUri().contains( "client_id=client-id" ) );
        assertTrue( result.redirectUri().contains( "redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Fredirect-uri" ) );
        assertTrue( result.redirectUri().contains( "response_type=code" ) );
        assertTrue( result.redirectUri().contains( "code_challenge=" ) );
        assertTrue( result.redirectUri().contains( "code_challenge_method=S256" ) );
        assertTrue( result.redirectUri().contains( "scope=openid+profile+email+offline_access" ) );
        assertTrue( result.redirectUri().contains( "state=1" ) );
    }

    @Test
    void authorizeRequestWhenAlgorithmMissing()
    {
        try ( MockedStatic<MessageDigest> mockedDigest = mockStatic( MessageDigest.class) )
        {
            mockedDigest.when( () -> MessageDigest.getInstance( "SHA-256" ) ).thenThrow( new NoSuchAlgorithmException( "SHA-256" ) );

            AuthAuthorizeResponse result = AuthUtil.authorizeRequest( "client-id", "http://localhost:8080/redirect-uri" );

            assertNotNull( result );
            assertNull( result.codeVerifier() );
            assertEquals( "", result.redirectUri() );
        }
    }

    @Test
    void tokenRequest()
    {
        String clientId = "client-id";
        String clientSecret = "client-secret";
        String code = "code";
        String redirectUri = "http://localhost:8080/redirect-uri";
        String codeVerifier = "verifier";

        MultiValueMap<String, String> result = AuthUtil.tokenRequest( clientId, clientSecret, code, redirectUri, codeVerifier );

        assertNotNull( result );
        assertEquals( clientId, result.getFirst( "client_id" ) );
        assertEquals( clientSecret, result.getFirst( "client_secret" ) );
        assertEquals( "authorization_code", result.getFirst( "grant_type" ) );
        assertEquals( code, result.getFirst( "code" ) );
        assertEquals( redirectUri, result.getFirst( "redirect_uri" ) );
        assertEquals( codeVerifier, result.getFirst( "code_verifier" ) );
    }

    @Test
    void validateRequest()
    {
        String accessToken = "access-token";
        MultiValueMap<String, String> result = AuthUtil.validateRequest( accessToken );

        assertNotNull( result );
        assertEquals( 1, result.size() );
        assertEquals( accessToken, result.getFirst( "token" ) );
    }

    @Test
    void revokeRequest()
    {
        String accessToken = "access-token";
        MultiValueMap<String, String> result = AuthUtil.revokeRequest( accessToken );

        assertNotNull( result );
        assertEquals( 2, result.size() );
        assertEquals( accessToken, result.getFirst( "token" ) );
        assertEquals( "access_token", result.getFirst( "token_type_hint" ) );
    }

    @Test
    void logoutRequest()
    {
        String tokenId = "token-id";
        String logoutRedirectUri = "http://localhost:8080/logout-callback";

        String result = AuthUtil.logoutRequest( tokenId, logoutRedirectUri );

        assertNotNull( result );
        assertTrue( result.contains( "id_token_hint=" + tokenId ) );
        assertTrue( result.contains( "post_logout_redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Flogout-callback" ) );
    }

    @Test
    void getPublicKey() throws Exception
    {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance( "RSA" );
        keyPairGenerator.initialize( 2048 );
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        RSAPublicKey originalPublicKey = (RSAPublicKey) keyPair.getPublic();

        String keyId = "key-id";
        String modulusBase64 = Base64.getUrlEncoder().withoutPadding().encodeToString( originalPublicKey.getModulus().toByteArray() );
        String exponentBase64 = Base64.getUrlEncoder().withoutPadding().encodeToString( originalPublicKey.getPublicExponent().toByteArray() );

        String jwksResponse = String.format( "{\"keys\":[{\"kid\":\"%s\",\"kty\":\"RSA\",\"n\":\"%s\",\"e\":\"%s\"}]}", keyId, modulusBase64, exponentBase64 );

        PublicKey reconstructedPublicKey = AuthUtil.getPublicKey( keyId, jwksResponse );

        assertNotNull( reconstructedPublicKey );
        assertEquals( "RSA", reconstructedPublicKey.getAlgorithm() );
        assertArrayEquals( originalPublicKey.getEncoded(), reconstructedPublicKey.getEncoded() );

        jwksResponse = "{\"keys\":[{\"kid\":\"other-key-id\",\"kty\":\"RSA\",\"n\":\"abc\",\"e\":\"AQAB\"}]}";
        assertNull( AuthUtil.getPublicKey( "non-existent-kid", jwksResponse ) );
        assertNull( AuthUtil.getPublicKey( "any-kid", null ) );

    }
}

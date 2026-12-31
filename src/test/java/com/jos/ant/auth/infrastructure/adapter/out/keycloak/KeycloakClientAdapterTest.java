package com.jos.ant.auth.infrastructure.adapter.out.keycloak;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jos.ant.auth.domain.port.out.KeycloakClientPort;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthAuthorizeResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthTokenResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthUserInfoResponse;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.dto.AuthValidateResponse;
import com.jos.ant.auth.infrastructure.properties.AuthProperties;
import com.jos.ant.auth.infrastructure.adapter.out.keycloak.util.AuthUtil;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.security.PublicKey;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class KeycloakClientAdapterTest
{
    private MockWebServer mockWebServer;
    private KeycloakClientPort keycloakClientPort;
    private AuthProperties authProperties;

    private MockedStatic<AuthUtil> authUtilMockedStatic;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws IOException
    {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        String baseUrl = mockWebServer.url( "/" ).toString();
        authProperties = mock( AuthProperties.class );
        when( authProperties.baseUrl() ).thenReturn( baseUrl );

        WebClient.Builder builder = WebClient.builder();
        keycloakClientPort = new KeycloakClientAdapter( authProperties, builder );

        authUtilMockedStatic = mockStatic( AuthUtil.class );
    }

    @AfterEach
    void setDown() throws IOException
    {
        mockWebServer.shutdown();
        authUtilMockedStatic.close();
    }

    @Test
    void getPublicKey() throws Exception
    {
        when( authProperties.keysApi() ).thenReturn( "/keys" );
        String mockJwksJson = "{\"keys\":[]}";
        PublicKey mockPublicKey = mock( PublicKey.class );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 200 ).setHeader( HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE ).setBody( mockJwksJson ) );
        authUtilMockedStatic.when( () -> AuthUtil.getPublicKey(  eq( "key-123" ), anyString() ) ).thenReturn( mockPublicKey );

        PublicKey result = keycloakClientPort.getPublicKey( "key-123" );
        assertNotNull( result );
        assertEquals( mockPublicKey, result );

        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals( "GET", request.getMethod() );
        assertEquals( "/keys", request.getPath() );
    }

    @Test
    void getAuthorize()
    {
        when( authProperties.authorizeApi() ).thenReturn( "/authorize" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.callbackRedirectUri() ).thenReturn( "http://localhost:8080/callback" );
        authUtilMockedStatic.when( () -> AuthUtil.authorizeRequest( anyString(), anyString() ) ).thenReturn( new AuthAuthorizeResponse( "verifier", "response_type=code&client_id=client-id-123" ) );
        AuthAuthorizeResponse resultUrl = keycloakClientPort.getAuthorize();

        assertNotNull( resultUrl );
        assertTrue( resultUrl.redirectUri().startsWith( authProperties.baseUrl() ) );
        assertTrue( resultUrl.redirectUri().contains( "/authorize?response_type=code&client_id=client-id-123" ) );
    }

    @Test
    void getToken() throws Exception
    {
        when( authProperties.tokenApi() ).thenReturn( "/token" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );
        when( authProperties.callbackRedirectUri() ).thenReturn( "http://localhost:8080/callback" );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 200 ).setHeader( HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE ).setBody( objectMapper.writeValueAsString( mock ( AuthTokenResponse.class ) ) ) );
        authUtilMockedStatic.when( () -> AuthUtil.tokenRequest( anyString(), anyString(), anyString(), anyString(), anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );
        AuthTokenResponse actualResponse = keycloakClientPort.getToken(  "verifier","auth-code-001" );

        assertNotNull( actualResponse );

        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals( "POST", request.getMethod() );
        assertEquals( "/token", request.getPath() );
        assertTrue( Objects.requireNonNull( request.getHeader( HttpHeaders.CONTENT_TYPE ) ).contains( MediaType.APPLICATION_FORM_URLENCODED_VALUE ) );
    }

    @Test
    void getToken_Error()
    {
        when( authProperties.tokenApi() ).thenReturn( "/token" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );
        when( authProperties.callbackRedirectUri() ).thenReturn( "http://localhost:8080/callback" );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 400 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        authUtilMockedStatic.when( () -> AuthUtil.tokenRequest( anyString(), anyString(), anyString(), anyString(), anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );
        RuntimeException exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getToken( "verifier", "access-token" ) );
        assertEquals( "Error Get Token", exception.getMessage() );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 500 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getToken( "verifier", "access-token" ) );
        assertEquals( "Error Get Token", exception.getMessage() );
    }

    @Test
    void getValidate() throws Exception
    {
        when( authProperties.validateApi() ).thenReturn( "/validate" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 200 ).setHeader( HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE ).setBody( objectMapper.writeValueAsString( mock( AuthValidateResponse.class ) ) ) );
        authUtilMockedStatic.when( () -> AuthUtil.validateRequest( anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );
        AuthValidateResponse actualResponse = keycloakClientPort.getValidate( "access-token" );

        assertNotNull( actualResponse );

        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals( "POST", request.getMethod() );
        assertEquals( "/validate", request.getPath() );
        assertNotNull( request.getHeader( HttpHeaders.AUTHORIZATION ) );
        assertTrue( Objects.requireNonNull( request.getHeader( HttpHeaders.AUTHORIZATION ) ).startsWith( "Basic " ) );
    }

    @Test
    void getValidate_Error()
    {
        when( authProperties.validateApi() ).thenReturn( "/validate" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 400 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        authUtilMockedStatic.when( () -> AuthUtil.validateRequest( anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );

        RuntimeException exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getValidate( "access-token" ) );
        assertEquals( "Error Get Validate", exception.getMessage() );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 500 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getValidate( "access-token" ) );
        assertEquals( "Error Get Validate", exception.getMessage() );
    }

    @Test
    void getUserInfo() throws Exception
    {
        when( authProperties.userInfoApi() ).thenReturn( "/user-info" );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 200 ).setHeader( HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE ).setBody( objectMapper.writeValueAsString( mock( AuthUserInfoResponse.class ) ) ) );
        AuthUserInfoResponse actualResponse = keycloakClientPort.getUserInfo( "access-token" );
        assertNotNull( actualResponse );

        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals( "GET", request.getMethod() );
        assertEquals( "/user-info", request.getPath() );
        assertEquals( "Bearer access-token", request.getHeader( HttpHeaders.AUTHORIZATION ) );
    }

    @Test
    void getUserInfo_Error()
    {
        when( authProperties.userInfoApi() ).thenReturn( "/user-info" );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 400 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        RuntimeException exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getUserInfo( "access-token" ) );
        assertEquals( "Error Get UserInfo", exception.getMessage() );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 500 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getUserInfo( "access-token" ) );
        assertEquals( "Error Get UserInfo", exception.getMessage() );
    }

    @Test
    void getRevoke() throws Exception
    {
        when( authProperties.revokeApi() ).thenReturn( "/revoke" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 200 ) );
        authUtilMockedStatic.when( () -> AuthUtil.revokeRequest( anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );

        assertDoesNotThrow( () -> keycloakClientPort.getRevoke( "access-token" ) );
        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals( "POST", request.getMethod() );
        assertEquals( "/revoke", request.getPath() );
    }

    @Test
    void getRevoke_Error()
    {
        when( authProperties.revokeApi() ).thenReturn( "/revoke" );
        when( authProperties.clientId() ).thenReturn( "client-id" );
        when( authProperties.clientSecret() ).thenReturn( "client-secret" );
        mockWebServer.enqueue( new MockResponse().setResponseCode( 400 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        authUtilMockedStatic.when( () -> AuthUtil.revokeRequest( anyString() ) ).thenReturn( new LinkedMultiValueMap<>() );
        RuntimeException exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getRevoke( "access-token" ) );
        assertEquals( "Error Get Revoke", exception.getMessage() );

        mockWebServer.enqueue( new MockResponse().setResponseCode( 500 ).setBody( "{\"error\": \"invalid_grant\"}" ) );
        exception = assertThrows( RuntimeException.class, () -> keycloakClientPort.getRevoke( "access-token" ) );
        assertEquals( "Error Get Revoke", exception.getMessage() );
    }

    @Test
    void getLogout()
    {
        AuthTokenResponse tokenResponseMock = mock( AuthTokenResponse.class );
        when( tokenResponseMock.tokenId() ).thenReturn( "token-id" );
        when( authProperties.logoutApi() ).thenReturn( "/logout" );
        when( authProperties.logoutRedirectUri() ).thenReturn( "http://localhost:8080/logout-callback" );
        authUtilMockedStatic.when( () -> AuthUtil.logoutRequest( eq( "token-id" ), anyString() ) ).thenReturn( "id_token_hint=id-token-abc" );
        String logoutUrl = keycloakClientPort.getLogout( "token-id" );
        assertNotNull( logoutUrl );
        assertTrue( logoutUrl.contains( "/logout?id_token_hint=id-token-abc" ) );
    }
}

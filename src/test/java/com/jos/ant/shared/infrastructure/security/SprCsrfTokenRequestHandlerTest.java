package com.jos.ant.shared.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;

import java.util.function.Supplier;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class SprCsrfTokenRequestHandlerTest
{
    private SpaCsrfTokenRequestHandler spaCsrfTokenRequestHandler;

    @BeforeEach
    void setUp()
    {
        spaCsrfTokenRequestHandler = new SpaCsrfTokenRequestHandler();
    }

    @Test
    void handle()
    {
        HttpServletRequest requestMock = mock( HttpServletRequest.class );
        HttpServletResponse responseMock = mock( HttpServletResponse.class );
        CsrfToken csrfToken = new DefaultCsrfToken( "X-CSRF-TOKEN", "_csrf", "token-value" );

        @SuppressWarnings( "unchecked" )
        Supplier<CsrfToken> csrfTokenSupplier = mock( Supplier.class );
        when( csrfTokenSupplier.get() ).thenReturn( csrfToken );

        spaCsrfTokenRequestHandler.handle( requestMock, responseMock, csrfTokenSupplier );

        verify( requestMock ).setAttribute( eq( CsrfToken.class.getName() ), any( CsrfToken.class ) );
        verify( requestMock ).setAttribute( eq( csrfToken.getParameterName() ), any( CsrfToken.class ) );
        verify( csrfTokenSupplier ).get();
    }

    @Test
    void resolveCsrfTokenValue()
    {
        HttpServletRequest httpServletRequestMock = mock( HttpServletRequest.class );
        CsrfToken csrfTokenMock = mock( CsrfToken.class );
        when( csrfTokenMock.getHeaderName() ).thenReturn( "X-CSRF-TOKEN" );
        when( csrfTokenMock.getParameterName() ).thenReturn( "_csrf" );

        when( httpServletRequestMock.getHeader( "X-CSRF-TOKEN" ) ).thenReturn( "plain-token-value" );
        assertEquals( "plain-token-value", spaCsrfTokenRequestHandler.resolveCsrfTokenValue( httpServletRequestMock, csrfTokenMock ) );

        when( httpServletRequestMock.getHeader( "X-CSRF-TOKEN" ) ).thenReturn( null );
        assertNull( spaCsrfTokenRequestHandler.resolveCsrfTokenValue( httpServletRequestMock, csrfTokenMock ) );

        when( httpServletRequestMock.getHeader( "X-CSRF-TOKEN" ) ).thenReturn( "   " );
        assertNull( spaCsrfTokenRequestHandler.resolveCsrfTokenValue( httpServletRequestMock, csrfTokenMock ) );
    }
}

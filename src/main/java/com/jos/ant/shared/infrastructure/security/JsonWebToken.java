package com.jos.ant.shared.infrastructure.security;

import com.jos.ant.auth.domain.port.out.KeycloakClientPort;
import io.jsonwebtoken.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Log4j2
@Component
@RequiredArgsConstructor
public class JsonWebToken
{
    private final KeycloakClientPort keycloakClientPort;

    public Claims getClaims( String token )
    {
        log.info( "{} -> getClaims", getClass().getSimpleName() );
        Claims claims = null;
        try
        {
            claims = Jwts.parser().verifyWith( keycloakClientPort.getPublicKey( getKeyId( token ) ) ).build().parseSignedClaims( token ).getPayload();
        }
        catch ( JwtException | IllegalArgumentException e )
        {
            log.error( "JWT Token could not be deserialized: ", e );
        }
        return claims;
    }

    private String getKeyId( String token )
    {
        return new JSONObject( new String( Base64.getUrlDecoder().decode( token.split( "\\." )[ 0 ] ) ) ).getString( "kid" );
    }
}

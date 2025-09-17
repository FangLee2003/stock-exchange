package com.tcmarket.api.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtTokenUtil implements Serializable {
    private static final long serialVersionUID = -8512629247058798863L;

    public static final long JWT_TOKEN_EXPIRED = 7 * 24 * 60 * 60;

    @Value("${jwt.secret-key}")
    private String secret;

    //for retrieving any information from token we will need the secret key
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    public <T> T getClaimsFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    //retrieve username from token
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token, Claims::getSubject);
    }

    //retrieve expiration from token
    public Date getExpirationDateFromToken(String token) {
        return getClaimsFromToken(token, Claims::getExpiration);
    }

    //check if token has expired
    public Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    //validate token
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private String doGenerateToken(Map<String, Object> claims, String subject) {

        return Jwts.builder().setClaims(claims).setSubject(subject).setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_EXPIRED * 1000))
                .signWith(SignatureAlgorithm.HS512, secret).compact();
    }

    public String generateToken(UserDetails userDetails, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        return doGenerateToken(claims, userDetails.getUsername());
    }

    public String decodeToken(String token) {
        String[] chunks = token.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();

        String payload = new String(decoder.decode(chunks[1]));
        String[] sub = payload.split(",");

        return sub[0].substring(8, sub[0].length() - 1);
    }

    public String extractRole(String token) {
        return (String) extractClaims(token).get("role");
    }
    public Claims extractClaims(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

//    public static void main(String[] args) {
//        System.out.println(isTokenExpired("eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0cmFudmFuZGUxOTk4MDkxMUBnbWFpbC5jb20iLCJleHAiOjE2OTI5MDg2MzIsImlhdCI6MTY5Mjg5MDYzMn0fZ2_s_6RV8Y7I7B_dqozzOPku_7EOEgL2eGpD4HvtGQprULGzg9bTRvC376N3YQTPZrbnHijwkWe4d2GW6ZxsA"));
//   //     decodeToken("eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0cmFudmFuZGUxOTk4MDkxMUBnbWFpbC5jb20iLCJleHAiOjE2OTI5MDYyMzEsImlhdCI6MTY5Mjg4ODIzMX0.kZ-340D2Mam6Q3UI_gocy3PA_HEGCiPC-Z5-_opnh90jSRqG7GWZZPbzgTpGSNOjPOIyOUxlB5kRkp88DmHx9A");
//    }
}

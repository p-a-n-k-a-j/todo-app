package com.pankaj.todoapp.util;

import com.pankaj.todoapp.security.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.stereotype.Component;

import java.security.Key;

import java.util.Date;
import java.util.function.Function;@Component
public class JWTUtil {

    private final String SECRET_KEY = "ahdfoweu2479234723klwqer932n34j353kl5h2kh5ernwehr8weruowj3";
    private final long ACCESS_TOKEN_VALIDITY =DurationHelper.HOUR;//1 Hour
    private final long REFRESH_TOKEN_VALIDITY= DurationHelper.WEEK; //7 Days

    private Key getSecretKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateAccessToken(CustomUserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("token_type", "access")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY)) // 15 min
                .signWith(getSecretKey())
                .compact();
    }

    public String generateRefreshToken(CustomUserDetails userDetails) {


        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("token_type", "refresh")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY)) // 7 days
                .signWith(getSecretKey())
                .compact();
    }

    public String getTokenType(String token){
        try {
            Claims claims = extractAllClaims(token);
            Object type = claims.get("token_type");
            return type != null ? type.toString() : null;
        }catch (Exception e){
            return null;// invalid or if token is expired
        }
    }


    public boolean validate(String token, CustomUserDetails userDetails) {
        try {
            String username = extractUsername(token);
            boolean isUserNameMatched = username.equals(userDetails.getUsername());
            boolean notExpired = !isTokenExpired(token); // ✅ clearer variable name

            return isUserNameMatched && notExpired;
        } catch (ExpiredJwtException e) {
//            System.out.println("Token Expired " + e.getMessage());
            return false;
        } catch (SignatureException e) {
//            System.out.println("Invalid JWT Signature.." + e.getMessage());
            return false;
        } catch (Exception e) {
//            System.out.println("Error " + e.getMessage());
            return false;
        }
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

package com.orlandroid.shopping.infrastructure.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.orlandroid.shopping.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtProvider {

    // Same secret as in SecurityConfig
    @Value("${app.security.jwt.secret}")
    private String secret;

    public String generateToken(User user) {
        try {
            MACSigner signer = new MACSigner(secret);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(user.getEmail()) // Use email as subject
                    .claim("userId", user.getId().toString()) // Add userId claim if needed
                    .expirationTime(new Date(new Date().getTime() + 1000 * 60 * 60 * 24)) // 24 hours
                    .build();

            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(signer);

            return signedJWT.serialize();
        } catch (Exception e) {
            throw new RuntimeException("Error generating token", e);
        }
    }
}

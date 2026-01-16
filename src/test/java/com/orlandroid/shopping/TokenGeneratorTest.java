package com.orlandroid.shopping;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

import java.util.Date;

public class TokenGeneratorTest {

    @Test
    void generateToken() throws Exception {
        // Same secret as in SecurityConfig
        String secret = "s3cr3t-k3y-f0r-l0c4l-d3v3l0pm3nt-0nly-d0-n0t-us3-in-pr0d";
        
        MACSigner signer = new MACSigner(secret);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject("local-user")
                .expirationTime(new Date(new Date().getTime() + 1000 * 60 * 60 * 24)) // 24 hours
                .build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
        signedJWT.sign(signer);

        System.out.println("\n\n---------------------------------------------------");
        System.out.println("YOUR LOCAL TEST TOKEN:");
        System.out.println(signedJWT.serialize());
        System.out.println("---------------------------------------------------\n\n");
    }
}

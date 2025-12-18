package com.example;

import java.util.Base64;
import java.util.Date;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.json.Json;

public class JwtJwk {

    private final String issuerUri;

    private final RSAKey rsaKey;

    private JwtJwk(String issuerUri) {
        this.issuerUri = issuerUri;
        rsaKey = generateJwk();
    }

    public static JwtJwk of(String issuerUri) {
        return new JwtJwk(issuerUri);
    }

    private static RSAKey generateJwk() {
        try {
            return new RSAKeyGenerator(2048)
                .keyUse(KeyUse.SIGNATURE)
                .keyID("test-key")
                .generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    public RSAKey getRsaKey() {
        return rsaKey;
    }

    public String jwkSet() {
        try {
            var jwkBuilder = Json.createObjectBuilder();
            var publicKey = getRsaKey().toRSAPublicKey();
            jwkBuilder.add("kty", publicKey.getAlgorithm());
            jwkBuilder.add("kid", rsaKey.getKeyID());
            jwkBuilder.add("alg", JWSAlgorithm.RS256.getName());
            jwkBuilder.add("n", Base64.getUrlEncoder().encodeToString(publicKey.getModulus().toByteArray()));
            jwkBuilder.add("e", Base64.getUrlEncoder().encodeToString(publicKey.getPublicExponent().toByteArray()));
            jwkBuilder.add("x5t", rsaKey.computeThumbprint().toString());
            return Json.createObjectBuilder()
                .add("keys", Json.createArrayBuilder().add(jwkBuilder.build()))
                .build()
                .toString();
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static SignedJWT createJWT(
        RSAKey rsaKey,
        String issuerUri,
        Date expirationTime
    ) {
        try {
            JWSSigner signer = new RSASSASigner(rsaKey);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .issuer(issuerUri)
                .expirationTime(expirationTime)
                .build();

            SignedJWT signedJWT = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(rsaKey.getKeyID()).build(),
                claimsSet);

            signedJWT.sign(signer);
            return signedJWT;
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Date defaultExpiration() {
        return new Date(new Date().getTime() + 60 * 1000);
    }

    public JwtBuilder jwtBuilder() {
        return new JwtBuilder(this);
    }

    public static class JwtBuilder {
        JwtJwk jwtJwk;
        String iss;
        Date exp;

        JwtBuilder(JwtJwk jwtJwk) {
            this.jwtJwk = jwtJwk;
            this.exp = defaultExpiration();
            this.iss = jwtJwk.issuerUri;
        }

        public JwtBuilder jwtJwk(JwtJwk val) {
            jwtJwk = val;
            return this;
        }

        public JwtBuilder iss(String val) {
            iss = val;
            return this;
        }

        public JwtBuilder exp(Date val) {
            exp = val;
            return this;
        }

        public SignedJWT build() {
            return createJWT(jwtJwk.rsaKey, iss, exp);
        }

        public String asBearerToken() {
            return "Bearer " + build().serialize();
        }
    }
}

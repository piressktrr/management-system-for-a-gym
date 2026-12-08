package org.pires.springstudy.infrastructure.config;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

// Teste unitário puro: JwtUtil só precisa da chave, então é instanciado na mão (sem Spring, sem banco).
class JwtUtilTest {

    // chave de teste: 32 bytes (256 bits), o mínimo que o HMAC-SHA256 aceita
    private static final String CHAVE_TESTE = Base64.getEncoder().encodeToString(new byte[32]);

    private final JwtUtil jwtUtil = new JwtUtil(CHAVE_TESTE);

    @Test
    void tokenGeradoValeParaOProprioUsuarioENaoParaOutro() {
        String token = jwtUtil.generateToken("recepcao@academia.com");

        assertThat(jwtUtil.extractUsername(token)).isEqualTo("recepcao@academia.com");
        assertThat(jwtUtil.validateToken(token, "recepcao@academia.com")).isTrue();
        assertThat(jwtUtil.validateToken(token, "outra@academia.com")).isFalse();
    }

    @Test
    void refreshTokenEhAleatorioEOHashEhDeterministico() {
        String token1 = jwtUtil.generateRefreshToken();
        String token2 = jwtUtil.generateRefreshToken();

        // dois tokens nunca se repetem
        assertThat(token1).isNotEqualTo(token2);
        // o mesmo token sempre gera o mesmo hash: é o que permite o WHERE hash_token = ?
        assertThat(jwtUtil.hashRefreshToken(token1)).isEqualTo(jwtUtil.hashRefreshToken(token1));
        // o hash nunca é o token puro, e cabe na coluna VARCHAR(44)
        assertThat(jwtUtil.hashRefreshToken(token1)).isNotEqualTo(token1).hasSize(44);
    }
}

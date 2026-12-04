package com.leilao.login.service;

import com.leilao.login.model.Usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    public String gerarToken(
            Usuario usuario
    ) {

        long agora =
                Instant.now()
                        .getEpochSecond();

        long expiracao =
                agora + (2 * 60 * 60);

        String header =
                """
                {"alg":"HS256","typ":"JWT"}
                """.trim();

        String payload =
                "{"
                        + "\"sub\":\""
                        + escapar(usuario.getId())
                        + "\","
                        + "\"role\":\""
                        + escapar(usuario.getRole())
                        + "\","
                        + "\"nome\":\""
                        + escapar(usuario.getNome())
                        + "\","
                        + "\"iat\":"
                        + agora
                        + ","
                        + "\"exp\":"
                        + expiracao
                        + "}";

        String headerCodificado =
                base64Url(header);

        String payloadCodificado =
                base64Url(payload);

        String conteudo =
                headerCodificado
                        + "."
                        + payloadCodificado;

        String assinatura =
                assinar(conteudo);

        return conteudo
                + "."
                + assinatura;
    }

    private String assinar(
            String conteudo
    ) {

        try {

            Mac mac =
                    Mac.getInstance(
                            "HmacSHA256"
                    );

            SecretKeySpec chave =
                    new SecretKeySpec(
                            secret.getBytes(
                                    StandardCharsets.UTF_8
                            ),
                            "HmacSHA256"
                    );

            mac.init(chave);

            byte[] assinatura =
                    mac.doFinal(
                            conteudo.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            return Base64
                    .getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(
                            assinatura
                    );

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Erro ao gerar assinatura JWT",
                    e
            );
        }
    }

    private String base64Url(
            String valor
    ) {

        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        valor.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    private String escapar(
            String valor
    ) {

        if (valor == null) {
            return "";
        }

        return valor
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                )
                .replace(
                        "\n",
                        "\\n"
                )
                .replace(
                        "\r",
                        "\\r"
                );
    }
}
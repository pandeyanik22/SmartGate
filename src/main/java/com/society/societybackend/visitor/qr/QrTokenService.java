package com.society.societybackend.visitor.qr;

import com.society.societybackend.visitor.repository.VisitorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class QrTokenService {

    private static final String CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final int TOKEN_LENGTH = 10;

    private final VisitorRepository visitorRepository;

    private final SecureRandom random = new SecureRandom();

    public String generateQrToken() {

        String token;

        do {

            token = generateRandomToken();

        } while (
                visitorRepository
                        .findByQrToken(token)
                        .isPresent()
        );

        return token;

    }

    private String generateRandomToken() {

        StringBuilder token =
                new StringBuilder();

        for (int i = 0; i < TOKEN_LENGTH; i++) {

            token.append(
                    CHARACTERS.charAt(
                            random.nextInt(
                                    CHARACTERS.length()
                            )
                    )
            );

        }

        return token.toString();

    }

}
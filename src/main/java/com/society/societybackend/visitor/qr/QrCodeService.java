package com.society.societybackend.visitor.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
@Service
public class QrCodeService {

    public String generateQrCode(String text) {

        try {

            BitMatrix matrix =
                    new MultiFormatWriter().encode(
                            text,
                            BarcodeFormat.QR_CODE,
                            400,
                            400
                    );

            try (ByteArrayOutputStream output =
                         new ByteArrayOutputStream()) {

                MatrixToImageWriter.writeToStream(
                        matrix,
                        "PNG",
                        output
                );

                return Base64.getEncoder()
                        .encodeToString(output.toByteArray());

            }

        } catch (WriterException | IOException e) {

            throw new IllegalStateException(
                    "Failed to generate visitor QR code",
                    e
            );

        }

    }

}
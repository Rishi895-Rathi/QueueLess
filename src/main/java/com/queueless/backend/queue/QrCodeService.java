package com.queueless.backend.queue;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.queueless.backend.business.BusinessStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

@Service
public class QrCodeService {

    private static final int SIZE = 512;

    private final ServiceQueueRepository queueRepository;
    private final String joinUrl;

    public QrCodeService(ServiceQueueRepository queueRepository, @Value("${app.join-url}") String joinUrl) {
        this.queueRepository = queueRepository;
        this.joinUrl = joinUrl;
    }

    @Transactional(readOnly = true)
    public byte[] generate(UUID businessId, UUID queueId) {
        ServiceQueue queue = queueRepository.findById(queueId)
                .filter(found -> found.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        if (queue.getBusiness().getStatus() != BusinessStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return toPng(joinUrl + "/" + queue.getId());
    }

    private byte[] toPng(String content) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, SIZE, SIZE);
            MatrixToImageWriter.writeToStream(matrix, "PNG", output);
            return output.toByteArray();
        } catch (WriterException | IOException exception) {
            throw new IllegalStateException("Could not generate QR code", exception);
        }
    }
}
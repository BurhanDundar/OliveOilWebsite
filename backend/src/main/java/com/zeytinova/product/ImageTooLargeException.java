package com.zeytinova.product;

import com.zeytinova.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class ImageTooLargeException extends ApiException {

    public ImageTooLargeException(int maxMegabytes) {
        super(HttpStatus.CONTENT_TOO_LARGE, "Görsel en fazla %d MB olabilir.".formatted(maxMegabytes));
    }
}

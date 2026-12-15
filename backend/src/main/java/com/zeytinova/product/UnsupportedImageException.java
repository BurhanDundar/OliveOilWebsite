package com.zeytinova.product;

import com.zeytinova.common.error.ApiException;
import org.springframework.http.HttpStatus;

public class UnsupportedImageException extends ApiException {

    public UnsupportedImageException() {
        super(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Yalnızca JPEG, PNG veya WebP görseller yüklenebilir.");
    }
}

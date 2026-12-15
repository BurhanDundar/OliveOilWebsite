package com.zeytinova.auth;

import com.zeytinova.common.error.UnauthorizedException;

/** Bilinmeyen e-posta, yanlış şifre ve kilitli hesap için aynı mesaj döner (hesap varlığı sızdırılmaz). */
public class InvalidCredentialsException extends UnauthorizedException {

    public InvalidCredentialsException() {
        super("E-posta veya şifre hatalı.");
    }
}

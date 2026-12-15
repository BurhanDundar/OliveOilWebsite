package com.zeytinova.auth;

import com.zeytinova.common.error.ConflictException;

public class EmailAlreadyRegisteredException extends ConflictException {

    public EmailAlreadyRegisteredException() {
        super("Bu e-posta adresiyle kayıt oluşturulamadı.");
    }
}

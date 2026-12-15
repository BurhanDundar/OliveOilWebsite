package com.zeytinova.user;

import com.zeytinova.common.error.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException() {
        super("Kullanıcı bulunamadı.");
    }
}

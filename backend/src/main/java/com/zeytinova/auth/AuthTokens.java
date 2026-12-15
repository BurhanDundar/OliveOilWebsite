package com.zeytinova.auth;

/** İstemciye çerez olarak verilecek token çifti. */
public record AuthTokens(String accessToken, String refreshToken) {
}

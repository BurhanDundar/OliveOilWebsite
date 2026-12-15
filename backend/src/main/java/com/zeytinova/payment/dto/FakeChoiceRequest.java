package com.zeytinova.payment.dto;

import jakarta.validation.constraints.NotNull;

public record FakeChoiceRequest(@NotNull Boolean success) {
}

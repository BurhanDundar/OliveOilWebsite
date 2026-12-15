package com.zeytinova.order.dto;

import jakarta.validation.constraints.Size;

public record OrderNoteRequest(@Size(max = 1000) String adminNote) {
}

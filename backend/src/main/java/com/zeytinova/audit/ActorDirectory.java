package com.zeytinova.audit;

import java.util.UUID;

/** Denetim modülünün kullanıcı modülüne bağımlı olmaması için tersine çevrilmiş bağımlılık. */
public interface ActorDirectory {

    String emailOf(UUID userId);
}

package com.zeytinova.audit;

/** Denetim kaydına yazılan yönetici işlemleri. */
public enum AuditAction {
    USER_ENABLED,
    USER_DISABLED,
    USER_ROLE_CHANGED,
    PRODUCT_CREATED,
    PRODUCT_UPDATED,
    PRODUCT_STATUS_CHANGED,
    PRODUCT_STOCK_ADJUSTED,
    PRODUCT_IMAGE_ADDED,
    PRODUCT_IMAGE_REMOVED,
    ORDER_STATUS_CHANGED,
    ORDER_NOTE_UPDATED
}

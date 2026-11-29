package com.familytree.exception;

/**
 * Exception personnalisée pour les erreurs métier de l'application familiale
 */
public class BusinessException extends RuntimeException {
    
    private final String errorCode;
    private final String i18nKey;

    public BusinessException(String message) {
        super(message);
        this.errorCode = null;
        this.i18nKey = null;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.i18nKey = null;
    }

    /**
     * Crée une exception avec code d'erreur et clé i18n
     */
    public BusinessException(String errorCode, String i18nKey, String defaultMessage) {
        super(defaultMessage);
        this.errorCode = errorCode;
        this.i18nKey = i18nKey;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getI18nKey() {
        return i18nKey;
    }

    // Codes d'erreur communs - à utiliser avec les messages i18n appropriés
    public static final String ERROR_CODE_NODE_DELETED = "NODE_DELETED";
    public static final String ERROR_CODE_USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String ERROR_CODE_PERMISSION_DENIED = "PERMISSION_DENIED";
    public static final String ERROR_CODE_INVALID_INPUT = "INVALID_INPUT";
    public static final String ERROR_CODE_CYCLE_DETECTED = "CYCLE_DETECTED";
    public static final String ERROR_CODE_ALREADY_EXISTS = "ALREADY_EXISTS";
    public static final String ERROR_CODE_PASSWORD_MUST_CHANGE = "PASSWORD_MUST_CHANGE";
}
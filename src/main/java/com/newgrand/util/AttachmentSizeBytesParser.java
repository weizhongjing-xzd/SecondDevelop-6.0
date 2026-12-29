package com.newgrand.util;

import java.math.BigDecimal;

/**
 * attachment_record.asr_size 在库中常为 DECIMAL（如 1200323.00），需按字节数解析为整数。
 */
public final class AttachmentSizeBytesParser {

    private AttachmentSizeBytesParser() {
    }

    public static int parseAsrSizeBytes(Object value, int defaultBytes) {
        if (value == null) {
            return defaultBytes;
        }
        if (value instanceof Number) {
            long n = ((Number) value).longValue();
            if (n < 0 || n > Integer.MAX_VALUE) {
                return defaultBytes;
            }
            return (int) n;
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return defaultBytes;
        }
        try {
            BigDecimal bd = new BigDecimal(s);
            if (bd.signum() < 0 || bd.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0) {
                return defaultBytes;
            }
            return bd.intValue();
        } catch (NumberFormatException e) {
            return defaultBytes;
        }
    }
}
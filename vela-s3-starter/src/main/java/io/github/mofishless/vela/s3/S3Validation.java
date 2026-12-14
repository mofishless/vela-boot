package io.github.mofishless.vela.s3;

import java.net.URI;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Pattern;

public final class S3Validation {

    private static final Pattern BUCKET = Pattern.compile("[a-z0-9][a-z0-9.-]{1,61}[a-z0-9]");
    private static final Pattern REGION = Pattern.compile("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?");
    private static final Pattern URL_PATH = Pattern.compile("(?:/[A-Za-z0-9._~-]+)*/?");
    private static final Pattern METADATA_KEY = Pattern.compile("[a-z0-9][a-z0-9-]{0,62}");
    private static final int MAX_KEY_BYTES = 1024;

    private S3Validation() {
    }

    static boolean bucket(String value) {
        return value != null && BUCKET.matcher(value).matches();
    }

    static boolean region(String value) {
        return value != null && REGION.matcher(value).matches();
    }

    static boolean credential(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character <= 32 || character >= 127) {
                return false;
            }
        }
        return true;
    }

    public static boolean key(String value) {
        if (value == null || value.isBlank() || value.startsWith("/") || value.endsWith("/")
                || value.contains("//") || value.indexOf('\\') >= 0
                || value.getBytes(StandardCharsets.UTF_8).length > MAX_KEY_BYTES) {
            return false;
        }
        if (value.codePoints().anyMatch(Character::isISOControl)) {
            return false;
        }
        for (String segment : value.split("/", -1)) {
            if (".".equals(segment) || "..".equals(segment)) {
                return false;
            }
        }
        return true;
    }

    public static boolean contentType(String value) {
        return value == null || value.isBlank() || (value.indexOf('/') >= 0 && printable(value));
    }

    public static boolean fileName(String value) {
        return value != null && !value.isBlank() && value.length() <= 255
                && value.codePoints().noneMatch(Character::isISOControl);
    }

    static boolean presignTtl(Duration value) {
        return value != null && value.getNano() == 0
                && value.compareTo(Duration.ofSeconds(1)) >= 0
                && value.compareTo(Duration.ofDays(7)) <= 0;
    }

    static boolean timeout(Duration value) {
        return value != null && value.isPositive() && value.getNano() % 1_000_000 == 0
                && value.compareTo(Duration.ofMillis(Integer.MAX_VALUE)) <= 0;
    }

    static boolean httpUrl(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            URI uri = URI.create(value);
            String scheme = uri.getScheme();
            int port = uri.getPort();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getHost() != null && uri.getRawUserInfo() == null
                    && uri.getRawQuery() == null && uri.getRawFragment() == null
                    && (port == -1 || (port > 0 && port <= 65535))
                    && URL_PATH.matcher(uri.getRawPath()).matches()
                    && uri.normalize().equals(uri);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    static boolean metadata(Map<String, String> metadata) {
        int encodedBytes = 0;
        for (Map.Entry<String, String> entry : metadata.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || !METADATA_KEY.matcher(key).matches() || value == null || value.isBlank()
                    || value.length() > 512 || value.codePoints().anyMatch(Character::isISOControl)) {
                return false;
            }
            int valueBytes = strictUtf8Length(value);
            if (valueBytes < 0) {
                return false;
            }
            encodedBytes += key.length() + valueBytes;
            if (encodedBytes > 4 * 1024) {
                return false;
            }
        }
        return true;
    }

    private static int strictUtf8Length(String value) {
        try {
            return StandardCharsets.UTF_8.newEncoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .encode(CharBuffer.wrap(value))
                    .remaining();
        } catch (CharacterCodingException ignored) {
            return -1;
        }
    }

    private static boolean printable(String value) {
        return value.length() <= 255 && value.chars().allMatch(character -> character >= 32 && character < 127);
    }
}

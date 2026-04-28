package com.rabbit.rabbit_java.common.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.util.Arrays;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class StringUtil {

    private static final Pattern NAMED_PLACEHOLDER = Pattern.compile("\\{(\\w+)\\}");
    private static final Pattern SNAKE_PASS1 = Pattern.compile("([a-z\\d])([A-Z])");
    private static final Pattern SNAKE_PASS2 = Pattern.compile("([A-Z]+)([A-Z][a-z])");
    private static final Pattern PHONE_INVALID_CHARS = Pattern.compile("[^0-9()\\- ]");

    private StringUtil() {
    }

    // -------------------------------------------------------------------------
    // 1. 日本語変換
    // -------------------------------------------------------------------------

    /**
     * ひらがなを全角カタカナに変換する。それ以外の文字はそのまま保持する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return 変換後文字列
     */
    public static String toKatakana(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch >= '\u3041' && ch <= '\u3096') {
                sb.append((char) (ch + 0x60));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    /**
     * 全角カタカナをひらがなに変換する。それ以外の文字はそのまま保持する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return 変換後文字列
     */
    public static String toHiragana(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch >= '\u30A1' && ch <= '\u30F6') {
                sb.append((char) (ch - 0x60));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    /**
     * 全角英数字・記号を半角に変換する。全角スペース（U+3000）は半角スペースに変換する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return 変換後文字列
     */
    public static String toHalfWidth(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\u3000') {
                sb.append(' ');
            } else if (ch >= '\uFF01' && ch <= '\uFF5E') {
                sb.append((char) (ch - 0xFEE0));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    /**
     * 半角英数字・記号を全角に変換する。半角スペースは全角スペース（U+3000）に変換する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return 変換後文字列
     */
    public static String toFullWidth(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == ' ') {
                sb.append('\u3000');
            } else if (ch >= '!' && ch <= '~') {
                sb.append((char) (ch + 0xFEE0));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // 2. バイト長操作
    // -------------------------------------------------------------------------

    /**
     * 文字列を指定バイト数以内に切り詰める。マルチバイト文字の途中で切れないよう安全に処理する。
     *
     * @param value    切り詰め対象文字列（null の場合は null を返す）
     * @param maxBytes 最大バイト数
     * @param charset  使用する文字セット
     * @return 切り詰め後文字列
     */
    public static String truncateByByteLength(String value, int maxBytes, Charset charset) {
        if (value == null) {
            return null;
        }
        if (charset == null) {
            throw new NullPointerException();
        }
        if (maxBytes < 0) {
            throw new IllegalArgumentException();
        }
        byte[] bytes = value.getBytes(charset);
        if (bytes.length <= maxBytes) {
            return value;
        }
        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes, 0, maxBytes);
        CharBuffer charBuffer = CharBuffer.allocate(maxBytes);
        decoder.decode(byteBuffer, charBuffer, true);
        charBuffer.flip();
        return charBuffer.toString();
    }

    // -------------------------------------------------------------------------
    // 3. PII マスキング
    // -------------------------------------------------------------------------

    /**
     * メールアドレスをマスキングする。ローカルパートの先頭1文字を残し残りを * で埋める。
     * フォーマットが不正な場合は {@link IllegalArgumentException} をスローする。
     *
     * @param email メールアドレス（null の場合は null を返す）
     * @return マスキング後のメールアドレス
     * @throws IllegalArgumentException メールアドレスのフォーマットが不正な場合
     */
    public static String maskEmail(String email) {
        if (email == null) {
            return null;
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex == email.length() - 1) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (atIndex != email.lastIndexOf('@')) {
            throw new IllegalArgumentException("Invalid email format");
        }
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        String maskedLocal = local.charAt(0) + "*".repeat(local.length() - 1);
        return maskedLocal + domain;
    }

    /**
     * 電話番号をマスキングする。数字の先頭3桁と末尾4桁を残し、中間桁を * で置換する。
     * 区切り文字（-, (, ), スペース）の位置は保持する。
     * フォーマットが不正な場合は {@link IllegalArgumentException} をスローする。
     *
     * @param phone 電話番号（null の場合は null を返す）
     * @return マスキング後の電話番号
     * @throws IllegalArgumentException 電話番号のフォーマットが不正な場合
     */
    public static String maskPhone(String phone) {
        if (phone == null) {
            return null;
        }
        if (PHONE_INVALID_CHARS.matcher(phone).find()) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        if (digitsOnly.isEmpty()) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
        int totalDigits = digitsOnly.length();
        int keepHead = 3;
        int keepTail = 4;
        // 桁数が少ない場合は先頭・末尾の保持桁数を調整
        if (totalDigits <= keepHead + keepTail) {
            keepHead = Math.min(keepHead, totalDigits / 2);
            keepTail = totalDigits - keepHead;
        }
        // マスク対象の digit インデックス範囲 [keepHead, totalDigits - keepTail)
        int maskStart = keepHead;
        int maskEnd = totalDigits - keepTail;

        StringBuilder result = new StringBuilder();
        int digitCount = 0;
        for (int i = 0; i < phone.length(); i++) {
            char ch = phone.charAt(i);
            if (Character.isDigit(ch)) {
                if (digitCount >= maskStart && digitCount < maskEnd) {
                    result.append('*');
                } else {
                    result.append(ch);
                }
                digitCount++;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    // -------------------------------------------------------------------------
    // 4. 名前付きプレースホルダー
    // -------------------------------------------------------------------------

    /**
     * {@code {placeholderName}} 形式の名前付きプレースホルダーを Map の値で置換する。
     * 未定義のプレースホルダーはそのまま残す。
     *
     * @param template テンプレート文字列（null の場合は null を返す）
     * @param params   プレースホルダー名と値のマップ（null の場合はテンプレートをそのまま返す）
     * @return 置換後の文字列
     */
    public static String formatNamed(String template, Map<String, ?> params) {
        if (template == null) {
            return null;
        }
        if (params == null || params.isEmpty()) {
            return template;
        }
        return NAMED_PLACEHOLDER.matcher(template)
                .replaceAll(mr -> {
                    Object val = params.get(mr.group(1));
                    return val != null ? Matcher.quoteReplacement(String.valueOf(val)) : Matcher.quoteReplacement(mr.group(0));
                });
    }

    // -------------------------------------------------------------------------
    // 5. ケース変換
    // -------------------------------------------------------------------------

    /**
     * snake_case 文字列を camelCase に変換する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return camelCase 文字列
     */
    public static String toCamelCase(String value) {
        if (value == null) {
            return null;
        }
        String[] parts = value.split("_");
        if (parts.length == 0) {
            return value;
        }
        // Skip leading empty tokens (from leading underscores)
        int firstNonEmpty = -1;
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                firstNonEmpty = i;
                break;
            }
        }
        if (firstNonEmpty == -1) {
            return value.isEmpty() ? "" : value;
        }
        StringBuilder sb = new StringBuilder(parts[firstNonEmpty].toLowerCase());
        for (int i = firstNonEmpty + 1; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
                sb.append(parts[i].substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    /**
     * camelCase または PascalCase 文字列を snake_case に変換する。
     * 連続大文字（例: HTTPSRequest）は1単語として扱う。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return snake_case 文字列
     */
    public static String toSnakeCase(String value) {
        if (value == null) {
            return null;
        }
        String pass1 = SNAKE_PASS1.matcher(value).replaceAll("$1_$2");
        String pass2 = SNAKE_PASS2.matcher(pass1).replaceAll("$1_$2");
        return pass2.toLowerCase();
    }

    /**
     * snake_case 文字列を PascalCase に変換する。
     *
     * @param value 変換対象文字列（null の場合は null を返す）
     * @return PascalCase 文字列
     */
    public static String toPascalCase(String value) {
        if (value == null) {
            return null;
        }
        String camel = toCamelCase(value);
        if (camel.isEmpty()) {
            return camel;
        }
        return Character.toUpperCase(camel.charAt(0)) + camel.substring(1);
    }

    // -------------------------------------------------------------------------
    // 6. Null/Blank セーフ結合
    // -------------------------------------------------------------------------

    /**
     * null・空文字・空白のみの要素を除外して結合する。
     *
     * @param delimiter 区切り文字
     * @param values    結合対象の文字列（可変長引数）
     * @return 結合後文字列（有効な要素が0件の場合は空文字列）
     */
    public static String joinNonBlank(String delimiter, String... values) {
        if (values == null) {
            return "";
        }
        return Arrays.stream(values)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(delimiter));
    }

    /**
     * null・空文字・空白のみの要素を除外して結合する（Iterable 版）。
     *
     * @param delimiter 区切り文字
     * @param values    結合対象の文字列
     * @return 結合後文字列（有効な要素が0件の場合は空文字列）
     */
    public static String joinNonBlank(String delimiter, Iterable<String> values) {
        if (values == null) {
            return "";
        }
        return StreamSupport.stream(values.spliterator(), false)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(delimiter));
    }
}

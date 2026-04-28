package com.rabbit.rabbit_java.common.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StringUtilTest {

    // =========================================================================
    // toKatakana
    // =========================================================================

    @Test
    void toKatakana_null入力はnullを返す() {
        assertNull(StringUtil.toKatakana(null));
    }

    @Test
    void toKatakana_空文字は空文字を返す() {
        assertEquals("", StringUtil.toKatakana(""));
    }

    @Test
    void toKatakana_ひらがなをカタカナに変換する() {
        assertEquals("アイウエオ", StringUtil.toKatakana("あいうえお"));
    }

    @Test
    void toKatakana_混在文字列でひらがなのみ変換する() {
        assertEquals("テスト abc 123", StringUtil.toKatakana("テスト abc 123"));
        assertEquals("アイウ漢字ABC", StringUtil.toKatakana("あいう漢字ABC"));
    }

    @Test
    void toKatakana_カタカナはそのまま保持する() {
        assertEquals("カタカナ", StringUtil.toKatakana("カタカナ"));
    }

    // =========================================================================
    // toHiragana
    // =========================================================================

    @Test
    void toHiragana_null入力はnullを返す() {
        assertNull(StringUtil.toHiragana(null));
    }

    @Test
    void toHiragana_空文字は空文字を返す() {
        assertEquals("", StringUtil.toHiragana(""));
    }

    @Test
    void toHiragana_カタカナをひらがなに変換する() {
        assertEquals("あいうえお", StringUtil.toHiragana("アイウエオ"));
    }

    @Test
    void toHiragana_混在文字列でカタカナのみ変換する() {
        assertEquals("かたかな漢字ABC", StringUtil.toHiragana("カタカナ漢字ABC"));
    }

    @Test
    void toHiragana_ひらがなはそのまま保持する() {
        assertEquals("ひらがな", StringUtil.toHiragana("ひらがな"));
    }

    // =========================================================================
    // toHalfWidth
    // =========================================================================

    @Test
    void toHalfWidth_null入力はnullを返す() {
        assertNull(StringUtil.toHalfWidth(null));
    }

    @Test
    void toHalfWidth_空文字は空文字を返す() {
        assertEquals("", StringUtil.toHalfWidth(""));
    }

    @Test
    void toHalfWidth_全角英数字を半角に変換する() {
        assertEquals("Abc123", StringUtil.toHalfWidth("Ａｂｃ１２３"));
    }

    @Test
    void toHalfWidth_全角スペースを半角スペースに変換する() {
        assertEquals(" ", StringUtil.toHalfWidth("\u3000"));
    }

    @Test
    void toHalfWidth_日本語はそのまま保持する() {
        assertEquals("あいうアイウ漢字", StringUtil.toHalfWidth("あいうアイウ漢字"));
    }

    @Test
    void toHalfWidth_半角文字はそのまま保持する() {
        assertEquals("Hello 123", StringUtil.toHalfWidth("Hello 123"));
    }

    @Test
    void toHalfWidth_全角記号を半角に変換する() {
        assertEquals("!?@", StringUtil.toHalfWidth("！？＠"));
    }

    // =========================================================================
    // toFullWidth
    // =========================================================================

    @Test
    void toFullWidth_null入力はnullを返す() {
        assertNull(StringUtil.toFullWidth(null));
    }

    @Test
    void toFullWidth_空文字は空文字を返す() {
        assertEquals("", StringUtil.toFullWidth(""));
    }

    @Test
    void toFullWidth_半角英数字を全角に変換する() {
        assertEquals("Ａｂｃ１２３", StringUtil.toFullWidth("Abc123"));
    }

    @Test
    void toFullWidth_半角スペースを全角スペースに変換する() {
        assertEquals("\u3000", StringUtil.toFullWidth(" "));
    }

    @Test
    void toFullWidth_日本語はそのまま保持する() {
        assertEquals("あいうアイウ漢字", StringUtil.toFullWidth("あいうアイウ漢字"));
    }

    @Test
    void toFullWidth_半角記号を全角に変換する() {
        assertEquals("！？＠", StringUtil.toFullWidth("!?@"));
    }

    // =========================================================================
    // truncateByByteLength
    // =========================================================================

    @Test
    void truncateByByteLength_null入力はnullを返す() {
        assertNull(StringUtil.truncateByByteLength(null, 10, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_空文字は空文字を返す() {
        assertEquals("", StringUtil.truncateByByteLength("", 10, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_バイト数以内の文字列はそのまま返す() {
        assertEquals("Hello", StringUtil.truncateByByteLength("Hello", 10, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_バイト境界ぴったりで切り詰める() {
        // "あいう" = 9 bytes (UTF-8: 3 bytes each)
        assertEquals("あいう", StringUtil.truncateByByteLength("あいうえお", 9, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_バイト境界超過で安全に切り詰める() {
        // 10 bytes -> "あいう"(9 bytes), "え" starts at byte 10 so cut after "あいう"
        assertEquals("あいう", StringUtil.truncateByByteLength("あいうえお", 10, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_ASCII混在で正しく切り詰める() {
        // "Hello世界" = 5 + 3 + 3 = 11 bytes; maxBytes=8 -> "Hello世"(8 bytes)
        assertEquals("Hello世", StringUtil.truncateByByteLength("Hello世界", 8, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_negativeMaxBytes_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> StringUtil.truncateByByteLength("test", -1, StandardCharsets.UTF_8));
    }

    @Test
    void truncateByByteLength_nullCharset_throws() {
        assertThrows(NullPointerException.class,
                () -> StringUtil.truncateByByteLength("test", 10, null));
    }

    // =========================================================================
    // maskEmail
    // =========================================================================

    @Test
    void maskEmail_null入力はnullを返す() {
        assertNull(StringUtil.maskEmail(null));
    }

    @Test
    void maskEmail_正常なメールアドレスをマスキングする() {
        assertEquals("t*****@example.co.jp", StringUtil.maskEmail("tanaka@example.co.jp"));
    }

    @Test
    void maskEmail_ローカルパート1文字のメールはマスキングしない() {
        assertEquals("a@x.com", StringUtil.maskEmail("a@x.com"));
    }

    @Test
    void maskEmail_ローカルパート2文字のメールは1文字残してマスキングする() {
        assertEquals("a*@x.com", StringUtil.maskEmail("ab@x.com"));
    }

    @Test
    void maskEmail_atマークなしは例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskEmail("invalidemail"));
    }

    @Test
    void maskEmail_ローカルパートなしは例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskEmail("@example.com"));
    }

    @Test
    void maskEmail_ドメインなしは例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskEmail("user@"));
    }

    @Test
    void maskEmail_空文字は例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskEmail(""));
    }

    @Test
    void maskEmail_multipleAtMarks_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskEmail("a@b@c"));
    }

    // =========================================================================
    // maskPhone
    // =========================================================================

    @Test
    void maskPhone_null入力はnullを返す() {
        assertNull(StringUtil.maskPhone(null));
    }

    @Test
    void maskPhone_ハイフンあり電話番号をマスキングする() {
        assertEquals("090-****-5678", StringUtil.maskPhone("090-1234-5678"));
    }

    @Test
    void maskPhone_ハイフンなし電話番号をマスキングする() {
        assertEquals("090****5678", StringUtil.maskPhone("09012345678"));
    }

    @Test
    void maskPhone_市外局番形式をマスキングする() {
        // 10桁: 先頭3桁"031" + 末尾4桁"5678" → 中間"234"をマスク
        assertEquals("03-1***-5678", StringUtil.maskPhone("03-1234-5678"));
    }

    @Test
    void maskPhone_不正文字列は例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskPhone("abc-1234-5678"));
    }

    @Test
    void maskPhone_数字なしは例外をスローする() {
        assertThrows(IllegalArgumentException.class, () -> StringUtil.maskPhone("---"));
    }

    @Test
    void maskPhone_括弧区切りをマスキングする() {
        // 11桁: 先頭3桁"090" + 末尾4桁"5678" → 中間"1234"をマスク
        assertEquals("(090)****-5678", StringUtil.maskPhone("(090)1234-5678"));
    }

    @Test
    void maskPhone_短い桁数で調整ロジックが動作する() {
        // 5桁: keepHead+keepTail=7 > 5なので調整される (keepHead=2, keepTail=3)
        // 先頭2桁+末尾3桁=5桁で全桁カバー → マスクなし
        assertEquals("12345", StringUtil.maskPhone("12345"));
    }

    // =========================================================================
    // formatNamed
    // =========================================================================

    @Test
    void formatNamed_nullTemplateはnullを返す() {
        assertNull(StringUtil.formatNamed(null, Map.of("key", "value")));
    }

    @Test
    void formatNamed_nullMapはtemplateをそのまま返す() {
        assertEquals("Hello {name}", StringUtil.formatNamed("Hello {name}", null));
    }

    @Test
    void formatNamed_空のmapはtemplateをそのまま返す() {
        assertEquals("Hello {name}", StringUtil.formatNamed("Hello {name}", Map.of()));
    }

    @Test
    void formatNamed_プレースホルダーを置換する() {
        assertEquals("こんにちは田中さん",
                StringUtil.formatNamed("こんにちは{name}さん", Map.of("name", "田中")));
    }

    @Test
    void formatNamed_複数プレースホルダーを置換する() {
        assertEquals("Hello World!",
                StringUtil.formatNamed("Hello {who}!", Map.of("who", "World")));
    }

    @Test
    void formatNamed_未定義プレースホルダーはそのまま残す() {
        assertEquals("{greeting} Bob",
                StringUtil.formatNamed("{greeting} {name}", Map.of("name", "Bob")));
    }

    @Test
    void formatNamed_プレースホルダーなしはそのまま返す() {
        assertEquals("no placeholders", StringUtil.formatNamed("no placeholders", Map.of("key", "val")));
    }

    @Test
    void formatNamed_String以外の値はStringValueOfで変換する() {
        Map<String, Object> params = new java.util.HashMap<>();
        params.put("count", 42);
        assertEquals("合計: 42件", StringUtil.formatNamed("合計: {count}件", params));
    }

    @Test
    void formatNamed_空templateは空文字を返す() {
        assertEquals("", StringUtil.formatNamed("", Map.of("key", "val")));
    }

    @Test
    void formatNamed_specialChars_dollarSign() {
        assertEquals("val:$1", StringUtil.formatNamed("val:{key}", Map.of("key", "$1")));
    }

    @Test
    void formatNamed_specialChars_backslash() {
        assertEquals("val:a\\b", StringUtil.formatNamed("val:{key}", Map.of("key", "a\\b")));
    }

    // =========================================================================
    // toCamelCase
    // =========================================================================

    @Test
    void toCamelCase_null入力はnullを返す() {
        assertNull(StringUtil.toCamelCase(null));
    }

    @Test
    void toCamelCase_空文字は空文字を返す() {
        assertEquals("", StringUtil.toCamelCase(""));
    }

    @Test
    void toCamelCase_snake_caseをcamelCaseに変換する() {
        assertEquals("userName", StringUtil.toCamelCase("user_name"));
    }

    @Test
    void toCamelCase_複数アンダースコアを変換する() {
        assertEquals("firstNameKanji", StringUtil.toCamelCase("first_name_kanji"));
    }

    @Test
    void toCamelCase_アンダースコアなしはそのまま小文字で返す() {
        assertEquals("hello", StringUtil.toCamelCase("hello"));
    }

    @Test
    void toCamelCase_連続アンダースコアは空要素をスキップする() {
        // "a__b" → parts=["a","","b"] → 空要素はスキップ → "aB"
        assertEquals("aB", StringUtil.toCamelCase("a__b"));
    }

    // =========================================================================
    // toSnakeCase
    // =========================================================================

    @Test
    void toSnakeCase_null入力はnullを返す() {
        assertNull(StringUtil.toSnakeCase(null));
    }

    @Test
    void toSnakeCase_空文字は空文字を返す() {
        assertEquals("", StringUtil.toSnakeCase(""));
    }

    @Test
    void toSnakeCase_camelCaseをsnake_caseに変換する() {
        assertEquals("user_name", StringUtil.toSnakeCase("userName"));
    }

    @Test
    void toSnakeCase_PascalCaseをsnake_caseに変換する() {
        assertEquals("first_name_kanji", StringUtil.toSnakeCase("FirstNameKanji"));
    }

    @Test
    void toSnakeCase_連続大文字を1単語として扱う() {
        assertEquals("https_request", StringUtil.toSnakeCase("HTTPSRequest"));
    }

    // =========================================================================
    // toPascalCase
    // =========================================================================

    @Test
    void toPascalCase_null入力はnullを返す() {
        assertNull(StringUtil.toPascalCase(null));
    }

    @Test
    void toPascalCase_空文字は空文字を返す() {
        assertEquals("", StringUtil.toPascalCase(""));
    }

    @Test
    void toPascalCase_snake_caseをPascalCaseに変換する() {
        assertEquals("UserName", StringUtil.toPascalCase("user_name"));
    }

    @Test
    void toPascalCase_単語1つを正しく変換する() {
        assertEquals("Http", StringUtil.toPascalCase("http"));
    }

    // =========================================================================
    // joinNonBlank (varargs)
    // =========================================================================

    @Test
    void joinNonBlank_varargs_null配列は空文字を返す() {
        assertEquals("", StringUtil.joinNonBlank(", ", (String[]) null));
    }

    @Test
    void joinNonBlank_varargs_null要素を除外して結合する() {
        assertEquals("東京都, 新宿区", StringUtil.joinNonBlank(", ", "東京都", null, "新宿区"));
    }

    @Test
    void joinNonBlank_varargs_空白のみ要素を除外して結合する() {
        assertEquals("山田 太郎", StringUtil.joinNonBlank(" ", "山田", "  ", "太郎"));
    }

    @Test
    void joinNonBlank_varargs_全要素無効の場合は空文字を返す() {
        assertEquals("", StringUtil.joinNonBlank("-", null, "", "  "));
    }

    @Test
    void joinNonBlank_varargs_有効要素1つはそのまま返す() {
        assertEquals("only", StringUtil.joinNonBlank(", ", null, "only", ""));
    }

    @Test
    void joinNonBlank_varargs_空配列は空文字を返す() {
        assertEquals("", StringUtil.joinNonBlank(", "));
    }

    @Test
    void joinNonBlank_varargs_全要素有効は全て結合する() {
        assertEquals("A, B, C", StringUtil.joinNonBlank(", ", "A", "B", "C"));
    }

    // =========================================================================
    // joinNonBlank (Iterable)
    // =========================================================================

    @Test
    void joinNonBlank_iterable_nullは空文字を返す() {
        assertEquals("", StringUtil.joinNonBlank(", ", (Iterable<String>) null));
    }

    @Test
    void joinNonBlank_iterable_null要素を除外して結合する() {
        List<String> values = java.util.Arrays.asList("東京都", null, "新宿区", "  ");
        assertEquals("東京都, 新宿区", StringUtil.joinNonBlank(", ", values));
    }

    @Test
    void joinNonBlank_iterable_全要素無効の場合は空文字を返す() {
        List<String> values = java.util.Arrays.asList(null, "", "   ");
        assertEquals("", StringUtil.joinNonBlank("-", values));
    }

    @Test
    void joinNonBlank_iterable_空リストは空文字を返す() {
        assertEquals("", StringUtil.joinNonBlank(", ", List.of()));
    }

    @Test
    void joinNonBlank_iterable_全要素有効は全て結合する() {
        assertEquals("A, B, C", StringUtil.joinNonBlank(", ", List.of("A", "B", "C")));
    }
}

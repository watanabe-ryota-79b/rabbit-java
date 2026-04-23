package com.rabbit.rabbit_java.npe.service;

import com.rabbit.rabbit_java.npe.dto.NpeRequest;
import com.rabbit.rabbit_java.npe.dto.NpeResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class NpeService {

    // Pattern 1 - 明白な NPE
    // resolveLabel は不明なキーに対して null を返す。
    // 呼び出し元は null チェックなしで .toUpperCase() を呼ぶため NPE が発生する。
    private static final Map<String, String> LABELS =
            Map.of("a", "alpha", "b", "beta", "c", "gamma");

    private String resolveLabel(String key) {
        return LABELS.get(key);
    }

    public NpeResponse obviousNpe(String key) {
        String label = resolveLabel(key);
        return NpeResponse.builder()
                .pattern("pattern1")
                .result(label.toUpperCase())
                .build();
    }

    // Pattern 2 - オートボクシング NPE
    // Map.get() が null を返した場合、int への自動アンボクシングで NPE が発生する。
    private static final Map<String, Integer> SCORES =
            Map.of("alice", 95, "bob", 87, "carol", 72);

    public NpeResponse autoboxingNpe(String username) {
        int score = SCORES.get(username);
        return NpeResponse.builder()
                .pattern("pattern2")
                .result(String.valueOf(score))
                .build();
    }

    // Pattern 3 - メソッドチェーン NPE
    // request != null のチェックで安全に見えるが、
    // request.getInner() が null の場合に getValue() で NPE が発生する。
    public NpeResponse chainingNpe(NpeRequest request) {
        if (request != null) {
            String value = request.getInner().getValue();
            return NpeResponse.builder()
                    .pattern("pattern3")
                    .result(value)
                    .build();
        }
        return NpeResponse.builder().pattern("pattern3").result("no-request").build();
    }

    // Pattern 4 - Optional.get() の誤用
    // prefix にマッチする要素がない場合、空の Optional に対して .get() を呼ぶと
    // NoSuchElementException が発生する。
    private static final List<String> WORDS =
            List.of("apple", "apricot", "banana", "blueberry", "cherry");

    public NpeResponse optionalGetNpe(String prefix) {
        Optional<String> found = WORDS.stream()
                .filter(w -> w.startsWith(prefix))
                .findFirst();
        String word = found.get();
        return NpeResponse.builder()
                .pattern("pattern4")
                .result(word)
                .build();
    }

    // Pattern 5 - null コレクションの foreach
    // items が null の場合、拡張 for ループで NPE が発生する。
    // リクエストパラメータが未送信の場合、items フィールドは null のままになる。
    public NpeResponse nullCollectionNpe(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            sb.append(item).append(",");
        }
        return NpeResponse.builder()
                .pattern("pattern5")
                .result(sb.toString())
                .build();
    }
}

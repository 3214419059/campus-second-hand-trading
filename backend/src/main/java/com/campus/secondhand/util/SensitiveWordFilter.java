package com.campus.secondhand.util;

import com.campus.secondhand.mapper.SensitiveWordMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 基于 DFA（确定有限状态自动机）前缀树的敏感词初审过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SensitiveWordFilter {

    private static final List<String> DEFAULT_WORDS = List.of(
            "代考", "替考", "论文代写", "毕业论文代做", "假证", "办证",
            "管制刀具", "烟花爆竹", "赌博", "刷单", "高利贷", "校园贷", "微信号加我", "走私", "盗版光盘"
    );

    private final SensitiveWordMapper sensitiveWordMapper;

    private volatile Map<Character, Object> dfaRoot = new HashMap<>();

    @PostConstruct
    public void reload() {
        List<String> words;
        try {
            words = sensitiveWordMapper.selectAllEnabledWords();
            if (words == null || words.isEmpty()) {
                words = DEFAULT_WORDS;
            }
        } catch (Exception e) {
            log.warn("从数据库加载敏感词库失败，使用内置词库兜底: {}", e.getMessage());
            words = DEFAULT_WORDS;
        }
        buildTrie(words);
        log.info("DFA 敏感词过滤器初始化完成，已加载词条数: {}", words.size());
    }

    @SuppressWarnings("unchecked")
    public void buildTrie(Collection<String> words) {
        Map<Character, Object> root = new HashMap<>();
        for (String raw : words) {
            if (!StringUtils.hasText(raw)) continue;
            String word = raw.trim().toLowerCase();
            Map<Character, Object> current = root;
            for (int i = 0; i < word.length(); i++) {
                char c = word.charAt(i);
                Map<Character, Object> next = (Map<Character, Object>) current.get(c);
                if (next == null) {
                    next = new HashMap<>();
                    current.put(c, next);
                }
                current = next;
            }
            current.put('\0', Boolean.TRUE);
        }
        this.dfaRoot = root;
    }

    /**
     * 检出文本中命中的所有敏感词（去重保序）
     */
    @SuppressWarnings("unchecked")
    public List<String> findSensitiveWords(String text) {
        if (!StringUtils.hasText(text) || dfaRoot.isEmpty()) {
            return Collections.emptyList();
        }
        String lower = text.toLowerCase();
        Set<String> hits = new LinkedHashSet<>();
        Map<Character, Object> root = this.dfaRoot;

        for (int i = 0; i < lower.length(); i++) {
            Map<Character, Object> current = root;
            int matchLen = 0;
            for (int j = i; j < lower.length(); j++) {
                char c = lower.charAt(j);
                Object node = current.get(c);
                if (node == null) {
                    break;
                }
                current = (Map<Character, Object>) node;
                if (Boolean.TRUE.equals(current.get('\0'))) {
                    matchLen = j - i + 1;
                }
            }
            if (matchLen > 0) {
                hits.add(text.substring(i, i + matchLen));
                i += matchLen - 1;
            }
        }
        return new ArrayList<>(hits);
    }

    public boolean containsSensitiveWord(String text) {
        return !findSensitiveWords(text).isEmpty();
    }
}

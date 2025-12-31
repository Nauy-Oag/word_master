package com.wordmaster.util;

import com.wordmaster.entity.Word;
import com.wordmaster.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * ECDICT 词典导入工具
 * 
 * 使用方法：启动应用时添加参数 --import.dict=true --import.file=ecdict.csv
 * 可选参数：
 *   --import.limit=1000    限制导入数量（默认不限制）
 *   --import.cet4=true     只导入CET4词汇
 *   --import.cet6=true     只导入CET6词汇
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DictImporter implements CommandLineRunner {

    private final WordMapper wordMapper;
    
    // 批量插入大小
    private static final int BATCH_SIZE = 500;

    @Override
    public void run(String... args) throws Exception {
        String filePath = null;
        boolean shouldImport = false;
        int limit = -1;
        boolean cet4Only = false;
        boolean cet6Only = false;

        for (String arg : args) {
            if (arg.startsWith("--import.dict=true")) {
                shouldImport = true;
            } else if (arg.startsWith("--import.file=")) {
                filePath = arg.substring("--import.file=".length());
            } else if (arg.startsWith("--import.limit=")) {
                limit = Integer.parseInt(arg.substring("--import.limit=".length()));
            } else if (arg.equals("--import.cet4=true")) {
                cet4Only = true;
            } else if (arg.equals("--import.cet6=true")) {
                cet6Only = true;
            }
        }

        if (!shouldImport || filePath == null) {
            return;
        }

        log.info("========== 开始导入词典 ==========");
        log.info("文件路径: {}", filePath);
        log.info("导入限制: {}", limit > 0 ? limit : "无限制");
        log.info("仅CET4: {}, 仅CET6: {}", cet4Only, cet6Only);

        importDict(filePath, limit, cet4Only, cet6Only);
    }

    @Transactional
    public void importDict(String filePath, int limit, boolean cet4Only, boolean cet6Only) {
        int totalCount = 0;
        int importedCount = 0;
        int skippedCount = 0;
        List<Word> batch = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(filePath, StandardCharsets.UTF_8))) {
            
            // 跳过标题行
            String header = reader.readLine();
            log.info("CSV标题: {}", header);

            String line;
            while ((line = reader.readLine()) != null) {
                totalCount++;
                
                if (limit > 0 && importedCount >= limit) {
                    break;
                }

                try {
                    Word word = parseLine(line, cet4Only, cet6Only);
                    if (word != null) {
                        batch.add(word);
                        importedCount++;

                        // 批量插入
                        if (batch.size() >= BATCH_SIZE) {
                            saveBatch(batch);
                            batch.clear();
                            log.info("已导入 {} 条记录...", importedCount);
                        }
                    } else {
                        skippedCount++;
                    }
                } catch (Exception e) {
                    skippedCount++;
                    if (skippedCount <= 10) {
                        log.warn("解析行失败 ({}): {}", totalCount, e.getMessage());
                    }
                }
            }

            // 插入剩余记录
            if (!batch.isEmpty()) {
                saveBatch(batch);
            }

        } catch (Exception e) {
            log.error("导入失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }

        log.info("========== 导入完成 ==========");
        log.info("总处理: {} 条", totalCount);
        log.info("成功导入: {} 条", importedCount);
        log.info("跳过: {} 条", skippedCount);
    }

    private void saveBatch(List<Word> batch) {
        for (Word word : batch) {
            try {
                wordMapper.insert(word);
            } catch (Exception e) {
                // 忽略重复记录
                log.trace("插入失败(可能重复): {}", word.getWord());
            }
        }
    }

    /**
     * 解析CSV行
     * 格式: word,phonetic,definition,translation,pos,collins,oxford,tag,bnc,frq,exchange,detail,audio
     */
    private Word parseLine(String line, boolean cet4Only, boolean cet6Only) {
        String[] fields = parseCSVLine(line);
        
        if (fields.length < 8) {
            return null;
        }

        String wordText = fields[0].trim();
        String phonetic = fields.length > 1 ? fields[1].trim() : "";
        String definition = fields.length > 2 ? fields[2].trim() : "";
        String translation = fields.length > 3 ? fields[3].trim() : "";
        String collins = fields.length > 5 ? fields[5].trim() : "";
        String tag = fields.length > 7 ? fields[7].trim() : "";

        // 过滤条件
        if (wordText.isEmpty() || wordText.startsWith("-") || wordText.contains(" ")) {
            return null; // 跳过后缀和词组
        }

        // 只包含字母的单词
        if (!wordText.matches("^[a-zA-Z]+$")) {
            return null;
        }

        // CET4/CET6 过滤
        if (cet4Only && !tag.contains("cet4")) {
            return null;
        }
        if (cet6Only && !tag.contains("cet6")) {
            return null;
        }

        // 如果没有翻译，跳过
        if (translation.isEmpty() && definition.isEmpty()) {
            return null;
        }

        Word word = new Word();
        word.setWord(wordText);
        
        // 音标处理
        if (!phonetic.isEmpty()) {
            word.setPhonetic("/" + phonetic.replace("/", "") + "/");
        }

        // 释义：优先使用中文翻译
        String finalDef = translation.isEmpty() ? definition : translation;
        // 截取第一个释义，避免太长
        if (finalDef.length() > 500) {
            finalDef = finalDef.substring(0, 500) + "...";
        }
        word.setDefinition(finalDef.replace("\n", "; ").replace("\\n", "; "));

        // 分类
        word.setCategory(determineCategory(tag));

        // 难度等级 (根据Collins等级或标签)
        word.setDifficultyLevel(determineDifficulty(collins, tag));

        return word;
    }

    /**
     * 解析CSV行（处理引号内的逗号）
     */
    private String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());

        return fields.toArray(new String[0]);
    }

    /**
     * 确定分类
     */
    private String determineCategory(String tag) {
        if (tag.contains("gre")) return "GRE";
        if (tag.contains("toefl")) return "TOEFL";
        if (tag.contains("ielts")) return "IELTS";
        if (tag.contains("cet6")) return "CET6";
        if (tag.contains("cet4")) return "CET4";
        if (tag.contains("gk")) return "高考";
        if (tag.contains("zk")) return "中考";
        return "其他";
    }

    /**
     * 确定难度等级
     */
    private int determineDifficulty(String collins, String tag) {
        // 优先使用Collins等级
        if (!collins.isEmpty()) {
            try {
                int level = Integer.parseInt(collins);
                return Math.max(1, Math.min(5, 6 - level)); // Collins 5->1, 1->5
            } catch (NumberFormatException ignored) {}
        }

        // 根据标签判断
        if (tag.contains("gre")) return 5;
        if (tag.contains("toefl")) return 4;
        if (tag.contains("ielts")) return 4;
        if (tag.contains("cet6")) return 3;
        if (tag.contains("cet4")) return 2;
        if (tag.contains("gk")) return 2;
        if (tag.contains("zk")) return 1;

        return 2; // 默认
    }
}


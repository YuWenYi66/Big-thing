package com.zhao.untils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 大模型工具类 - 使用原生 HTTP 请求调用通义千问
 */
@Slf4j
@Component
public class AiUtil {

    // 从 application.yml 中读取 API Key，避免硬编码
    @Value("${ai.qwen.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 调用通义千问进行文章自动打标
     * @param content 文章内容
     * @return JSON 字符串，包含 category 和 tags
     */
    public String autoTagArticle(String content) {
        // 1. 准备请求地址（通义千问 DashScope API）
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 2. 设置请求头：指定内容类型为 JSON，并携带认证 Token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 3. 构造提示词 (Prompt)：明确要求 AI 返回纯 JSON 格式
        String prompt = "请分析以下文章内容，并返回一个JSON对象，包含两个字段：\n" +
                "1. \"category\": 文章分类（如：科技、生活、娱乐等）\n" +
                "2. \"tags\": 文章标签数组（如：[\"Java\", \"编程\"]）\n" +
                "注意：只返回JSON字符串，不要包含任何Markdown标记或额外解释。\n" +
                "文章内容：" + content;

        // 4. 构造请求体：按照通义千问 API 规范组装数据
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        input.put("messages", new Object[]{
            Map.of("role", "user", "content", prompt)
        });
        body.put("model", "qwen-turbo"); // 使用性价比高的 Turbo 模型
        body.put("input", input);
        body.put("parameters", Map.of("result_format", "message"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 5. 发送 POST 请求并获取响应
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            // 6. 解析返回结果：提取 AI 生成的具体内容
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject jsonResult = JSON.parseObject(response.getBody());
                return jsonResult.getJSONObject("output")
                                 .getJSONArray("choices")
                                 .getJSONObject(0)
                                 .getJSONObject("message")
                                 .getString("content");
            }
        } catch (Exception e) {
            log.error("AI 调用失败", e);
        }
        return null;
    }

    /**
     * AI内容质量检测 - 检测文章是否包含敏感词、广告、低质内容
     * @param content 文章内容
     * @return JSON字符串，包含score(0-100)、isSafe(boolean)、reason(原因说明)
     */
    public String checkContentQuality(String content) {
        // 1. 准备请求地址（通义千问 DashScope API）
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 2. 设置请求头：指定内容类型为 JSON，并携带认证 Token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 3. 构造提示词 (Prompt)：要求AI进行内容质量评估
        String prompt = "请对以下文章内容进行质量检测和安全性评估，返回一个JSON对象，包含三个字段：\n" +
                "1. \"score\": 质量评分（0-100分，分数越高表示质量越好）\n" +
                "2. \"isSafe\": 是否安全（true表示无敏感内容，false表示包含敏感/违规内容）\n" +
                "3. \"reason\": 简短的评估原因说明（50字以内）\n" +
                "评估标准：\n" +
                "- 检查是否包含敏感词、违禁词、政治敏感内容\n" +
                "- 检查是否包含广告、营销推广内容\n" +
                "- 检查内容是否为乱码、无意义文字或过短\n" +
                "- 检查是否存在明显的语法错误或逻辑混乱\n" +
                "注意：只返回JSON字符串，不要包含任何Markdown标记或额外解释。\n" +
                "文章内容：" + content;

        // 4. 构造请求体：按照通义千问 API 规范组装数据
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        input.put("messages", new Object[]{
            Map.of("role", "user", "content", prompt)
        });
        body.put("model", "qwen-turbo"); // 使用性价比高的 Turbo 模型
        body.put("input", input);
        body.put("parameters", Map.of("result_format", "message"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 5. 发送 POST 请求并获取响应
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            
            // 6. 解析返回结果：提取 AI 生成的具体内容
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject jsonResult = JSON.parseObject(response.getBody());
                return jsonResult.getJSONObject("output")
                                 .getJSONArray("choices")
                                 .getJSONObject(0)
                                 .getJSONObject("message")
                                 .getString("content");
            }
        } catch (Exception e) {
            log.error("AI 内容质量检测失败", e);
        }
        return null;
    }

    /**
     * AI生成文章摘要
     * @param content 文章内容
     * @return AI生成的文章摘要
     */
    public String generateSummary(String content) {
        // 1. 准备请求地址（通义千问 DashScope API）
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 2. 设置请求头：指定内容类型为 JSON，并携带认证 Token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 3. 构造提示词 (Prompt)：要求AI生成文章摘要
        String prompt = "请为以下文章生成一个简洁的摘要（100字以内），要求：\n" +
                "1. 摘要应包含文章的核心观点和主要内容\n" +
                "2. 保持原文的客观性和准确性\n" +
                "3. 语言简洁流畅，易于理解\n" +
                "4. 不要添加任何额外解释或分析\n" +
                "注意：只返回摘要文本，不要包含任何Markdown标记或额外内容。\n" +
                "文章内容：" + content;

        // 4. 构造请求体：按照通义千问 API 规范组装数据
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        input.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        body.put("model", "qwen-turbo"); // 使用性价比高的 Turbo 模型
        body.put("input", input);
        body.put("parameters", Map.of("result_format", "message"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 5. 发送 POST 请求并获取响应
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            // 6. 解析返回结果：提取 AI 生成的摘要内容
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject jsonResult = JSON.parseObject(response.getBody());
                return jsonResult.getJSONObject("output")
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");
            }
        } catch (Exception e) {
            log.error("AI 生成摘要失败", e);
        }
        return null;
    }

    /**
     * AI文章问答 - 基于文章内容回答用户问题（支持多轮对话上下文）
     * @param question        用户当前问题
     * @param articleContext  文章上下文快照（标题+摘要）
     * @param articleContent  文章完整内容
     * @param historyContext  对话历史文本（可为null，表示第一轮对话）
     * @return AI生成的回答文本
     */
    public String generateAnswer(String question, String articleContext,
                                  String articleContent, String historyContext) {
        // 1. 准备请求地址（通义千问 DashScope API）
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 2. 设置请求头：指定内容类型为 JSON，并携带认证 Token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 3. 构造提示词：结合文章内容、上下文和历史对话
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("基于以下文章内容回答用户问题。\n\n");
        promptBuilder.append("文章信息：").append(articleContext).append("\n");
        promptBuilder.append("文章内容：").append(articleContent).append("\n\n");

        // 如果有历史对话，追加到提示词中（多轮对话上下文）
        if (historyContext != null && !historyContext.isEmpty()) {
            promptBuilder.append("对话历史：\n");
            promptBuilder.append(historyContext).append("\n");
        }

        promptBuilder.append("当前问题：").append(question).append("\n");
        promptBuilder.append("请基于文章内容准确回答。如果文章中没有相关信息，请如实告知。");

        // 4. 构造请求体：按照通义千问 API 规范组装数据
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> input = new HashMap<>();
        input.put("messages", new Object[]{
                Map.of("role", "user", "content", promptBuilder.toString())
        });
        body.put("model", "qwen-turbo"); // 使用性价比高的 Turbo 模型
        body.put("input", input);
        body.put("parameters", Map.of("result_format", "message"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 5. 发送 POST 请求并获取响应
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            // 6. 解析返回结果：提取 AI 生成的回答内容
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject jsonResult = JSON.parseObject(response.getBody());
                return jsonResult.getJSONObject("output")
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");
            }
        } catch (Exception e) {
            log.error("AI 问答生成失败", e);
        }
        return null;
    }

}

package com.campus.secondhand.util;

import com.campus.secondhand.config.DeepSeekProperties;
import com.campus.secondhand.vo.ImageClassifyVo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/**
 * 基于 DeepSeek Flash（OpenAI 兼容 Chat Completions API）的商品图像识别辅助分类器
 * 默认模型：deepseek-flash；未配置 API Key 或网络异常时自动降级至本地兜底，支持手动改选
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekImageClassifier {

    public static final Map<Integer, String> CAMPUS_CATEGORIES = Map.of(
            1, "数码科技",
            2, "教材书籍",
            3, "生活用品",
            4, "运动健身",
            5, "毕业闲置",
            6, "校园公告"
    );

    private static final String SYSTEM_PROMPT = """
            你是校园二手交易平台的商品图像识别助手。请根据用户上传的商品图片识别物品类别与成色，并严格返回合法的 JSON 对象，不要输出多余说明文字。
            """;

    private static final String CLASSIFY_PROMPT = """
            请根据上传的商品图片，将其准确归类到以下 6 个校园分类之一：
            1: 数码科技（手机、电脑、平板、耳机、键盘、充电宝、显示器、相机等电子设备）
            2: 教材书籍（教材、考研资料、课本、笔记本、文学书、工具书等）
            3: 生活用品（台灯、电风扇、收纳箱、水杯、宿舍神器、衣物鞋包、美妆日化等）
            4: 运动健身（篮球、羽毛球拍、哑铃、滑板、自行车、电动车、瑜伽垫、运动鞋等）
            5: 毕业闲置（毕业打包出售、宿舍清仓组合、大件杂物、毕业装饰等）
            6: 校园公告（海报、招领启事、课程/社团通知等非实物商品图片）

            请严格以 JSON 格式输出，包含以下字段：
            - idleLabel: 整数(1-6)
            - suggestedTitle: 简短中文商品标题（8-18字）
            - suggestedDescription: 一段自然真实的校园二手商品详细描述（50-120字），结合图片中可见的物品外观、成色细节与适用场景，语气像在校学生转卖闲置，末尾附一句支持校内当面验货自提的说明，不要编造图片中看不到的具体购买日期或原价
            - suggestedCondition: 成色，仅从 ["全新","99新","95新","9成新","8成新及以下"] 中选一项
            - confidence: 0到1之间的小数
            - reason: 一句简短中文识别理由

            JSON 输出示例：
            {
              "idleLabel": 1,
              "suggestedTitle": "九五新无线蓝牙机械键盘",
              "suggestedDescription": "闲置自用无线蓝牙机械键盘，外观干净整洁，键帽无明显打油和磨损，日常码字或宿舍办公都很顺手。因近期换新忍痛转出，支持校内当面验货自提，有兴趣的同学欢迎私聊议价。",
              "suggestedCondition": "95新",
              "confidence": 0.94,
              "reason": "图片主体为机械键盘，外观整洁无明显磨损"
            }
            """;

    private final DeepSeekProperties deepSeekProperties;
    private final ObjectMapper objectMapper;

    /**
     * 通过图片公网 URL（阿里云 OSS）调用 DeepSeek Flash 识别分类
     */
    public ImageClassifyVo classifyByImageUrl(String imageUrl, String hintText) {
        if (!deepSeekProperties.isConfigured()) {
            log.info("未配置 DeepSeek API Key，已降级为本地辅助分类");
            return fallbackClassify(imageUrl, hintText, "未配置 DeepSeek API Key，已启用本地智能推荐（可手动修改）");
        }
        try {
            DownloadedImage downloaded = downloadImage(imageUrl);
            return classifyBytes(downloaded.bytes(), downloaded.mimeType(), hintText);
        } catch (Exception e) {
            log.warn("调用 DeepSeek Flash 图像识别失败，自动降级为本地推荐: {}", e.getMessage());
            return fallbackClassify(imageUrl, hintText, "DeepSeek 识别暂不可用（" + e.getMessage() + "），已自动回退，可手动选择分类");
        }
    }

    /**
     * 通过图片字节流直接调用 DeepSeek Flash 识别分类
     */
    public ImageClassifyVo classifyBytes(byte[] imageBytes, String mimeType, String hintText) {
        if (!deepSeekProperties.isConfigured()) {
            return fallbackClassify("", hintText, "未配置 DeepSeek API Key，已启用本地智能推荐（可手动修改）");
        }
        try {
            DownloadedImage prepared = compressImageIfNeeded(imageBytes, StringUtils.hasText(mimeType) ? mimeType : "image/jpeg");
            String base64 = Base64.getEncoder().encodeToString(prepared.bytes());
            String dataUrl = "data:" + prepared.mimeType() + ";base64," + base64;

            String prompt = CLASSIFY_PROMPT;
            if (StringUtils.hasText(hintText)) {
                prompt += "\n补充标题/关键词参考：" + hintText;
            }

            List<Map<String, Object>> userContent = List.of(
                    Map.of(
                            "type", "image_url",
                            "image_url", Map.of("url", dataUrl)
                    ),
                    Map.of(
                            "type", "text",
                            "text", prompt
                    )
            );

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", deepSeekProperties.getModel());
            // DeepSeek Flash 默认开启高强度思考模式，max_tokens 会同时计入 reasoning_tokens；
            // 商品分类属于快速结构化识别场景，显式关闭思考模式可将耗时从 10s+/截断降至 ~1s 并避免 JSON 被截断
            payload.put("thinking", Map.of("type", "disabled"));
            payload.put("messages", List.of(
                    Map.of("role", "system", "content", SYSTEM_PROMPT.trim()),
                    Map.of("role", "user", "content", userContent)
            ));
            payload.put("response_format", Map.of("type", "json_object"));
            payload.put("temperature", 0.2);
            payload.put("max_tokens", 1024);

            String url = deepSeekProperties.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
            String apiKey = deepSeekProperties.resolveApiKey();
            String requestJson = objectMapper.writeValueAsString(payload);

            log.debug("调用 DeepSeek Flash 图像识别: url={}, model={}, key={}, imgBytes={}",
                    url, deepSeekProperties.getModel(), maskApiKey(apiKey), prepared.bytes().length);

            HttpResponse<String> response = sendWithRetry(url, apiKey, requestJson);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("DeepSeek Chat Completions API 返回非 2xx 状态: status={}, key={}, body={}",
                        response.statusCode(), maskApiKey(apiKey), response.body());
                return fallbackClassify("", hintText, "DeepSeek 接口返回状态 " + response.statusCode() + "，已回退本地推荐");
            }

            String outputText = extractOutputText(response.body());
            if (!StringUtils.hasText(outputText)) {
                log.warn("DeepSeek 返回空 content，原始响应: {}", response.body());
                return fallbackClassify("", hintText, "DeepSeek 未返回可解析文本，已回退本地推荐");
            }
            try {
                return parseResultJson(outputText);
            } catch (Exception parseEx) {
                log.warn("DeepSeek 返回 JSON 解析失败，outputText={}, err={}", outputText, parseEx.getMessage());
                return fallbackClassify("", hintText, "DeepSeek 识别结果格式异常，已回退本地推荐（可手动选择）");
            }
        } catch (Exception e) {
            log.warn("DeepSeek Flash 图像识别网络/调用异常，已降级: {} - {}",
                    e.getClass().getSimpleName(), e.getMessage(), e);
            return fallbackClassify("", hintText, "DeepSeek 网络请求异常（" + e.getClass().getSimpleName() + "），已回退本地推荐（可手动选择）");
        }
    }

    /**
     * 发送 DeepSeek HTTP 请求，遇到对端瞬断（EOFException / header parser received no bytes）自动重建连接重试一次
     */
    private HttpResponse<String> sendWithRetry(String url, String apiKey, String requestJson) throws Exception {
        IOException lastIo = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                HttpClient httpClient = buildHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(deepSeekProperties.getTimeoutSeconds()))
                        .header("Content-Type", "application/json; charset=UTF-8")
                        .header("Accept", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                        .build();
                return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            } catch (IOException ioe) {
                lastIo = ioe;
                if (attempt < 2) {
                    log.warn("DeepSeek 第 {} 次请求发生连接异常（{}），300ms 后自动重试...", attempt, ioe.getMessage());
                    Thread.sleep(300);
                }
            }
        }
        throw lastIo;
    }

    /**
     * 对大于 300KB 的图片进行等比缩放与 JPEG 压缩（最长边 <= 1024px），大幅降低 Base64 传输体积和断连概率
     */
    private DownloadedImage compressImageIfNeeded(byte[] rawBytes, String mimeType) {
        if (rawBytes == null || rawBytes.length <= 300 * 1024) {
            return new DownloadedImage(rawBytes, mimeType);
        }
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(rawBytes));
            if (src == null) {
                return new DownloadedImage(rawBytes, mimeType);
            }
            int maxDim = 1024;
            int w = src.getWidth();
            int h = src.getHeight();
            double scale = Math.min(1.0, (double) maxDim / Math.max(w, h));
            int targetW = Math.max(1, (int) Math.round(w * scale));
            int targetH = Math.max(1, (int) Math.round(h * scale));

            BufferedImage rgb = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = rgb.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, targetW, targetH);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, targetW, targetH, null);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
            if (writers.hasNext()) {
                ImageWriter writer = writers.next();
                try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
                    writer.setOutput(ios);
                    ImageWriteParam param = writer.getDefaultWriteParam();
                    if (param.canWriteCompressed()) {
                        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                        param.setCompressionQuality(0.82f);
                    }
                    writer.write(null, new IIOImage(rgb, null, null), param);
                } finally {
                    writer.dispose();
                }
            } else {
                ImageIO.write(rgb, "jpeg", baos);
            }

            byte[] compressed = baos.toByteArray();
            if (compressed.length > 0 && compressed.length < rawBytes.length) {
                log.debug("已压缩待识别图片: {} bytes -> {} bytes ({}x{})", rawBytes.length, compressed.length, targetW, targetH);
                return new DownloadedImage(compressed, "image/jpeg");
            }
        } catch (Exception ex) {
            log.debug("图片压缩跳过，将使用原图: {}", ex.getMessage());
        }
        return new DownloadedImage(rawBytes, mimeType);
    }

    private String maskApiKey(String key) {
        if (!StringUtils.hasText(key) || key.length() <= 10) {
            return "***";
        }
        return key.substring(0, 6) + "..." + key.substring(key.length() - 4);
    }

    /**
     * 解析 OpenAI 兼容 Chat Completions 响应中的模型输出文本
     */
    public String extractOutputText(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.path("choices");
        if (choices.isArray() && !choices.isEmpty()) {
            JsonNode content = choices.get(0).path("message").path("content");
            if (content.isTextual()) {
                return content.asText("").trim();
            }
            if (content.isArray()) {
                StringBuilder sb = new StringBuilder();
                for (JsonNode part : content) {
                    if ("text".equals(part.path("type").asText()) && part.has("text")) {
                        sb.append(part.path("text").asText(""));
                    }
                }
                if (!sb.isEmpty()) {
                    return sb.toString().trim();
                }
            }
        }
        return null;
    }

    public ImageClassifyVo parseResultJson(String rawText) throws Exception {
        String cleanJson = rawText.trim();
        if (cleanJson.startsWith("```")) {
            cleanJson = cleanJson.replaceFirst("^```(?:json)?\\s*", "").replaceFirst("\\s*```$", "").trim();
        }
        int firstBrace = cleanJson.indexOf('{');
        int lastBrace = cleanJson.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleanJson = cleanJson.substring(firstBrace, lastBrace + 1);
        }
        JsonNode node = objectMapper.readTree(cleanJson);
        int label = node.path("idleLabel").asInt(3);
        if (!CAMPUS_CATEGORIES.containsKey(label)) {
            label = 3;
        }
        String condition = node.path("suggestedCondition").asText("9成新");
        if (!List.of("全新", "99新", "95新", "9成新", "8成新及以下").contains(condition)) {
            condition = "9成新";
        }
        double confidence = Math.max(0.0, Math.min(1.0, node.path("confidence").asDouble(0.85)));
        String categoryName = CAMPUS_CATEGORIES.get(label);
        String suggestedTitle = node.path("suggestedTitle").asText("校园闲置好物");
        String reason = node.path("reason").asText("图像智能识别推荐");
        String suggestedDescription = node.path("suggestedDescription").asText("").trim();
        if (!StringUtils.hasText(suggestedDescription)) {
            suggestedDescription = buildDefaultDescription(categoryName, suggestedTitle, condition, reason);
        }
        return ImageClassifyVo.builder()
                .idleLabel(label)
                .categoryName(categoryName)
                .suggestedTitle(suggestedTitle)
                .suggestedDescription(suggestedDescription)
                .suggestedCondition(condition)
                .confidence(confidence)
                .reason(reason)
                .source("deepseek")
                .build();
    }

    private DownloadedImage downloadImage(String imageUrl) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(imageUrl))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        HttpResponse<byte[]> resp = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
        if (resp.statusCode() != 200 || resp.body() == null || resp.body().length == 0) {
            throw new IllegalStateException("无法下载 OSS 图片，HTTP " + resp.statusCode());
        }
        String contentType = resp.headers().firstValue("Content-Type").orElse("");
        String mimeType = resolveMimeType(contentType, imageUrl);
        return new DownloadedImage(resp.body(), mimeType);
    }

    private HttpClient buildHttpClient() {
        HttpClient.Builder builder = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10));
        if (StringUtils.hasText(deepSeekProperties.getProxyHost()) && deepSeekProperties.getProxyPort() > 0) {
            builder.proxy(ProxySelector.of(
                    new InetSocketAddress(deepSeekProperties.getProxyHost().trim(), deepSeekProperties.getProxyPort())));
        }
        return builder.build();
    }

    private String resolveMimeType(String contentTypeHeader, String url) {
        if (StringUtils.hasText(contentTypeHeader)) {
            String ct = contentTypeHeader.split(";")[0].trim().toLowerCase();
            if (List.of("image/jpeg", "image/png", "image/gif", "image/webp").contains(ct)) {
                return ct;
            }
        }
        String cleanUrl = url == null ? "" : url.split("\\?")[0].toLowerCase();
        if (cleanUrl.endsWith(".png")) return "image/png";
        if (cleanUrl.endsWith(".gif")) return "image/gif";
        if (cleanUrl.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    /**
     * 本地关键词语义兜底分类（识别失败或未配置 Key 时保障用户发布流程顺畅）
     */
    private ImageClassifyVo fallbackClassify(String imageUrl, String hintText, String fallbackReason) {
        String text = ((hintText == null ? "" : hintText) + " " + (imageUrl == null ? "" : imageUrl)).toLowerCase();
        int label = 3;
        String suggestedTitle = StringUtils.hasText(hintText) ? hintText : "校园闲置好物";

        if (matchesAny(text, "公告", "寻物", "招领", "通知", "拼车", "求购")) {
            label = 6;
        } else if (matchesAny(text, "毕业", "打包", "清仓", "离校", "搬家", "带不走")) {
            label = 5;
        } else if (matchesAny(text, "手机", "电脑", "平板", "ipad", "iphone", "耳机", "键盘", "鼠标", "充电宝", "显示器", "相机", "蓝牙", "路由器", "数码")) {
            label = 1;
        } else if (matchesAny(text, "教材", "考研", "英语", "高数", "课本", "笔记", "习题", "真题", "词典", "小说", "图书", "二手书", "书籍", "书本", "book")) {
            label = 2;
        } else if (matchesAny(text, "篮球", "羽毛球", "球拍", "哑铃", "滑板", "自行车", "电动车", "单车", "跑步", "瑜伽", "运动", "健身")) {
            label = 4;
        }

        String categoryName = CAMPUS_CATEGORIES.get(label);
        return ImageClassifyVo.builder()
                .idleLabel(label)
                .categoryName(categoryName)
                .suggestedTitle(suggestedTitle)
                .suggestedDescription(buildDefaultDescription(categoryName, suggestedTitle, "9成新", ""))
                .suggestedCondition("9成新")
                .confidence(0.60)
                .reason(fallbackReason)
                .source("fallback")
                .build();
    }

    private String buildDefaultDescription(String categoryName, String title, String condition, String reason) {
        if ("校园公告".equals(categoryName)) {
            return "校园信息发布：" + title + "。具体详情欢迎私信沟通联系，谢谢同学们转发支持！";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("校内闲置转出「").append(title).append("」，成色约").append(condition).append("，");
        if (StringUtils.hasText(reason) && !reason.contains("回退") && !reason.contains("未配置")) {
            sb.append(reason).append("，");
        } else {
            sb.append("日常爱惜使用，整体状态良好，");
        }
        sb.append("支持校内当面验货自提，欢迎有需要的同学私聊沟通！");
        return sb.toString();
    }

    private boolean matchesAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private record DownloadedImage(byte[] bytes, String mimeType) {
    }
}

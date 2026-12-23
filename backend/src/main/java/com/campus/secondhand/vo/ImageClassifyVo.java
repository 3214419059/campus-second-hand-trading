package com.campus.secondhand.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图像识别辅助分类结果 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageClassifyVo {

    /**
     * 推荐分类标签 ID（1数码科技、2教材书籍、3生活用品、4运动健身、5毕业闲置、6校园公告）
     */
    private Integer idleLabel;

    /**
     * 推荐分类名称
     */
    private String categoryName;

    /**
     * AI 建议的商品标题（便于毕业生批量发布快速填表）
     */
    private String suggestedTitle;

    /**
     * AI 帮写的商品详细描述（贴合校园二手交易场景，可直接填入或微调）
     */
    private String suggestedDescription;

    /**
     * AI 建议的商品成色（全新/99新/95新/9成新/8成新及以下）
     */
    private String suggestedCondition;

    /**
     * 识别置信度（0.0 ~ 1.0）
     */
    private Double confidence;

    /**
     * 识别依据说明
     */
    private String reason;

    /**
     * 识别来源（deepseek / fallback）
     */
    private String source;
}

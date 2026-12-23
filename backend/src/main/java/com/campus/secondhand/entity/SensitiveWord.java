package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 敏感词实体 sh_sensitive_word
 */
@Data
public class SensitiveWord implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String word;

    private String category;

    private Byte enabled;

    private Date createTime;
}

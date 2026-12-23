package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 浏览历史实体 sh_browse_history
 */
@Data
public class BrowseHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long idleId;

    private Date viewTime;

    private IdleItem idleItem;
}

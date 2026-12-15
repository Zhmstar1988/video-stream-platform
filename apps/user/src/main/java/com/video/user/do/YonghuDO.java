package com.video.user.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户 DO - 原始表名: yonghu (来自 legacy db.sql)
 */
@Data
@TableName("yonghu")
public class YonghuDO implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("addtime")
    private LocalDateTime addtime;

    @TableField("zhanghao")
    private String zhanghao;

    @TableField("mima")
    private String mima;

    @TableField("xingming")
    private String xingming;

    @TableField("xingbie")
    private String xingbie;

    @TableField("shouji")
    private String shouji;

    @TableField("youxiang")
    private String youxiang;

    @TableField("shenfenzheng")
    private String shenfenzheng;

    @TableField("level")
    private Integer level;

    @TableField("points")
    private Integer points;

    @TableField("avatar_url")
    private String avatarUrl;

    @TableField("status")
    private String status;
}

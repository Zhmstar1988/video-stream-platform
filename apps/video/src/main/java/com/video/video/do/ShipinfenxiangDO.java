package com.video.video.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 视频分享 DO
 * 原始表名: shipinfenxiang (来自 legacy db.sql)
 * Boot 3 MyBatis-Plus: com.baomidou.mybatisplus.annotation.TableName
 */
@Data
@TableName("shipinfenxiang")
public class ShipinfenxiangDO implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("addtime")
    private LocalDateTime addtime;

    @TableField("shipinmingcheng")
    private String shipinmingcheng;

    @TableField("leixing")
    private String leixing;

    @TableField("shipinjianjie")
    private String shipinjianjie;

    @TableField("shipinneirong")
    private String shipinneirong;

    @TableField("bofangshizhang")
    private String bofangshizhang;

    @TableField("zaixianshipin")
    private String zaixianshipin;

    @TableField("faburiqi")
    private LocalDate faburiqi;

    @TableField("fengmian")
    private String fengmian;

    @TableField("zhanghao")
    private String zhanghao;

    @TableField("xingming")
    private String xingming;

    @TableField("sfsh")
    private String sfsh;

    @TableField("shhf")
    private String shhf;

    @TableField("thumbsupnum")
    private Integer thumbsupnum;

    @TableField("crazilynum")
    private Integer crazilynum;

    @TableField("clicktime")
    private LocalDateTime clicktime;

    @TableField("clicknum")
    private Integer clicknum;

    @TableField("status")
    private String status;

    @TableField("video_url")
    private String videoUrl;

    @TableField("tags")
    private String tags;
}

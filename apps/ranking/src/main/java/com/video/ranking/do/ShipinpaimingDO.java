package com.video.ranking.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("shipinpaiming")
public class ShipinpaimingDO implements Serializable {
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
    @TableField("bofangliang")
    private Integer bofangliang;
    @TableField("bofangshizhang")
    private String bofangshizhang;
    @TableField("zaixianshipin")
    private String zaixianshipin;
    @TableField("fabuzhe")
    private String fabuzhe;
    @TableField("faburiqi")
    private LocalDate faburiqi;
    @TableField("fengmian")
    private String fengmian;
    @TableField("thumbsupnum")
    private Integer thumbsupnum;
    @TableField("crazilynum")
    private Integer crazilynum;
    @TableField("rank_score")
    private BigDecimal rankScore;
    @TableField("rank_time")
    private LocalDateTime rankTime;
}

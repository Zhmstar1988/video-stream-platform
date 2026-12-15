package com.video.catalog.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("shipinleixing")
public class ShipinleixingDO implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("addtime")
    private LocalDateTime addtime;

    @TableField("leixing")
    private String leixing;

    @TableField("description")
    private String description;

    @TableField("sort_order")
    private Integer sortOrder;
}

package com.video.content.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("pingtaigonggao")
public class PingtaigonggaoDO implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("addtime")
    private LocalDateTime addtime;
    @TableField("biaoti")
    private String biaoti;
    @TableField("neirong")
    private String neirong;
    @TableField("faburen")
    private String faburen;
    @TableField("faburiqi")
    private LocalDate faburiqi;
    @TableField("tupian")
    private String tupian;
    @TableField("status")
    private String status;
    @TableField("view_count")
    private Integer viewCount;
}

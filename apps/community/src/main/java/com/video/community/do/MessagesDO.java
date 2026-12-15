package com.video.community.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("messages")
public class MessagesDO implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("addtime")
    private LocalDateTime addtime;
    @TableField("userid")
    private Long userid;
    @TableField("username")
    private String username;
    @TableField("content")
    private String content;
    @TableField("reply")
    private String reply;
    @TableField("reply_time")
    private LocalDateTime replyTime;
}

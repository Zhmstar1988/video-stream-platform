package com.video.community.do;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("forum")
public class ForumDO implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("addtime")
    private LocalDateTime addtime;
    @TableField("title")
    private String title;
    @TableField("content")
    private String content;
    @TableField("parentid")
    private Long parentid;
    @TableField("userid")
    private Long userid;
    @TableField("username")
    private String username;
    @TableField("isdone")
    private String isdone;
    @TableField("view_count")
    private Integer viewCount;
    @TableField("reply_count")
    private Integer replyCount;
    @TableField("last_reply_time")
    private LocalDateTime lastReplyTime;
}

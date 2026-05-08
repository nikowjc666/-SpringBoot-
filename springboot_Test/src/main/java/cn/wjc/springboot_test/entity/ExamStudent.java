package cn.wjc.springboot_test.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * <p>
 * 考试学生关联表
 * </p>
 *
 * @author wjc
 * @since 2026-02-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("exam_student")
@ApiModel(value="ExamStudent对象", description="考试学生关联表")
public class ExamStudent implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "考试ID")
    @TableField("exam_id")
    private Integer examId;

    @ApiModelProperty(value = "学生ID")
    @TableField("student_id")
    private Integer studentId;

    @ApiModelProperty(value = "分配人ID（老师）")
    @TableField("assigned_by")
    private Integer assignedBy;

    @ApiModelProperty(value = "分配时间")
    @TableField("assigned_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime assignedTime;

    @ApiModelProperty(value = "是否允许参加 1允许 0禁止")
    @TableField("is_allowed")
    private Boolean isAllowed;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}


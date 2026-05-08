package cn.wjc.springboot_test.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * <p>
 * 考试表
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="Exam对象", description="考试表")
public class Exam implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "考试标题")
    private String title;

    @ApiModelProperty(value = "考试描述")
    private String description;

    @ApiModelProperty(value = "创建者ID")
    @TableField("creator_id")
    private Integer creatorId;

    @ApiModelProperty(value = "总分")
    @TableField("total_score")
    private Integer totalScore;

    @ApiModelProperty(value = "及格分")
    @TableField("pass_score")
    private Integer passScore;

    @ApiModelProperty(value = "考试时长(分钟)")
    @TableField("time_limit")
    private Integer timeLimit;

    @ApiModelProperty(value = "开始时间")
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "状态 DRAFT草稿 PUBLISHED已发布 ENDED已结束")
    private String status;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

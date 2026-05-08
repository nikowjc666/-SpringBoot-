package cn.wjc.springboot_test.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * <p>
 * 考试记录表
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ExamRecord对象", description="考试记录表")
public class  ExamRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "考试ID")
    @TableField("exam_id")
    private Integer examId;

    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Integer userId;

    @ApiModelProperty(value = "开始时间")
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ApiModelProperty(value = "总分")
    @TableField("total_score")
    private BigDecimal totalScore;

    @ApiModelProperty(value = "状态 IN_PROGRESS进行中 SUBMITTED已提交 TIMEOUT超时")
    private String status;

    @ApiModelProperty(value = "作弊次数")
    @TableField("cheating_count")
    private Integer cheatingCount;

    @ApiModelProperty(value = "作弊记录JSON")
    @TableField("cheating_records")
    private String cheatingRecords;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}


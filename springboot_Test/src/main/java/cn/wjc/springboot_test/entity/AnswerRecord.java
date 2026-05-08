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
 * 答题记录表
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="AnswerRecord对象", description="答题记录表")
public class AnswerRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "考试记录ID")
    @TableField("exam_record_id")
    private Integer examRecordId;

    @ApiModelProperty(value = "题目ID")
    @TableField("question_id")
    private Integer questionId;

    @ApiModelProperty(value = "用户答案")
    @TableField("user_answer")
    private String userAnswer;

    @ApiModelProperty(value = "得分")
    private BigDecimal score;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}


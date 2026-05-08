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
 * 题目表
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="Question对象", description="题目表")
public class Question implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty(value = "考试ID，为null表示题库题目")
    @TableField("exam_id")
    private Integer examId;

    @ApiModelProperty(value = "题目类型 SINGLE_CHOICE单选 MULTIPLE_CHOICE多选 TRUE_FALSE判断 FILL_BLANK填空 SHORT_ANSWER简答")
    private String type;

    @ApiModelProperty(value = "题目内容")
    private String content;

    @ApiModelProperty(value = "选择题选项(JSON格式)")
    private String options;

    @ApiModelProperty(value = "参考答案")
    private String answer;

    @ApiModelProperty(value = "分值")
    private BigDecimal score;

    @ApiModelProperty(value = "题目顺序")
    @TableField("order_num")
    private Integer orderNum;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
package com.hotel.room.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退房结算预览：按夜拆分平日价与节假日价
 */
@Data
public class CheckOutPreviewVO {

    /** 居住天数（= 计费夜数，不足一天按一天） */
    private Integer days;

    /** 节假日夜间数 */
    private Integer holidayNights;

    /** 平日夜间数 */
    private Integer normalNights;

    /** 平日单价（入住时快照） */
    private BigDecimal normalPrice;

    /** 节假日单价（入住时快照；未设置时同平日价） */
    private BigDecimal holidayPrice;

    /** 结算总金额 */
    private BigDecimal totalAmount;
}

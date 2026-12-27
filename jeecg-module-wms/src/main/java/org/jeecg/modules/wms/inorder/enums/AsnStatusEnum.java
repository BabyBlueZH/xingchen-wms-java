package org.jeecg.modules.wms.inorder.enums;

import lombok.Getter;

/**
 * 入库单状态枚举与状态机规则（对应字典 asn_status）
 * @author BabyBlueZH
 */
@Getter
public enum AsnStatusEnum {
    INITIAL("INITIAL", "初始"),
    SUBMITTED("SUBMITTED", "提交审核"),
    APPROVED("APPROVED", "审核通过"),
    REJECTED("REJECTED", "审核失败"),
    RECEIVING("RECEIVING", "收货中"),
    RECEIVED("RECEIVED", "收货完成"),
    PUTAWAYING("PUTAWAYING", "上架中"),
    PUTAWAYED("PUTAWAYED", "上架完成"),
    CLOSED("CLOSED", "已关闭"),
    CANCELED("CANCELED", "已作废");

    private final String code;
    private final String desc;

    AsnStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /** 仅「初始」或「审核失败」状态允许编辑、删除、提交审核 */
    public static boolean canEditOrDelete(String status) {
        return INITIAL.code.equals(status) || REJECTED.code.equals(status);
    }

    /** 仅「提交审核」状态允许执行审核操作 */
    public static boolean canAudit(String status) {
        return SUBMITTED.code.equals(status);
    }

    /** 审核结果只能是「审核通过」或「审核失败」 */
    public static boolean isValidAuditResult(String targetStatus) {
        return APPROVED.code.equals(targetStatus) || REJECTED.code.equals(targetStatus);
    }


}

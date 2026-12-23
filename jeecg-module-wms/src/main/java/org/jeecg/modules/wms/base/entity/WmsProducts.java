package org.jeecg.modules.wms.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 商品主数据实体（对应 MySQL 表 wms_products，通过 owner_id 实现多货主数据隔离）
 */
@Data
@TableName("wms_products")
public class WmsProducts implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String sysOrgCode;
    private String productName;
    private String ownerId;
    private String productCode;
    private String productBarcode;
    private Double width;
    private Double length;
    private Double height;
    private Double volume;
    private Double grossWeight;
    private Double netWeight;
    private String categoryId;
    private String packagingSpec;
    private Integer shelfLife;
    private String unit;
    private Integer isExpiryControlled;
    private String status;
    private String productSpec;
    private String productBrand;
    private Integer tenantId;
}

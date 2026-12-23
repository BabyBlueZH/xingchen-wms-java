package org.jeecg.modules.wms.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 仓库档案实体（对应 MySQL 表 wms_warehouses）
 */
@Data
@TableName("wms_warehouses")
public class WmsWarehouses implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String sysOrgCode;
    private String warehouseCode;
    private String warehouseName;
    private String warehouseAttr;
    private String status;
    private Integer tenantId;
}

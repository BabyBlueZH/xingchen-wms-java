package org.jeecg.modules.wms.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 库位档案实体（对应 MySQL 表 wms_storage_locations）
 * 包含巷道(locationAisle)、排(locationLine)、列(locationRank)、层(locationLayer)，为后续 D6 S型拣货路径打基础
 */
@Data
@TableName("wms_storage_locations")
public class WmsStorageLocations implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String sysOrgCode;
    private String locationCode;
    private String locationCategory;
    private String locationType;
    private String status;
    private String zoneId;
    private String locationAisle;
    private String locationLine;
    private String locationRank;
    private String locationLayer;
    private Double locationLength;
    private Double locationWidth;
    private Double locationCapacity;
    private Double loadCapacity;
    private String isSellable;
    private String warehouseId;
    private Integer tenantId;
}

package org.jeecg.modules.wms.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 货主档案实体（对应 MySQL 表 wms_cargo_owners）
 */
@Data
@TableName("wms_cargo_owners")
public class WmsCargoOwners implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String sysOrgCode;
    private String ownerCode;
    private String ownerName;
    private String country;
    private String city;
    private String address;
    private String contactPerson;
    private String contactPhone;
    private String phone;
    private String email;
    private String status;
    private String remarks;
    private Integer tenantId;
}

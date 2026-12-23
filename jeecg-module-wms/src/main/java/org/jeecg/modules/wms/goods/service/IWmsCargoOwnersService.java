package org.jeecg.modules.wms.goods.service;

import java.util.Map;
import org.jeecg.modules.wms.goods.entity.WmsCargoOwners;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 货主表
 * @Author: jeecg-boot
 * @Date:   2026-12-23
 * @Version: V1.0
 */
public interface IWmsCargoOwnersService extends IService<WmsCargoOwners> {
    /**
     *
     * 货主添加
     */
    public void add(WmsCargoOwners wmsCargoOwners);

    /**
     *
     * 生成货主编码
     */
    public String generateOwnerCode();

    /**
     * 货主与基础资料聚合统计（支持按 ownerId 过滤商品数）
     */
    Map<String, Object> getOwnerStats(String ownerId);

}

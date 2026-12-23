package org.jeecg.modules.wms.base.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.base.entity.WmsCargoOwners;
import org.jeecg.modules.wms.base.entity.WmsProducts;
import org.jeecg.modules.wms.base.entity.WmsStorageLocations;
import org.jeecg.modules.wms.base.entity.WmsWarehouses;

import java.util.Map;

/**
 * WMS 基础资料业务接口：货主、商品（多货主隔离）、仓库、库位
 */
public interface IWmsBaseService {

    Map<String, Object> getOwnerStats(String ownerId);

    IPage<WmsCargoOwners> listOwners(Integer pageNo, Integer pageSize, String ownerName);

    IPage<WmsProducts> listProducts(Integer pageNo, Integer pageSize, String ownerId, String productName);

    IPage<WmsWarehouses> listWarehouses(Integer pageNo, Integer pageSize, String warehouseCode, String warehouseName);

    void addWarehouse(WmsWarehouses warehouse);

    void editWarehouse(WmsWarehouses warehouse);

    void deleteWarehouse(String id);

    IPage<WmsStorageLocations> listLocations(Integer pageNo, Integer pageSize, String warehouseId, String locationCode, String locationAisle);

    void addLocation(WmsStorageLocations location);

    void editLocation(WmsStorageLocations location);

    void deleteLocation(String id);
}

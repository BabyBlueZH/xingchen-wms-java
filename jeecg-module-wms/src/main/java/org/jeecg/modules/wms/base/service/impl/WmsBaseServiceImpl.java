package org.jeecg.modules.wms.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.wms.base.entity.WmsCargoOwners;
import org.jeecg.modules.wms.base.entity.WmsProducts;
import org.jeecg.modules.wms.base.entity.WmsStorageLocations;
import org.jeecg.modules.wms.base.entity.WmsWarehouses;
import org.jeecg.modules.wms.base.mapper.WmsCargoOwnersMapper;
import org.jeecg.modules.wms.base.mapper.WmsProductsMapper;
import org.jeecg.modules.wms.base.mapper.WmsStorageLocationsMapper;
import org.jeecg.modules.wms.base.mapper.WmsWarehousesMapper;
import org.jeecg.modules.wms.base.service.IWmsBaseService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * WMS 基础资料业务实现类
 * 负责业务规则校验（如编码防重、默认值填充）与多货主 owner_id 过滤隔离
 */
@Service
@RequiredArgsConstructor
public class WmsBaseServiceImpl implements IWmsBaseService {

    private final WmsCargoOwnersMapper cargoOwnersMapper;
    private final WmsProductsMapper productsMapper;
    private final WmsWarehousesMapper warehousesMapper;
    private final WmsStorageLocationsMapper storageLocationsMapper;

    @Override
    public Map<String, Object> getOwnerStats(String ownerId) {
        Map<String, Object> stats = new HashMap<>();
        long totalOwners = cargoOwnersMapper.selectCount(null);
        long activeOwners = cargoOwnersMapper.selectCount(
                new LambdaQueryWrapper<WmsCargoOwners>().eq(WmsCargoOwners::getStatus, "ACTIVE"));

        LambdaQueryWrapper<WmsProducts> prodWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(ownerId)) {
            prodWrapper.eq(WmsProducts::getOwnerId, ownerId);
        }
        long skuCount = productsMapper.selectCount(prodWrapper);

        stats.put("totalOwners", totalOwners);
        stats.put("activeOwners", activeOwners);
        stats.put("skuCount", skuCount);
        stats.put("warehouseCount", warehousesMapper.selectCount(null));
        stats.put("locationCount", storageLocationsMapper.selectCount(null));
        return stats;
    }

    @Override
    public IPage<WmsCargoOwners> listOwners(Integer pageNo, Integer pageSize, String ownerName) {
        LambdaQueryWrapper<WmsCargoOwners> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(ownerName), WmsCargoOwners::getOwnerName, ownerName)
                .orderByDesc(WmsCargoOwners::getCreateTime);
        return cargoOwnersMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public IPage<WmsProducts> listProducts(Integer pageNo, Integer pageSize, String ownerId, String productName) {
        LambdaQueryWrapper<WmsProducts> wrapper = new LambdaQueryWrapper<>();
        // 多货主数据隔离：传入 ownerId 时只返回该货主名下商品
        wrapper.eq(StringUtils.isNotBlank(ownerId), WmsProducts::getOwnerId, ownerId)
                .like(StringUtils.isNotBlank(productName), WmsProducts::getProductName, productName)
                .orderByDesc(WmsProducts::getCreateTime);
        return productsMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public IPage<WmsWarehouses> listWarehouses(Integer pageNo, Integer pageSize, String warehouseCode, String warehouseName) {
        LambdaQueryWrapper<WmsWarehouses> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(warehouseCode), WmsWarehouses::getWarehouseCode, warehouseCode)
                .like(StringUtils.isNotBlank(warehouseName), WmsWarehouses::getWarehouseName, warehouseName)
                .orderByDesc(WmsWarehouses::getCreateTime);
        return warehousesMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public void addWarehouse(WmsWarehouses warehouse) {
        if (StringUtils.isBlank(warehouse.getWarehouseCode()) || StringUtils.isBlank(warehouse.getWarehouseName())) {
            throw new IllegalArgumentException("仓库编码和仓库名称不能为空");
        }
        long exists = warehousesMapper.selectCount(
                new LambdaQueryWrapper<WmsWarehouses>().eq(WmsWarehouses::getWarehouseCode, warehouse.getWarehouseCode()));
        if (exists > 0) {
            throw new IllegalArgumentException("仓库编码已存在：" + warehouse.getWarehouseCode());
        }
        warehouse.setCreateTime(new Date());
        if (StringUtils.isBlank(warehouse.getWarehouseAttr())) {
            warehouse.setWarehouseAttr("NORMAL");
        }
        if (StringUtils.isBlank(warehouse.getStatus())) {
            warehouse.setStatus("ACTIVE");
        }
        warehousesMapper.insert(warehouse);
    }

    @Override
    public void editWarehouse(WmsWarehouses warehouse) {
        warehouse.setUpdateTime(new Date());
        warehousesMapper.updateById(warehouse);
    }

    @Override
    public void deleteWarehouse(String id) {
        warehousesMapper.deleteById(id);
    }

    @Override
    public IPage<WmsStorageLocations> listLocations(Integer pageNo, Integer pageSize, String warehouseId, String locationCode, String locationAisle) {
        LambdaQueryWrapper<WmsStorageLocations> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(warehouseId), WmsStorageLocations::getWarehouseId, warehouseId)
                .like(StringUtils.isNotBlank(locationCode), WmsStorageLocations::getLocationCode, locationCode)
                .eq(StringUtils.isNotBlank(locationAisle), WmsStorageLocations::getLocationAisle, locationAisle)
                .orderByAsc(WmsStorageLocations::getLocationCode);
        return storageLocationsMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
    }

    @Override
    public void addLocation(WmsStorageLocations location) {
        if (StringUtils.isBlank(location.getLocationCode()) || StringUtils.isBlank(location.getWarehouseId())) {
            throw new IllegalArgumentException("库位编码和所属仓库 ID 不能为空");
        }
        long exists = storageLocationsMapper.selectCount(
                new LambdaQueryWrapper<WmsStorageLocations>().eq(WmsStorageLocations::getLocationCode, location.getLocationCode()));
        if (exists > 0) {
            throw new IllegalArgumentException("库位编码已存在：" + location.getLocationCode());
        }
        location.setCreateTime(new Date());
        if (StringUtils.isBlank(location.getZoneId())) {
            location.setZoneId("DEFAULT_ZONE");
        }
        if (StringUtils.isBlank(location.getLocationCategory())) {
            location.setLocationCategory("NORMAL");
        }
        if (StringUtils.isBlank(location.getLocationType())) {
            location.setLocationType("STORAGE");
        }
        if (StringUtils.isBlank(location.getIsSellable())) {
            location.setIsSellable("Y");
        }
        if (StringUtils.isBlank(location.getStatus())) {
            location.setStatus("ACTIVE");
        }
        storageLocationsMapper.insert(location);
    }

    @Override
    public void editLocation(WmsStorageLocations location) {
        location.setUpdateTime(new Date());
        storageLocationsMapper.updateById(location);
    }

    @Override
    public void deleteLocation(String id) {
        storageLocationsMapper.deleteById(id);
    }
}

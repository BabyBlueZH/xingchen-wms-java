package org.jeecg.modules.wms.base.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.wms.base.entity.WmsCargoOwners;
import org.jeecg.modules.wms.base.entity.WmsProducts;
import org.jeecg.modules.wms.base.entity.WmsStorageLocations;
import org.jeecg.modules.wms.base.entity.WmsWarehouses;
import org.jeecg.modules.wms.base.service.IWmsBaseService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 基础资料管理控制器：货主、商品（多货主隔离）、仓库与库位 CRUD
 */
@RestController
@RequestMapping("/base")
@RequiredArgsConstructor
public class WmsBaseController {

    private final IWmsBaseService wmsBaseService;

    /**
     * 货主与基础资料统计接口
     */
    @GetMapping("/wmsCargoOwners/stats")
    public Result<Map<String, Object>> ownerStats(@RequestParam(required = false) String ownerId) {
        return Result.OK(wmsBaseService.getOwnerStats(ownerId));
    }

    /**
     * 货主分页查询
     */
    @GetMapping("/wmsCargoOwners/list")
    public Result<IPage<WmsCargoOwners>> listOwners(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String ownerName) {
        return Result.OK(wmsBaseService.listOwners(pageNo, pageSize, ownerName));
    }

    /**
     * 商品分页查询（支持按 ownerId 多货主隔离过滤）
     */
    @GetMapping("/wmsProducts/list")
    public Result<IPage<WmsProducts>> listProducts(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String ownerId,
            @RequestParam(required = false) String productName) {
        return Result.OK(wmsBaseService.listProducts(pageNo, pageSize, ownerId, productName));
    }

    @GetMapping("/wmsWarehouses/list")
    public Result<IPage<WmsWarehouses>> listWarehouses(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String warehouseName) {
        return Result.OK(wmsBaseService.listWarehouses(pageNo, pageSize, warehouseCode, warehouseName));
    }

    @PostMapping("/wmsWarehouses/add")
    public Result<String> addWarehouse(@RequestBody WmsWarehouses warehouse) {
        wmsBaseService.addWarehouse(warehouse);
        return Result.OK("新增仓库成功");
    }

    @RequestMapping(value = "/wmsWarehouses/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> editWarehouse(@RequestBody WmsWarehouses warehouse) {
        wmsBaseService.editWarehouse(warehouse);
        return Result.OK("修改仓库成功");
    }

    @DeleteMapping("/wmsWarehouses/delete")
    public Result<String> deleteWarehouse(@RequestParam String id) {
        wmsBaseService.deleteWarehouse(id);
        return Result.OK("删除仓库成功");
    }

    @GetMapping("/wmsStorageLocations/list")
    public Result<IPage<WmsStorageLocations>> listLocations(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String warehouseId,
            @RequestParam(required = false) String locationCode,
            @RequestParam(required = false) String locationAisle) {
        return Result.OK(wmsBaseService.listLocations(pageNo, pageSize, warehouseId, locationCode, locationAisle));
    }

    @PostMapping("/wmsStorageLocations/add")
    public Result<String> addLocation(@RequestBody WmsStorageLocations location) {
        wmsBaseService.addLocation(location);
        return Result.OK("新增库位成功");
    }

    @RequestMapping(value = "/wmsStorageLocations/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> editLocation(@RequestBody WmsStorageLocations location) {
        wmsBaseService.editLocation(location);
        return Result.OK("修改库位成功");
    }

    @DeleteMapping("/wmsStorageLocations/delete")
    public Result<String> deleteLocation(@RequestParam String id) {
        wmsBaseService.deleteLocation(id);
        return Result.OK("删除库位成功");
    }
}

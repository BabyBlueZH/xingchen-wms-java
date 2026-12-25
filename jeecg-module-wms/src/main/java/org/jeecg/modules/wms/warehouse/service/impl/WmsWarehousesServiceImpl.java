package org.jeecg.modules.wms.warehouse.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsWarehouses;
import org.jeecg.modules.wms.warehouse.mapper.WmsWarehousesMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsWarehousesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
/**
 * @Description: 仓库表
 * @Author: jeecg-boot
 * @Date:   2026-12-23
 * @Version: V1.0
 */
@Service
public class WmsWarehousesServiceImpl extends ServiceImpl<WmsWarehousesMapper, WmsWarehouses> implements IWmsWarehousesService {

    /**
     * 新增仓库
     * 处理步骤：
     * 1.根据前端提交的仓库代码查询数据库，校验仓库代码是否唯一
     * 1.如果已存在相同的仓库代码，抛出异常且终端新增
     * 3.校验通过后，将仓库出事状态强制设置为“创建”
     * 4.将仓库信息保存到数据库
     */
    @Override
    public void add(WmsWarehouses wmsWarehouses){
        //创建Lambda查询条件构造器，用与动态拼接wms——warehouse表的查询条件
        //使用WmsWarehouses :: getWarehouseCode 方法引用代替手写字段名
        //好处是字段改名时可以被编译器检查，避免写错warehouse_code这类字符串


        // 1. 用 LambdaQueryWrapper 按 warehouse_code 再查一次数据库（和上面完全重复！）
        LambdaQueryWrapper<WmsWarehouses> ne = new LambdaQueryWrapper<WmsWarehouses>().
            eq(WmsWarehouses::getWarehouseCode, wmsWarehouses.getWarehouseCode());

        if(this.count(ne)>0){
            throw new JeecgBootException("仓库代码已存在");
        }
        // 2. 查重通过，强制把初始状态设为“创建(CREATED)”
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_CREATED.getCode());
        //调用MyBatis-Plus 提供的save方法，将仓库对象插入数据库
        // 3. 真正插入数据库
        save(wmsWarehouses);
    }

    /**
     * 修改仓库信息
     * 修改前同样需要校验仓库代码的唯一性，但查询时要排除当前正在编辑的这条信息
     * 否则仓库代码没有修改时，会把自己查询出来并误判为仓库代码已存在
     */
    @Override
    public void edit(WmsWarehouses wmsWarehouses){
        //保安拦截
        WmsWarehouses dbWarehouse = this.getById(wmsWarehouses.getId());
        if (dbWarehouse == null) {
            throw new JeecgBootException("仓库不存在");
        }
        if (WarehouseDictEnum.STATUS_ACTIVE.getCode().equals(dbWarehouse.getStatus())) {
            throw new JeecgBootException("已启用的仓库不允许修改");
        }

        //校验仓库代码唯一性
        LambdaQueryWrapper<WmsWarehouses> ne = new LambdaQueryWrapper<WmsWarehouses>().
            eq(WmsWarehouses::getWarehouseCode, wmsWarehouses.getWarehouseCode()).
            ne(WmsWarehouses::getId, wmsWarehouses.getId());
        if (this.count(ne) > 0){
            throw new JeecgBootException("仓库代码已存在");
        }
        updateById(wmsWarehouses);
    }

    // 启用仓库：只有“创建(CREATED)”或“禁用(INACTIVE)”才能启用
    @Override
    public void enable(String id) {
        if (StringUtils.isEmpty(id)){
            throw new RuntimeException("参数为空");
        }
        //检验仓库是否存在
        WmsWarehouses wmsWarehouse = this.getById(id);
        if (wmsWarehouse == null) {
            throw new JeecgBootException("仓库不存在");
        }

        String status = wmsWarehouse.getStatus();
        if (!WarehouseDictEnum.STATUS_CREATED.getCode().equals(status)
                && !WarehouseDictEnum.STATUS_INACTIVE.getCode().equals(status)) {
            throw new JeecgBootException("只有创建或禁用状态的仓库才能启用");
        }
        wmsWarehouse.setStatus(WarehouseDictEnum.STATUS_ACTIVE.getCode());
        this.updateById(wmsWarehouse);
    }

    // 禁用仓库：只有“启用(ACTIVE)”才能禁用
    @Override
    public void disable(String id) {
        if (StringUtils.isEmpty(id)){
            throw new RuntimeException("参数为空");
        }
        //检验仓库是否存在
        WmsWarehouses wmsWarehouse = this.getById(id);
        if (wmsWarehouse == null) {
            throw new JeecgBootException("仓库不存在");
        }
        if (!WarehouseDictEnum.STATUS_ACTIVE.getCode().equals(wmsWarehouse.getStatus())) {
            throw new JeecgBootException("只有启用状态的仓库才能禁用");
        }
        wmsWarehouse.setStatus(WarehouseDictEnum.STATUS_INACTIVE.getCode());
        this.updateById(wmsWarehouse);
    }

    // 安全删除：只有“创建(CREATED)”状态才能删除（对应需求说明书 3.1.1）
    @Override
    public void deleteById(String id) {
        WmsWarehouses warehouse = this.getById(id);
        if (warehouse == null) {
            throw new JeecgBootException("仓库不存在");
        }
        if (!WarehouseDictEnum.STATUS_CREATED.getCode().equals(warehouse.getStatus())) {
            throw new JeecgBootException("只有创建状态的仓库才允许删除");
        }
        this.removeById(id);
    }

}

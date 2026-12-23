package org.jeecg.modules.wms.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.goods.entity.WmsCargoOwners;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import org.jeecg.modules.wms.goods.mapper.WmsCargoOwnersMapper;
import org.jeecg.modules.wms.goods.mapper.WmsProductsMapper;
import org.jeecg.modules.wms.goods.service.IWmsCargoOwnersService;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageLocationsMapper;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageZonesMapper;
import org.jeecg.modules.wms.warehouse.mapper.WmsWarehousesMapper;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 货主表
 * @Author: jeecg-boot
 * @Date:   2026-12-23
 * @Version: V1.0
 */
@Service
public class WmsCargoOwnersServiceImpl extends ServiceImpl<WmsCargoOwnersMapper, WmsCargoOwners> implements IWmsCargoOwnersService {
    /**
     * Redis 操作工具类，由我们Spring容器自动注入，用于生成递增的货主序号
     */
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private WmsProductsMapper productsMapper;
    @Autowired
    private WmsWarehousesMapper warehousesMapper;
    @Autowired
    private WmsStorageZonesMapper storageZonesMapper;
    @Autowired
    private WmsStorageLocationsMapper storageLocationsMapper;

    /**
     * 新增货主。
     * 保存前自动生成货主编码，再将货主信息写入数据库
     * 方法执行过程中发生异常时，回滚数据库事务
     * @param wmsCargoOwners 待新增的货主信息
     *
     * */

    @Override
    public void add(WmsCargoOwners wmsCargoOwners){
        // 调用编码生成的方法，并将生成的编码设置到货主对象中
        wmsCargoOwners.setOwnerCode(generateOwnerCode());
        // 使用MyBatis-puls 提供的save方法 ，将货主信息保存到数据库
        save(wmsCargoOwners);
    }

    /**
     * 生成货主编码
     * 编码规则为"C + 至少5位的递增序号"，例如C00001  C00002
     * Redis中的WMS_CARGO_OWNERS_CODE 键用于保存当前的序号
     */
    @Override
    public String generateOwnerCode(){

        // 设置货主编码固定前缀
        String code = "C";
        try{
            //将Redis中指定键的值原子自增1 ，并获取自增以后的序号
            //%05d 表示将序号格式化为至少5位，不足5位时在左侧补0
            code += String.format("%05d",redisUtil.incr("WMS_CARGO_OWNERS_CODE",1));
        } catch (Exception e){
            // Redis 连接或自增操作失败时，打印异常堆栈信息
            e.printStackTrace();
        }
        //返回拼接完成的货主编码
        return code;
    }

    @Override
    public Map<String, Object> getOwnerStats(String ownerId) {
        Map<String, Object> stats = new HashMap<>();
        long totalOwners = count();
        long activeOwners = count(new LambdaQueryWrapper<WmsCargoOwners>()
                .in(WmsCargoOwners::getStatus, Arrays.asList("1", "ACTIVE")));

        LambdaQueryWrapper<WmsProducts> prodWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(ownerId)) {
            prodWrapper.eq(WmsProducts::getOwnerId, ownerId);
        }
        stats.put("totalOwners", totalOwners);
        stats.put("activeOwners", activeOwners);
        stats.put("skuCount", productsMapper.selectCount(prodWrapper));
        stats.put("warehouseCount", warehousesMapper.selectCount(null));
        stats.put("zoneCount", storageZonesMapper.selectCount(null));
        stats.put("locationCount", storageLocationsMapper.selectCount(null));
        return stats;
    }


}

package org.jeecg.modules.wms.inorder.service.impl;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.enums.AsnStatusEnum;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrderItemsMapper;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrdersMapper;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrdersService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Description: 入库单主表
 * @Author: jeecg-boot
 * @Date:   2026-12-26
 * @Version: V1.0
 */
@Service
public class WmsStockInOrdersServiceImpl extends ServiceImpl<WmsStockInOrdersMapper, WmsStockInOrders> implements IWmsStockInOrdersService {

	private static final String ASN_NUMBER_REDIS_PREFIX = "wms:asn_number:";
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

	@Autowired
	private WmsStockInOrdersMapper wmsStockInOrdersMapper;
	@Autowired
	private WmsStockInOrderItemsMapper wmsStockInOrderItemsMapper;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;

	/**
	 * 基于 Redis INCR 生成唯一入库单号：ASN + yyyyMMdd + 4位递增序号
	 */
	private String generateOrderNumber() {
		String today = LocalDate.now().format(DATE_FORMATTER);
		String redisKey = ASN_NUMBER_REDIS_PREFIX + today;
		Long seq = stringRedisTemplate.opsForValue().increment(redisKey);
		if (seq != null && seq == 1L) {
			// 每天第一单设置 2 天过期，防止 Redis 长期堆积历史 key
			stringRedisTemplate.expire(redisKey, 2, TimeUnit.DAYS);
		}
		long seqNum = (seq == null) ? 1L : seq;
		return String.format("ASN%s%04d", today, seqNum);
	}

	/**
	 * 校验预计到货日期：必填，且不能早于今天
	 */
	private void validateExpectedArrivalTime(Date expectedArrivalTime) {
		if (expectedArrivalTime == null) {
			throw new JeecgBootException("请选择预计到货时间");
		}
		LocalDate arrivalDate = expectedArrivalTime.toInstant()
				.atZone(ZoneId.systemDefault())
				.toLocalDate();
		if (arrivalDate.isBefore(LocalDate.now())) {
			throw new JeecgBootException("预计到货时间不能早于当前日期");
		}
	}

	/**
	 * 校验并初始化入库明细，同时汇总预期总数量
	 */
	private int prepareAndSumItems(String orderId, List<WmsStockInOrderItems> items) {
		if (items == null || items.isEmpty()) {
			return 0;
		}
		Set<String> seenProductIds = new HashSet<>();
		int totalExpected = 0;
		for (WmsStockInOrderItems item : items) {
			if (oConvertUtils.isEmpty(item.getProductId())) {
				throw new JeecgBootException("入库明细中存在未选择商品的记录");
			}
			if (!seenProductIds.add(item.getProductId())) {
				throw new JeecgBootException("同一入库单不允许添加重复商品，请合并数量");
			}
			if (item.getExpectedQuantity() == null || item.getExpectedQuantity() <= 0) {
				throw new JeecgBootException("商品采购数量必须大于 0");
			}
			// 清空旧主键，确保重新插入时由雪花算法生成新 ID
			item.setId(null);
			item.setOrderId(orderId);
			item.setReceivedQuantity(0);
			item.setShelvedQuantity(0);
			item.setDefectiveQuantity(0);
			item.setStatus(AsnStatusEnum.INITIAL.getCode());
			totalExpected += item.getExpectedQuantity();
		}
		return totalExpected;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveMain(WmsStockInOrders wmsStockInOrders, List<WmsStockInOrderItems> wmsStockInOrderItemsList) {
		// 1. 校验预计到货日期
		validateExpectedArrivalTime(wmsStockInOrders.getExpectedArrivalTime());
		// 2. 自动生成入库单号 & 强制初始化状态与数量
		if (oConvertUtils.isEmpty(wmsStockInOrders.getOrderNumber())) {
			wmsStockInOrders.setOrderNumber(generateOrderNumber());
		}
		wmsStockInOrders.setStatus(AsnStatusEnum.INITIAL.getCode());
		wmsStockInOrders.setTotalReceivedQuantity(0);
		wmsStockInOrders.setTotalShelvedQuantity(0);
		wmsStockInOrders.setTotalDefectiveQuantity(0);

		// 3. 先插入主表拿到主键 ID，再校验/汇总/插入子表
		wmsStockInOrders.setTotalExpectedQuantity(0);
		wmsStockInOrdersMapper.insert(wmsStockInOrders);

		if (wmsStockInOrderItemsList != null && !wmsStockInOrderItemsList.isEmpty()) {
			int totalExpected = prepareAndSumItems(wmsStockInOrders.getId(), wmsStockInOrderItemsList);
			for (WmsStockInOrderItems entity : wmsStockInOrderItemsList) {
				wmsStockInOrderItemsMapper.insert(entity);
			}
			// 回写预期总数量
			wmsStockInOrders.setTotalExpectedQuantity(totalExpected);
			wmsStockInOrdersMapper.updateById(wmsStockInOrders);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateMain(WmsStockInOrders wmsStockInOrders, List<WmsStockInOrderItems> wmsStockInOrderItemsList) {
		// 1. 查原记录并做状态机拦截：仅初始或审核失败状态允许修改
		WmsStockInOrders dbOrder = wmsStockInOrdersMapper.selectById(wmsStockInOrders.getId());
		if (dbOrder == null) {
			throw new JeecgBootException("入库单不存在");
		}
		if (!AsnStatusEnum.canEditOrDelete(dbOrder.getStatus())) {
			throw new JeecgBootException("当前状态不允许修改，仅初始或审核失败状态的入库单可编辑");
		}

		// 2. 校验预计到货日期
		validateExpectedArrivalTime(wmsStockInOrders.getExpectedArrivalTime());

		// 3. 保护单号和状态不被前端篡改
		wmsStockInOrders.setOrderNumber(dbOrder.getOrderNumber());
		wmsStockInOrders.setStatus(dbOrder.getStatus());

		// 4. 先删除旧子表，再校验并重插新子表，同时重算预期总数量
		wmsStockInOrderItemsMapper.deleteByMainId(wmsStockInOrders.getId());
		int totalExpected = prepareAndSumItems(wmsStockInOrders.getId(), wmsStockInOrderItemsList);
		if (wmsStockInOrderItemsList != null && !wmsStockInOrderItemsList.isEmpty()) {
			for (WmsStockInOrderItems entity : wmsStockInOrderItemsList) {
				wmsStockInOrderItemsMapper.insert(entity);
			}
		}
		wmsStockInOrders.setTotalExpectedQuantity(totalExpected);
		wmsStockInOrdersMapper.updateById(wmsStockInOrders);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delMain(String id) {
		WmsStockInOrders dbOrder = wmsStockInOrdersMapper.selectById(id);
		if (dbOrder == null) {
			throw new JeecgBootException("入库单不存在");
		}
		if (!AsnStatusEnum.canEditOrDelete(dbOrder.getStatus())) {
			throw new JeecgBootException("当前状态不允许删除，仅初始或审核失败状态的入库单可删除");
		}
		wmsStockInOrderItemsMapper.deleteByMainId(id);
		wmsStockInOrdersMapper.deleteById(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for (Serializable id : idList) {
			delMain(id.toString());
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void submitAudit(String id) {
		WmsStockInOrders dbOrder = wmsStockInOrdersMapper.selectById(id);
		if (dbOrder == null) {
			throw new JeecgBootException("入库单不存在");
		}
		if (!AsnStatusEnum.canEditOrDelete(dbOrder.getStatus())) {
			throw new JeecgBootException("仅初始或审核失败状态的入库单允许提交审核");
		}
		// 校验至少有 1 条明细才允许提交审核
		List<WmsStockInOrderItems> items = wmsStockInOrderItemsMapper.selectByMainId(id);
		if (items == null || items.isEmpty()) {
			throw new JeecgBootException("请先编辑入库单并添加商品明细后再提交审核");
		}
		WmsStockInOrders update = new WmsStockInOrders();
		update.setId(id);
		update.setStatus(AsnStatusEnum.SUBMITTED.getCode());
		wmsStockInOrdersMapper.updateById(update);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void audit(String id, String status, String remarks) {
		WmsStockInOrders dbOrder = wmsStockInOrdersMapper.selectById(id);
		if (dbOrder == null) {
			throw new JeecgBootException("入库单不存在");
		}
		if (!AsnStatusEnum.canAudit(dbOrder.getStatus())) {
			throw new JeecgBootException("仅「提交审核」状态的入库单允许执行审核操作");
		}
		if (!AsnStatusEnum.isValidAuditResult(status)) {
			throw new JeecgBootException("非法的审核结果，只能选择审核通过或不通过");
		}
		WmsStockInOrders update = new WmsStockInOrders();
		update.setId(id);
		update.setStatus(status);
		if (oConvertUtils.isNotEmpty(remarks)) {
			update.setRemarks(remarks);
		}
		wmsStockInOrdersMapper.updateById(update);
	}
}

package com.airport.flightdelay.service.impl;

import com.airport.flightdelay.exception.BusinessException;
import com.airport.flightdelay.exception.ErrorCode;
import com.airport.flightdelay.mapper.DictionaryMapper;
import com.airport.flightdelay.model.entity.Dictionary;
import com.airport.flightdelay.service.DictionaryService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ASUS
 * @description 针对表【dictionary(字典表)】的数据库操作Service实现
 * @createDate 2025-09-17 10:07:36
 */

/**
 * 字典表服务实现类
 */
@Slf4j
@Service
public class DictionaryServiceImpl extends ServiceImpl<DictionaryMapper, Dictionary>
        implements DictionaryService {
    /**
     * 根据字典类型获取字典项列表
     * @param dictType 字典类型
     * @return 字典项列表
     */
    @Override
    public List<Dictionary> getDictByType(String dictType) {
        if (!StringUtils.hasText(dictType)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "字典类型不能为空");
        }

        QueryWrapper<Dictionary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dictType", dictType)
                .eq("isEnabled", 1)
                .orderByAsc("sortOrder");

        return this.list(queryWrapper);
    }
    /**
     * 根据字典类型和编码获取字典值
     * @param dictType 字典类型
     * @param dictCode 字典编码
     * @return 字典值
     */
    @Override
    public String getDictValue(String dictType, String dictCode) {
        if (!StringUtils.hasText(dictType) || !StringUtils.hasText(dictCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "字典类型和编码不能为空");
        }

        QueryWrapper<Dictionary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dictType", dictType)
                .eq("dictCode", dictCode)
                .eq("isEnabled", 1);

        Dictionary dictionary = this.getOne(queryWrapper);
        return dictionary != null ? dictionary.getDictValue() : null;
    }
    /**
     * 获取所有字典类型的映射
     * @return 字典类型到字典项列表的映射
     */
    @Override
    public Map<String, List<Dictionary>> getAllDictMap() {
        QueryWrapper<Dictionary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isEnabled", 1)
                .orderByAsc("dictType", "sortOrder");

        List<Dictionary> allDicts = this.list(queryWrapper);

        return allDicts.stream()
                .collect(Collectors.groupingBy(Dictionary::getDictType));
    }
    /**
     * 启用/禁用字典项
     * @param id 字典项ID
     * @return 是否操作成功
     */
    @Override
    public boolean toggleDictStatus(Long id) {
        Dictionary dictionary = this.getById(id);
        if (dictionary == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "字典项不存在");
        }

        Integer newStatus = dictionary.getIsEnabled() == 1 ? 0 : 1;
        dictionary.setIsEnabled(newStatus);

        return this.updateById(dictionary);
    }
    /**
     * 根据字典类型和编码获取字典项
     * @param dictType 字典类型
     * @param dictCode 字典编码
     * @return 字典项
     */
    @Override
    public Dictionary getDictByTypeAndCode(String dictType, String dictCode) {
        if (!StringUtils.hasText(dictType) || !StringUtils.hasText(dictCode)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "字典类型和编码不能为空");
        }

        QueryWrapper<Dictionary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dictType", dictType)
                .eq("dictCode", dictCode);

        return this.getOne(queryWrapper);
    }
    /**
     * 批量更新字典项排序
     * @param ids 字典项ID列表
     * @param sortOrders 排序顺序列表
     * @return 是否操作成功
     */
    @Override
    public boolean updateDictSort(List<Long> ids, List<Integer> sortOrders) {
        if (CollectionUtils.isEmpty(ids) || CollectionUtils.isEmpty(sortOrders)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "排序参数不能为空");
        }

        if (ids.size() != sortOrders.size()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "ID列表和排序顺序列表长度不一致");
        }

        List<Dictionary> updateList = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            Dictionary dict = new Dictionary();
            dict.setDictionaryId(ids.get(i));
            dict.setSortOrder(sortOrders.get(i));
            updateList.add(dict);
        }

        return this.updateBatchById(updateList);
    }

    /**
     * 根据字典类型获取字典项映射（编码->值）
     * @param dictType 字典类型
     * @return 字典项映射（编码->值）
     */
    public Map<String, String> getDictMapByType(String dictType) {
        List<Dictionary> dictList = getDictByType(dictType);
        return dictList.stream()
                .collect(Collectors.toMap(
                        Dictionary::getDictCode,
                        Dictionary::getDictValue,
                        (oldValue, newValue) -> oldValue
                ));
    }

    /**
     * 检查字典类型和编码是否已存在
     * @param dictType 字典类型
     * @param dictCode 字典编码
     * @param excludeId 排除的字典项ID（可选）
     * @return 是否存在
     */
    public boolean existsDictTypeAndCode(String dictType, String dictCode, Long excludeId) {
        QueryWrapper<Dictionary> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dictType", dictType)
                .eq("dictCode", dictCode);

        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }

        return this.count(queryWrapper) > 0;
    }

    /**
     * 批量启用/禁用字典项
     * @param ids 字典项ID列表
     * @param status 状态值（0：禁用，1：启用）
     * @return 是否操作成功
     */
    public boolean batchToggleDictStatus(List<Long> ids, Integer status) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "ID列表不能为空");
        }

        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值必须为0或1");
        }

        List<Dictionary> updateList = new ArrayList<>();
        for (Long id : ids) {
            Dictionary dict = new Dictionary();
            dict.setDictionaryId(id);
            dict.setIsEnabled(status);
            updateList.add(dict);
        }

        return this.updateBatchById(updateList);
    }
}
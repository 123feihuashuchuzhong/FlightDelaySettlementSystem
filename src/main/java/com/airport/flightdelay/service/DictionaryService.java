package com.airport.flightdelay.service;

import com.airport.flightdelay.model.entity.Dictionary;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface DictionaryService extends IService<Dictionary> {

    /**
     * 根据字典类型获取字典项列表
     */
    List<Dictionary> getDictByType(String dictType);

    /**
     * 根据字典类型和编码获取字典值
     */
    String getDictValue(String dictType, String dictCode);

    /**
     * 获取所有字典类型的映射
     */
    Map<String, List<Dictionary>> getAllDictMap();

    /**
     * 启用/禁用字典项
     */
    boolean toggleDictStatus(Long id);

    /**
     * 根据字典类型和编码获取字典项
     */
    Dictionary getDictByTypeAndCode(String dictType, String dictCode);

    /**
     * 批量更新字典项排序
     */
    boolean updateDictSort(List<Long> ids, List<Integer> sortOrders);
}
package com.airport.flightdelay.controller;

import com.airport.flightdelay.common.BaseResponse;
import com.airport.flightdelay.common.ResultUtils;
import com.airport.flightdelay.model.entity.Dictionary;
import com.airport.flightdelay.service.DictionaryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dict")
@Slf4j

// 字典表控制器
@Api(tags = "字典管理接口")
// 整个Controller生效
@CrossOrigin(origins = "*", maxAge = 3600)
public class DictionaryController {

    @Resource
    private DictionaryService dictionaryService;

    @GetMapping("/type/{dictType}")
    @ApiOperation(value = "根据类型获取字典项", notes = "根据字典类型获取所有字典项")
    @ApiImplicitParam(name = "dictType", value = "字典类型", required = true, paramType = "path", dataType = "String")
    public BaseResponse<List<Dictionary>> getDictByType(@PathVariable String dictType) {
        List<Dictionary> dictList = dictionaryService.getDictByType(dictType);
        return ResultUtils.success(dictList);
    }

    @GetMapping("/value")
    @ApiOperation(value = "根据类型和编码获取字典项值", notes = "根据字典类型和编码获取字典项值")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dictType", value = "字典类型", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "dictCode", value = "字典编码", required = true, paramType = "query", dataType = "String")
    })
    public BaseResponse<String> getDictValue(
            @RequestParam String dictType,
            @RequestParam String dictCode) {
        String dictValue = dictionaryService.getDictValue(dictType, dictCode);
        return ResultUtils.success(dictValue);
    }

    @GetMapping("/all")
    @ApiOperation(value = "获取所有字典项", notes = "获取所有字典项，按类型分类")
    public BaseResponse<Map<String, List<Dictionary>>> getAllDict() {
        Map<String, List<Dictionary>> allDict = dictionaryService.getAllDictMap();
        return ResultUtils.success(allDict);
    }

    @PostMapping("/toggle/{id}")
    @ApiOperation(value = "切换字典项状态", notes = "根据ID切换字典项的启用状态")
    @ApiImplicitParam(name = "id", value = "字典项ID", required = true, paramType = "path", dataType = "Long")
    public BaseResponse<Boolean> toggleDictStatus(@PathVariable Long id) {
        boolean result = dictionaryService.toggleDictStatus(id);
        return ResultUtils.success(result);
    }

    @GetMapping("/item")
    @ApiOperation(value = "根据类型和编码获取字典项", notes = "根据字典类型和编码获取字典项")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dictType", value = "字典类型", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "dictCode", value = "字典编码", required = true, paramType = "query", dataType = "String")
    })
    public BaseResponse<Dictionary> getDictItem(
            @RequestParam String dictType,
            @RequestParam String dictCode) {
        Dictionary dictionary = dictionaryService.getDictByTypeAndCode(dictType, dictCode);
        return ResultUtils.success(dictionary);
    }
}
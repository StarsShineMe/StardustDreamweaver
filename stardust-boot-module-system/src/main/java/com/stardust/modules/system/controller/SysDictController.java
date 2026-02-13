package com.stardust.modules.system.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysDict;
import com.stardust.modules.system.entity.SysDictItem;
import com.stardust.modules.system.service.SysDictService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "字典管理")
@RestController
@RequestMapping("/sys/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService dictService;

    @GetMapping("/list")
    public Result<List<SysDict>> list() {
        return Result.ok(dictService.list());
    }

    @GetMapping("/items/{dictCode}")
    public Result<List<SysDictItem>> getItems(@PathVariable String dictCode) {
        return Result.ok(dictService.getItemsByDictCode(dictCode));
    }

    @GetMapping("/{id}")
    public Result<SysDict> detail(@PathVariable String id) {
        return Result.ok(dictService.getDictDetail(id));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody SysDict dict) {
        dictService.save(dict);
        return Result.ok("新增成功");
    }

    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysDict dict) {
        dictService.updateById(dict);
        return Result.ok("编辑成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        dictService.removeById(id);
        return Result.ok("删除成功");
    }

    @PostMapping("/item/add")
    public Result<?> addItem(@RequestBody SysDictItem item) {
        dictService.saveDictItem(item);
        return Result.ok("新增成功");
    }

    @PutMapping("/item/edit")
    public Result<?> editItem(@RequestBody SysDictItem item) {
        dictService.updateDictItem(item);
        return Result.ok("编辑成功");
    }

    @DeleteMapping("/item/{id}")
    public Result<?> deleteItem(@PathVariable String id) {
        dictService.deleteDictItem(id);
        return Result.ok("删除成功");
    }
}

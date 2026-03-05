package com.example.controller;

import com.example.common.Result;
import com.example.entity.Shopping;
import com.example.service.ShoppingService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shopping")
public class ShoppingController {

    @Resource
    ShoppingService shoppingService;

    @PostMapping("/add")
    public Result add(@RequestBody Shopping shopping){    // @RequestBody 接收前端传来的 json参数
        shoppingService.add(shopping);
        return Result.success();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Shopping shopping){    // @RequestBody 接收前端传来的 json参数
        shoppingService.update(shopping);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){    // @PathVariable 接收前端传来的路径参数
        shoppingService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectAll")//     完整请求路径: http://ip:port/shopping/selectAll
    public Result selectAll(Shopping shopping){
        List<Shopping> shoppingList=shoppingService.selectAll(shopping);
        return Result.success(shoppingList);
    }

    /**
     *
     * 分页查询
     * pageNum: 当前的页码
     * pageSize: 每页展示的个数
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "5") Integer pageSize,
                             Shopping shopping){
        PageInfo<Shopping> pageInfo = shoppingService.selectPage(pageNum,pageSize,shopping);
        return Result.success(pageInfo);
    }

}

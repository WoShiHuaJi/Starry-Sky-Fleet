package com.example.controller;

import com.example.common.Result;
import com.example.entity.Market;
import com.example.service.MarketService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/market")
public class MarketController {

    @Resource
    MarketService marketService;

    @PostMapping("/add")
    public Result add(@RequestBody Market market){    // @RequestBody 接收前端传来的 json参数
        marketService.add(market);
        return Result.success();
    }

    @PostMapping("/update")
    public Result update(@RequestBody Market market){    // @RequestBody 接收前端传来的 json参数
        marketService.update(market);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){    // @PathVariable 接收前端传来的路径参数
        marketService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/selectAll")//     完整请求路径: http://ip:port/market/selectAll
    public Result selectAll(Market market){
        List<Market> marketList=marketService.selectAll(market);
        return Result.success(marketList);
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
                             Market market){
        PageInfo<Market> pageInfo = marketService.selectPage(pageNum,pageSize,market);
        return Result.success(pageInfo);
    }

}

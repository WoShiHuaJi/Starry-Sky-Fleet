package com.example.controller;


import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.common.Result;
import com.example.entity.Category;
import com.example.entity.Introduction;
import com.example.entity.User;
import com.example.service.CategoryService;
import com.example.service.IntroductionService;
import com.example.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/echarts")
public class EchartsController {

    @Resource
    public CategoryService categoryService;
    @Resource
    public IntroductionService introductionService;
    @Resource
    public UserService userService;

    @GetMapping("/pie")
    public Result pie(){
        List<Map<String,Object>> list=new ArrayList<>();
//       查询出所有的分类信息
        List<Category> categories = categoryService.selectAll(new Category());
//        查询出所有的帖子信息
        List<Introduction>  introductions = introductionService.selectAll(new Introduction());
        for (Category category : categories) {
            long count = introductions.stream().filter(x -> category.getId().equals(x.getCategoryId())).count();
            Map<String,Object> map = new HashMap<>();
            map.put("name",category.getTitle());
            map.put("value",count);
            list.add(map);
        }
        return Result.success(list);
    }

    @GetMapping("/bar")
    public Result bar(){
        Map<String,Object> resultMap = new HashMap<>();
        List<String> xList = new ArrayList<>();
        List<Long> yList = new ArrayList<>();

        // 用 userId 作为 key 避免重名，value 存 [name, count]
        Map<Integer, Object[]> map = new HashMap<>();  // userId -> [name, count]

        List<User> users = userService.selectAll(new User());
        List<Introduction> introductions = introductionService.selectAll(new Introduction());

        for (User user : users) {
            long count = introductions.stream()
                    .filter(x -> Objects.equals(user.getId(), x.getUserId()))
                    .count();
            map.put(user.getId(), new Object[]{user.getName(), count});
        }

        // 按 count 倒序，取 TOP5
        List<Map.Entry<Integer, Object[]>> sortedList = map.entrySet().stream()
                .filter(e -> (Long)e.getValue()[1] > 0)  // 只保留有帖子的
                .sorted((e1, e2) -> Long.compare((Long)e2.getValue()[1], (Long)e1.getValue()[1]))
                .limit(5)
                .collect(Collectors.toList());

        for (Map.Entry<Integer, Object[]> entry : sortedList) {
            xList.add((String) entry.getValue()[0]);  // name
            yList.add((Long) entry.getValue()[1]);    // count
        }

        resultMap.put("xAxis", xList);
        resultMap.put("yAxis", yList);
        return Result.success(resultMap);
    }

    @GetMapping("/line")
    public Result line(){
        Map<String,Object> resultMap = new HashMap<>();
        List<Long> yList = new ArrayList<>();

        // 获取最近7天的日期列表
        Date today = new Date();
        DateTime start = DateUtil.offsetDay(today, -6); // 改为-6，这样包含今天共7天
        List<String> xList = DateUtil.rangeToList(start, today, DateField.DAY_OF_YEAR)
                .stream()
                .map(DateUtil::formatDate)
                .collect(Collectors.toList()); // 兼容Java 8

        // 查询所有帖子
        List<Introduction> introductions = introductionService.selectAll(new Introduction());

        // 统计每天的发帖数
        for (String day : xList){
            long count = introductions.stream()
                    .filter(x -> {
                        // 更安全的空判断
                        if (x == null || ObjectUtil.isEmpty(x.getTime())) {
                            return false;
                        }
                        // 确保日期格式匹配：只比较年月日部分
                        String timeStr = x.getTime().toString();
                        return timeStr.contains(day);
                    })
                    .count();
            yList.add(count);
        }

        resultMap.put("xAxis", xList);
        resultMap.put("yAxis", yList);
        return Result.success(resultMap);
    }
}

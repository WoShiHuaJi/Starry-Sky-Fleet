package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HtmlUtil;
import com.example.entity.Account;
import com.example.entity.Category;
import com.example.entity.Introduction;
import com.example.entity.User;
import com.example.mapper.CategoryMapper;
import com.example.mapper.IntroductionMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IntroductionService {
    @Resource
    IntroductionMapper introductionMapper;
    @Resource
    CategoryMapper categoryMapper;
    @Resource
    UserMapper userMapper;

    public void add(Introduction introduction) {
        Account currentUser = TokenUtils.getCurrentUser();
        introduction.setUserId(currentUser.getId());
        introduction.setTime(DateUtil.now());
        introductionMapper.insert(introduction);
    }

    public void update(Introduction introduction) {
        introductionMapper.updateById(introduction);
    }

    public void deleteById(Integer id) {
        introductionMapper.deleteById(id);
    }

    public List<Introduction>selectAll(Introduction introduction) {
        List<Introduction> introductions = introductionMapper.selectAll(introduction);
        for (Introduction dbIntroduction : introductions) {
            dbIntroduction.setDescription(HtmlUtil.cleanHtmlTag(dbIntroduction.getContent()));
        }
        return introductions;
    }

    public PageInfo<Introduction> selectPage(Integer pageNum, Integer pageSize,Introduction introduction) {

//        查之前要先判断条件
        Account currentUser = TokenUtils.getCurrentUser();
        if ("USER".equals(currentUser.getRole())){
            introduction.setUserId(currentUser.getId());
        }
        //        开启分页查询
        PageHelper.startPage(pageNum,pageSize);
        List<Introduction> introductionList = introductionMapper.selectAll(introduction);
//        introductionList 里存储了理由攻略的袁术数据(只有分类 id , categoryId )
//        for (Introduction dbIntroduction : introductionList){
////            先拿到categoryId
//            Integer categoryId = dbIntroduction.getCategoryId();
//            Integer userId = dbIntroduction.getUserId();
////            通过 categoryId 从 category 表里通过主键查询出分类数据
//            Category category = categoryMapper.selectById(categoryId);
//            User user = userMapper.selectById(userId.toString());
//            if (ObjectUtil.isNotNull(category)){
////                把分类的 title 赋值给 categoryTitle
//                dbIntroduction.setCategoryTitle(category.getTitle());
//            }
//            if (ObjectUtil.isNotNull(user)){
//                dbIntroduction.setUserName(user.getName());
//            }
//        }

        return PageInfo.of(introductionList);
    }

    public Introduction selectById(Integer id) {
       Introduction dbIntroduction = introductionMapper.selectById(id);
        Integer categoryId = dbIntroduction.getCategoryId();
        Integer userId = dbIntroduction.getUserId();
//           通过 categoryId 从 category 表里通过主键查询出分类数据
        Category category = categoryMapper.selectById(categoryId);
        User user = userMapper.selectById(userId.toString());
        if (ObjectUtil.isNotNull(category)){
//                把分类的 title 赋值给 categoryTitle
            dbIntroduction.setCategoryTitle(category.getTitle());
        }
        if (ObjectUtil.isNotNull(user)){
            dbIntroduction.setUserName(user.getName());
            dbIntroduction.setUserAvatar(user.getAvatar());
        }
        return dbIntroduction;
    }
}

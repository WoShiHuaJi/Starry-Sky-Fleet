package com.example.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Admin;
import com.example.service.AdminService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.annotations.Delete;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource
    AdminService adminService;

    @PostMapping("/add")
    public Result add(@RequestBody Admin admin){    // @RequestBody 接收前端传来的 json参数
        adminService.add(admin);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Admin admin){    // @RequestBody 接收前端传来的 json参数
        adminService.update(admin);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id){    // @PathVariable 接收前端传来的路径参数
        adminService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Admin> adminList){    // @RequestBody 接收前端传来的 json参数
        adminService.deleteBatch(adminList);
        return Result.success();
    }


    @GetMapping("/selectAll")//     完整请求路径: http://ip:port/admin/selectAll
    public Result selectAll(Admin admin){
        List<Admin> adminList=adminService.selectAll(admin);
        return Result.success(adminList);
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
                             Admin admin){
        PageInfo<Admin> pageInfo = adminService.selectPage(pageNum,pageSize,admin);
        return Result.success(pageInfo);
    }

    /**
     * 数据导出
     */
    @GetMapping("/export")
    public void exportData(Admin admin,HttpServletResponse response) throws Exception {
        String ids = admin.getIds();
        if (StrUtil.isNotBlank(ids)) {
            String[] idsArr = ids.split(",");
            admin.setIdsArr(idsArr);
        }
//        拿到所有数据
        List<Admin> list =  adminService.selectAll(admin);
//        构建Writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
//        设置中文表头
        writer.addHeaderAlias("username","账号");
        writer.addHeaderAlias("name","名称");
        writer.addHeaderAlias("phone","电话");
        writer.addHeaderAlias("email","邮箱");
//        排除未添加alias的属性，避免信息暴露
        writer.setOnlyAlias(true);
//        写出数据到writer
        writer.write(list);
//        设置输出名称
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("管理员信息", "UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename="+fileName + ".xlsx");
//        写出到输出流，并关闭 writer
        ServletOutputStream out = response.getOutputStream();
        writer.flush(out);
        writer.close();
        out.close();
    }

    /**
     *  数据导入
     */
    @PostMapping("/import")
    public Result importData(MultipartFile file) throws Exception {
//        拿到输入流，构建reader
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
//        通过Reader 读取 excel 内部数据
        reader.addHeaderAlias("账号","username");
        reader.addHeaderAlias("名称","name");
        reader.addHeaderAlias("电话","phone");
        reader.addHeaderAlias("邮箱","email");
        List<Admin> list = reader.readAll(Admin.class);
//        将数据写入数据库中
        for (Admin admin : list) {
            adminService.add(admin);
        }
        return Result.success();
    }
}

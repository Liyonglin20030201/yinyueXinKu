package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.Category;
import com.xinkumusic.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api(tags = "分类模块")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @ApiOperation("获取所有分类")
    @GetMapping("/list")
    public Result<List<Category>> getAllCategories() {
        List<Category> list = categoryService.getAllCategories();
        return Result.success(list);
    }

    @ApiOperation("管理员获取分类分页列表")
    @GetMapping("/page")
    public Result<Page<Category>> getCategoryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Page<Category> page = categoryService.getCategoryPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @ApiOperation("管理员添加分类")
    @PostMapping("/add")
    public Result<Boolean> addCategory(@RequestBody Category category, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = categoryService.addCategory(category);
        return Result.success("添加成功", result);
    }

    @ApiOperation("管理员更新分类")
    @PutMapping("/update")
    public Result<Boolean> updateCategory(@RequestBody Category category, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = categoryService.updateCategory(category);
        return Result.success("更新成功", result);
    }

    @ApiOperation("管理员删除分类")
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteCategory(
            @PathVariable @NotNull(message = "分类ID不能为空") Long id,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = categoryService.deleteCategory(id);
        return Result.success("删除成功", result);
    }
}

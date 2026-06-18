package com.hjy.lab_project1.controller;

import com.hjy.lab_project1.common.result.PageResult;
import com.hjy.lab_project1.common.result.Result;
import com.hjy.lab_project1.common.result.ResultCode;
import com.hjy.lab_project1.entity.LabInfo;
import com.hjy.lab_project1.service.LabInfoService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lab")
public class LabInfoController {

    private final LabInfoService labInfoService;

    public LabInfoController(LabInfoService labInfoService) {
        this.labInfoService = labInfoService;
    }

    // ========== 公开查询接口 ==========

    @GetMapping("/all")
    public Result<List<LabInfo>> getAllLabs() {
        return Result.success(labInfoService.getAllLabs());
    }

    @GetMapping("/open")
    public Result<List<LabInfo>> getOpenLabs() {
        return Result.success(labInfoService.getAllOpenLabs());
    }

    @GetMapping("/detail/{id}")
    public Result<LabInfo> getLabDetail(@PathVariable Long id) {
        LabInfo lab = labInfoService.getLabById(id);
        if (lab == null) {
            return Result.error(ResultCode.LAB_NOT_FOUND);
        }
        // 动态计算统计信息
        lab.setTodayReservationCount(labInfoService.getTodayReservationCount(id));
        lab.setCurrentPeople(labInfoService.getCurrentPeopleCount(id));
        lab.setUsageRate(labInfoService.getUsageRate(id, 30));
        return Result.success(lab);
    }

    // 新增：分页查询 + 动态统计
    @GetMapping("/list")
    public Result<PageResult<LabInfo>> getLabList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(labInfoService.getLabPage(pageNum, pageSize, keyword, status));
    }

    // 新增：今日实时状态看板
    @GetMapping("/today-status")
    public Result<List<Map<String, Object>>> getTodayStatus() {
        return Result.success(labInfoService.getTodayStatus());
    }

    // ========== 管理员操作接口 ==========

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> addLab(@RequestBody LabInfo lab) {
        if (lab.getLabName() == null || lab.getLabName().trim().isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR.getCode(), "实验室名称不能为空");
        }
        if (lab.getLabCode() == null || lab.getLabCode().trim().isEmpty()) {
            return Result.error(ResultCode.PARAM_ERROR.getCode(), "实验室编号不能为空");
        }
        if (lab.getCapacity() == null || lab.getCapacity() <= 0) {
            return Result.error(ResultCode.PARAM_ERROR.getCode(), "容量必须大于0");
        }
        if (lab.getStatus() == null) {
            lab.setStatus(1);
        }
        boolean success = labInfoService.addLab(lab);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> updateLab(@PathVariable Long id, @RequestBody LabInfo lab) {
        if (labInfoService.getLabById(id) == null) {
            return Result.error(ResultCode.LAB_NOT_FOUND);
        }
        lab.setLabId(id);
        boolean success = labInfoService.updateLab(lab);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> deleteLab(@PathVariable Long id) {
        if (labInfoService.getLabById(id) == null) {
            return Result.error(ResultCode.LAB_NOT_FOUND);
        }
        boolean success = labInfoService.deleteLab(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_ADMIN')")
    public Result<String> toggleLabStatus(@PathVariable Long id,
                                          @RequestBody Map<String, Integer> body) {
        LabInfo lab = labInfoService.getLabById(id);
        if (lab == null) {
            return Result.error(ResultCode.LAB_NOT_FOUND);
        }
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            return Result.error(ResultCode.PARAM_ERROR.getCode(), "状态值只能是 0(停用) 或 1(开放)");
        }
        lab.setStatus(status);
        boolean success = labInfoService.updateLab(lab);
        return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
    }

    // 搜索接口（合并到 list 中，保留兼容）
    @GetMapping("/search")
    public Result<List<LabInfo>> searchLabs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(labInfoService.searchLabs(keyword, status));
    }
}
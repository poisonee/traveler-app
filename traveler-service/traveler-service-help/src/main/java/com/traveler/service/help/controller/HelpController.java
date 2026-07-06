package com.traveler.service.help.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.help.dto.*;
import com.traveler.service.help.service.HelpService;
import com.traveler.service.help.vo.HelpAnswerVO;
import com.traveler.service.help.vo.HelpVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 互助控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/help")
@Tag(name = "互助管理", description = "互助相关接口")
public class HelpController {

    @Autowired
    private HelpService helpService;

    /**
     * 当前演示用户ID（硬编码，实际应从Token获取）
     */
    private static final Long DEMO_USER_ID = 1L;

    @PostMapping
    @Operation(summary = "创建求助", description = "发布新的互助请求")
    public Result<Long> createHelp(@Valid @RequestBody HelpCreateDTO dto) {
        return helpService.createHelp(dto, DEMO_USER_ID);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取求助详情", description = "根据ID获取求助详情")
    public Result<HelpVO> getHelpById(@PathVariable Long id) {
        return helpService.getHelpById(id);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询求助", description = "分页查询求助列表")
    public Result<Page<HelpVO>> getHelps(HelpQueryDTO query) {
        return helpService.getHelps(query);
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "关闭求助", description = "关闭指定的求助")
    public Result<Void> closeHelp(@PathVariable Long id) {
        return helpService.closeHelp(id, DEMO_USER_ID);
    }

    @PostMapping("/answer")
    @Operation(summary = "创建回答", description = "对求助进行回答")
    public Result<Long> createAnswer(@Valid @RequestBody HelpAnswerCreateDTO dto) {
        return helpService.createAnswer(dto, DEMO_USER_ID);
    }

    @PutMapping("/answer/{answerId}/accept")
    @Operation(summary = "采纳回答", description = "采纳指定回答为最佳答案")
    public Result<Void> acceptAnswer(@PathVariable Long answerId) {
        return helpService.acceptAnswer(answerId, DEMO_USER_ID);
    }

    @GetMapping("/{helpId}/answers")
    @Operation(summary = "获取回答列表", description = "获取指定求助的回答列表")
    public Result<Page<HelpAnswerVO>> getAnswers(@PathVariable Long helpId,
                                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        return helpService.getAnswers(helpId, pageNum, pageSize);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的求助", description = "获取当前用户的求助列表")
    public Result<Page<HelpVO>> getMyHelps(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return helpService.getMyHelps(DEMO_USER_ID, pageNum, pageSize);
    }

    @GetMapping("/my-answers")
    @Operation(summary = "获取我的回答", description = "获取当前用户的回答列表")
    public Result<Page<HelpAnswerVO>> getMyAnswers(@RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        return helpService.getMyAnswers(DEMO_USER_ID, pageNum, pageSize);
    }
}

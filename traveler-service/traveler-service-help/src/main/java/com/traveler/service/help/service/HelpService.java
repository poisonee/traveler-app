package com.traveler.service.help.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.Result;
import com.traveler.service.help.dto.*;
import com.traveler.service.help.vo.HelpAnswerVO;
import com.traveler.service.help.vo.HelpVO;

/**
 * 互助服务接口
 */
public interface HelpService {

    /**
     * 创建求助
     */
    Result<Long> createHelp(HelpCreateDTO dto, Long userId);

    /**
     * 获取求助详情
     */
    Result<HelpVO> getHelpById(Long id);

    /**
     * 分页查询求助
     */
    Result<Page<HelpVO>> getHelps(HelpQueryDTO query);

    /**
     * 关闭求助
     */
    Result<Void> closeHelp(Long id, Long userId);

    /**
     * 创建回答
     */
    Result<Long> createAnswer(HelpAnswerCreateDTO dto, Long userId);

    /**
     * 采纳回答
     */
    Result<Void> acceptAnswer(Long answerId, Long userId);

    /**
     * 获取求助的回答列表
     */
    Result<Page<HelpAnswerVO>> getAnswers(Long helpId, Integer pageNum, Integer pageSize);

    /**
     * 获取我的求助
     */
    Result<Page<HelpVO>> getMyHelps(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取我的回答
     */
    Result<Page<HelpAnswerVO>> getMyAnswers(Long userId, Integer pageNum, Integer pageSize);
}

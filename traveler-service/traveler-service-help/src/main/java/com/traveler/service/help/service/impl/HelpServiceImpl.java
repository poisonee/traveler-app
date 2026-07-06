package com.traveler.service.help.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.common.core.BizException;
import com.traveler.common.core.ErrorCode;
import com.traveler.common.core.Result;
import com.traveler.service.help.dto.*;
import com.traveler.service.help.entity.HelpAnswer;
import com.traveler.service.help.entity.HelpRequest;
import com.traveler.service.help.mapper.HelpAnswerMapper;
import com.traveler.service.help.mapper.HelpRequestMapper;
import com.traveler.service.help.service.HelpService;
import com.traveler.service.help.vo.HelpAnswerVO;
import com.traveler.service.help.vo.HelpVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HelpServiceImpl implements HelpService {

    private final HelpRequestMapper helpRequestMapper;
    private final HelpAnswerMapper helpAnswerMapper;

    @Override
    @Transactional
    public Result<Long> createHelp(HelpCreateDTO dto, Long userId) {
        log.info("创建求助, userId={}, dto={}", userId, dto);

        HelpRequest helpRequest = new HelpRequest();
        BeanUtils.copyProperties(dto, helpRequest);
        helpRequest.setUserId(userId);
        helpRequest.setStatus(0);

        helpRequestMapper.insert(helpRequest);
        log.info("求助创建成功, id={}", helpRequest.getId());
        return Result.success(helpRequest.getId());
    }

    @Override
    public Result<HelpVO> getHelpById(Long id) {
        log.info("获取求助详情, id={}", id);

        HelpRequest helpRequest = helpRequestMapper.selectById(id);
        if (helpRequest == null) {
            throw new BizException(ErrorCode.HELP_NOT_FOUND);
        }

        HelpVO vo = new HelpVO();
        BeanUtils.copyProperties(helpRequest, vo);
        return Result.success(vo);
    }

    @Override
    public Result<Page<HelpVO>> getHelps(HelpQueryDTO query) {
        log.info("分页查询求助, query={}", query);

        Page<HelpRequest> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<HelpVO> iPage = helpRequestMapper.selectPageVo(page, query);

        Page<HelpVO> voPage = new Page<>();
        BeanUtils.copyProperties(iPage, voPage, "records");
        if (iPage != null && iPage.getRecords() != null) {
            voPage.setRecords(iPage.getRecords());
        }
        return Result.success(voPage);
    }

    @Override
    @Transactional
    public Result<Void> closeHelp(Long id, Long userId) {
        log.info("关闭求助, id={}, userId={}", id, userId);

        HelpRequest helpRequest = helpRequestMapper.selectById(id);
        if (helpRequest == null) {
            throw new BizException(ErrorCode.HELP_NOT_FOUND);
        }

        if (!helpRequest.getUserId().equals(userId)) {
            log.warn("非求助发起人尝试关闭求助, id={}, userId={}", id, userId);
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        LambdaUpdateWrapper<HelpRequest> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(HelpRequest::getId, id).set(HelpRequest::getStatus, 1);
        helpRequestMapper.update(null, wrapper);

        log.info("求助关闭成功, id={}", id);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Long> createAnswer(HelpAnswerCreateDTO dto, Long userId) {
        log.info("创建回答, userId={}, dto={}", userId, dto);

        HelpRequest helpRequest = helpRequestMapper.selectById(dto.getHelpId());
        if (helpRequest == null) {
            throw new BizException(ErrorCode.HELP_NOT_FOUND);
        }

        if (helpRequest.getStatus() != null && helpRequest.getStatus() == 1) {
            throw new BizException(ErrorCode.HELP_ALREADY_SOLVED);
        }

        HelpAnswer answer = new HelpAnswer();
        answer.setHelpId(dto.getHelpId());
        answer.setUserId(userId);
        answer.setContent(dto.getContent());

        helpAnswerMapper.insert(answer);
        log.info("回答创建成功, id={}", answer.getId());
        return Result.success(answer.getId());
    }

    @Override
    @Transactional
    public Result<Void> acceptAnswer(Long answerId, Long userId) {
        log.info("采纳回答, answerId={}, userId={}", answerId, userId);

        HelpAnswer answer = helpAnswerMapper.selectById(answerId);
        if (answer == null) {
            throw new BizException(ErrorCode.ANSWER_NOT_FOUND);
        }

        HelpRequest helpRequest = helpRequestMapper.selectById(answer.getHelpId());
        if (helpRequest == null) {
            throw new BizException(ErrorCode.HELP_NOT_FOUND);
        }

        if (!helpRequest.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        if (helpRequest.getStatus() != null && helpRequest.getStatus() == 1) {
            throw new BizException(ErrorCode.HELP_ALREADY_SOLVED);
        }

        LambdaUpdateWrapper<HelpRequest> helpWrapper = new LambdaUpdateWrapper<>();
        helpWrapper.eq(HelpRequest::getId, helpRequest.getId())
                .set(HelpRequest::getStatus, 1)
                .set(HelpRequest::getSolvedUserId, userId)
                .set(HelpRequest::getSolvedTime, LocalDateTime.now());
        helpRequestMapper.update(null, helpWrapper);

        log.info("采纳回答成功, helpId={}, answerId={}", helpRequest.getId(), answerId);
        return Result.success();
    }

    @Override
    public Result<Page<HelpAnswerVO>> getAnswers(Long helpId, Integer pageNum, Integer pageSize) {
        log.info("获取求助回答列表, helpId={}", helpId);

        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        Page<HelpAnswer> page = new Page<>(pageNum, pageSize);
        IPage<HelpAnswerVO> iPage = helpAnswerMapper.selectByHelpId(page, helpId);

        Page<HelpAnswerVO> voPage = new Page<>();
        BeanUtils.copyProperties(iPage, voPage, "records");
        if (iPage != null && iPage.getRecords() != null) {
            voPage.setRecords(iPage.getRecords());
        }
        return Result.success(voPage);
    }

    @Override
    public Result<Page<HelpVO>> getMyHelps(Long userId, Integer pageNum, Integer pageSize) {
        log.info("获取我的求助, userId={}", userId);

        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        Page<HelpRequest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<HelpRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpRequest::getUserId, userId).orderByDesc(HelpRequest::getCreatedAt);

        IPage<HelpRequest> iPage = helpRequestMapper.selectPage(page, wrapper);

        Page<HelpVO> voPage = new Page<>();
        BeanUtils.copyProperties(iPage, voPage, "records");
        List<HelpVO> voList = iPage.getRecords().stream().map(help -> {
            HelpVO vo = new HelpVO();
            BeanUtils.copyProperties(help, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return Result.success(voPage);
    }

    @Override
    public Result<Page<HelpAnswerVO>> getMyAnswers(Long userId, Integer pageNum, Integer pageSize) {
        log.info("获取我的回答, userId={}", userId);

        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;

        Page<HelpAnswer> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<HelpAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpAnswer::getUserId, userId).orderByDesc(HelpAnswer::getCreatedAt);

        IPage<HelpAnswer> iPage = helpAnswerMapper.selectPage(page, wrapper);

        Page<HelpAnswerVO> voPage = new Page<>();
        BeanUtils.copyProperties(iPage, voPage, "records");
        List<HelpAnswerVO> voList = iPage.getRecords().stream().map(answer -> {
            HelpAnswerVO vo = new HelpAnswerVO();
            BeanUtils.copyProperties(answer, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return Result.success(voPage);
    }
}

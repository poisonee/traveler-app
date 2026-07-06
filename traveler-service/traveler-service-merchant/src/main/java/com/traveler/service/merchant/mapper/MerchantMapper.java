package com.traveler.service.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.traveler.service.merchant.entity.Merchant;
import com.traveler.service.merchant.dto.MerchantQueryDTO;
import com.traveler.service.merchant.vo.MerchantVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商家Mapper接口
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {

    /**
     * 分页查询商家
     */
    IPage<MerchantVO> selectPageVo(Page<Merchant> page, @Param("query") MerchantQueryDTO query);
}

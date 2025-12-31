package com.wordmaster.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordmaster.entity.Word;
import org.apache.ibatis.annotations.Mapper;

/**
 * 单词 Mapper
 */
@Mapper
public interface WordMapper extends BaseMapper<Word> {
}


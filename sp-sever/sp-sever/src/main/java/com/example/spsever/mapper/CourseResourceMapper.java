package com.example.spsever.mapper;


import com.example.spsever.domain.CourseResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 28976
* @description 针对表【course_resource】的数据库操作Mapper
* @createDate 2025-07-04 15:29:07
* @Entity
*/
@Mapper
public interface CourseResourceMapper {

    int deleteByPrimaryKey(Long id);

    int insert(CourseResource record);

    int insertSelective(CourseResource record);

    CourseResource selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(CourseResource record);

    int updateByPrimaryKey(CourseResource record);
    List<String> selectUrlByCourseIdAndType(@Param("courseId") Integer courseId, @Param("type") String type);
    void  insertResource(@Param("courseId") Integer courseId, @Param("url") String url, @Param("type") String type);

}

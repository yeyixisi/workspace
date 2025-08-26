package com.example.spsever.mapper;


import com.example.spsever.dto.JobDTO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface JobMapper {
    void addJob(String title, String description, LocalDateTime deadline, Integer courseId,String url);
    List<JobDTO> getJobs(List<Integer> courseId);
}

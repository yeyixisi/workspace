package com.example.spsever.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

//import java.util.Date;
@Data
public class Course {
    private Integer courseId;
    private Integer teacherId;
    private String name;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String startTimeISO;
    private String endTimeISO;
    public String getFormattedStartTime() {
        if (this.startTime == null) return null;
        return startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
    }
    public String getFormattedEndTime() {
        if (this.endTime == null) return null;
        return endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
    }
}

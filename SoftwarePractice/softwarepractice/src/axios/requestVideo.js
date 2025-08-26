import instance from "./instance";

export const listCourseVideos = (courseId) => {
    return instance({
        url: "/video/list",
        method: "post",
        data: { courseId }
    });
};

export const uploadCourseVideo = (formData) => {
    return instance({
        url: "/video/upload",
        method: "post",
        headers: {
            "Content-Type": "multipart/form-data"
        },
        data: formData
    });
};

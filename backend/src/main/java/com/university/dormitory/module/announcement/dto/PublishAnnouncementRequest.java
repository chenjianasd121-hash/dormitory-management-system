package com.university.dormitory.module.announcement.dto;import jakarta.validation.constraints.Size;public record PublishAnnouncementRequest(@Size(max=500)String note){}

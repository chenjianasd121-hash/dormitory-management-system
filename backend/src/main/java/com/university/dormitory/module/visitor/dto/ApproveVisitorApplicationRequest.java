package com.university.dormitory.module.visitor.dto;import jakarta.validation.constraints.Size;public record ApproveVisitorApplicationRequest(@Size(max=500)String note){}

package com.university.dormitory.module.repair.dto;import jakarta.validation.constraints.Size;public record AcceptRepairOrderRequest(@Size(max=500)String note){}

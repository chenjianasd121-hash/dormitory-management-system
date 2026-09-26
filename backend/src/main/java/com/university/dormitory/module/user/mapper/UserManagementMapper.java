package com.university.dormitory.module.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UserManagementMapper {
    IPage<StudentListRow> pageStudents(Page<StudentListRow> page, @Param("keyword") String keyword,
            @Param("enabled") Boolean enabled, @Param("buildingIds") List<Long> buildingIds,
            @Param("restrictBuildings") boolean restrictBuildings);
    IPage<ManagerListRow> pageManagers(Page<ManagerListRow> page, @Param("keyword") String keyword,
            @Param("enabled") Boolean enabled);
    StudentListRow findStudentByUserId(@Param("userId") Long userId);
    int assignRole(@Param("userId") Long userId, @Param("roleCode") String roleCode,
            @Param("createdAt") LocalDateTime createdAt);
    int deleteBuildingAssignments(@Param("managerUserId") Long managerUserId);
    int insertBuildingAssignment(@Param("managerUserId") Long managerUserId,
            @Param("buildingId") Long buildingId, @Param("createdAt") LocalDateTime createdAt,
            @Param("createdBy") Long createdBy);
    long countExistingBuildings(@Param("buildingIds") List<Long> buildingIds);
    List<RoleRow> listRoles();
    List<PermissionRow> listPermissions();
    record RoleRow(Long id, String code, String name, String dataScope, Boolean enabled, Long memberCount) {}
    record PermissionRow(Long id, String code, String name, String moduleCode) {}
}

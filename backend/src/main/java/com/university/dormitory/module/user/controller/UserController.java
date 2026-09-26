package com.university.dormitory.module.user.controller;

import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.api.IdVO;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.security.TraceContext;
import com.university.dormitory.module.user.dto.CreateManagerRequest;
import com.university.dormitory.module.user.dto.CreateStudentRequest;
import com.university.dormitory.module.user.dto.ResetStudentPasswordRequest;
import com.university.dormitory.module.user.dto.UpdateBuildingAssignmentsRequest;
import com.university.dormitory.module.user.dto.UpdateOwnProfileRequest;
import com.university.dormitory.module.user.dto.UpdateUserRequest;
import com.university.dormitory.module.user.dto.UserQuery;
import com.university.dormitory.module.user.service.UserManagementService;
import com.university.dormitory.module.user.vo.ManagerVO;
import com.university.dormitory.module.user.vo.PermissionVO;
import com.university.dormitory.module.user.vo.RoleVO;
import com.university.dormitory.module.user.vo.StudentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Validated
@Tag(name="用户与权限")
public class UserController {
    private final UserManagementService service;
    private final TraceContext trace;
    public UserController(UserManagementService service,TraceContext trace){this.service=service;this.trace=trace;}

    @GetMapping("/students") @PreAuthorize("@permissionChecker.has('user:student:view')")
    @Operation(summary="分页查询学生")
    public ApiResponse<PageResponse<StudentVO>> students(@Valid UserQuery query,@AuthenticationPrincipal DormitoryPrincipal current){return ApiResponse.success(service.pageStudents(query,current),trace.traceId());}

    @GetMapping("/students/current") @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary="获取当前学生档案")
    public ApiResponse<StudentVO> currentStudent(@AuthenticationPrincipal DormitoryPrincipal current){return ApiResponse.success(service.currentStudent(current),trace.traceId());}

    @PostMapping("/students") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("@permissionChecker.has('user:student:manage')")
    @Operation(summary="创建学生账号")
    public ApiResponse<IdVO> createStudent(@Valid @RequestBody CreateStudentRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){return ApiResponse.success(service.createStudent(body,current,request),trace.traceId());}

    @PostMapping("/students/{id}/reset-password") @PreAuthorize("@permissionChecker.has('user:student:manage')")
    @Operation(summary="重置学生初始密码并使现有会话失效")
    public ApiResponse<Void> resetStudentPassword(@PathVariable @Positive Long id,@Valid @RequestBody ResetStudentPasswordRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){service.resetStudentPassword(id,body,current,request);return ApiResponse.success(null,trace.traceId());}

    @PatchMapping("/students/current") @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary="更新当前学生联系方式")
    public ApiResponse<Void> updateOwn(@Valid @RequestBody UpdateOwnProfileRequest body,@AuthenticationPrincipal DormitoryPrincipal current){service.updateOwnProfile(body,current);return ApiResponse.success(null,trace.traceId());}

    @PatchMapping("/students/{id}") @PreAuthorize("@permissionChecker.has('user:student:manage')")
    @Operation(summary="更新学生账号")
    public ApiResponse<Void> updateStudent(@PathVariable @Positive Long id,@Valid @RequestBody UpdateUserRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){service.updateUser(id,body,current,request);return ApiResponse.success(null,trace.traceId());}

    @GetMapping("/dorm-managers") @PreAuthorize("@permissionChecker.has('user:manager:view')")
    @Operation(summary="分页查询宿管员")
    public ApiResponse<PageResponse<ManagerVO>> managers(@Valid UserQuery query){return ApiResponse.success(service.pageManagers(query),trace.traceId());}

    @PostMapping("/dorm-managers") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("@permissionChecker.has('user:manager:manage')")
    @Operation(summary="创建宿管员账号")
    public ApiResponse<IdVO> createManager(@Valid @RequestBody CreateManagerRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){return ApiResponse.success(service.createManager(body,current,request),trace.traceId());}

    @PatchMapping("/dorm-managers/{id}") @PreAuthorize("@permissionChecker.has('user:manager:manage')")
    @Operation(summary="更新宿管员账号")
    public ApiResponse<Void> updateManager(@PathVariable @Positive Long id,@Valid @RequestBody UpdateUserRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){service.updateUser(id,body,current,request);return ApiResponse.success(null,trace.traceId());}

    @PutMapping("/dorm-managers/{id}/building-assignments") @PreAuthorize("@permissionChecker.has('user:manager:manage')")
    @Operation(summary="替换宿管员楼栋授权")
    public ApiResponse<Void> assignments(@PathVariable @Positive Long id,@Valid @RequestBody UpdateBuildingAssignmentsRequest body,@AuthenticationPrincipal DormitoryPrincipal current,HttpServletRequest request){service.updateAssignments(id,body,current,request);return ApiResponse.success(null,trace.traceId());}

    @GetMapping("/roles") @PreAuthorize("@permissionChecker.has('user:role:view')")
    public ApiResponse<List<RoleVO>> roles(){return ApiResponse.success(service.roles(),trace.traceId());}
    @GetMapping("/permissions") @PreAuthorize("@permissionChecker.has('user:role:view')")
    public ApiResponse<List<PermissionVO>> permissions(){return ApiResponse.success(service.permissions(),trace.traceId());}
}

package com.university.dormitory.module.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.common.api.IdVO;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.user.dto.CreateManagerRequest;
import com.university.dormitory.module.user.dto.CreateStudentRequest;
import com.university.dormitory.module.user.dto.ResetStudentPasswordRequest;
import com.university.dormitory.module.user.dto.UpdateBuildingAssignmentsRequest;
import com.university.dormitory.module.user.dto.UpdateOwnProfileRequest;
import com.university.dormitory.module.user.dto.UpdateUserRequest;
import com.university.dormitory.module.user.dto.UserQuery;
import com.university.dormitory.module.user.entity.ManagerProfileEntity;
import com.university.dormitory.module.user.entity.StudentProfileEntity;
import com.university.dormitory.module.user.entity.UserEntity;
import com.university.dormitory.module.user.mapper.ManagerListRow;
import com.university.dormitory.module.user.mapper.ManagerProfileMapper;
import com.university.dormitory.module.user.mapper.StudentListRow;
import com.university.dormitory.module.user.mapper.StudentProfileMapper;
import com.university.dormitory.module.user.mapper.UserManagementMapper;
import com.university.dormitory.module.user.mapper.UserMapper;
import com.university.dormitory.module.user.vo.ManagerVO;
import com.university.dormitory.module.user.vo.PermissionVO;
import com.university.dormitory.module.user.vo.RoleVO;
import com.university.dormitory.module.user.vo.StudentVO;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {
    private final UserMapper userMapper;
    private final StudentProfileMapper studentMapper;
    private final ManagerProfileMapper managerMapper;
    private final UserManagementMapper queryMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final BusinessTime time;

    public UserManagementService(UserMapper userMapper, StudentProfileMapper studentMapper,
                                 ManagerProfileMapper managerMapper, UserManagementMapper queryMapper,
                                 PasswordEncoder passwordEncoder, AuditService auditService, BusinessTime time) {
        this.userMapper=userMapper; this.studentMapper=studentMapper; this.managerMapper=managerMapper;
        this.queryMapper=queryMapper; this.passwordEncoder=passwordEncoder; this.auditService=auditService; this.time=time;
    }

    public PageResponse<StudentVO> pageStudents(UserQuery query, DormitoryPrincipal current) {
        boolean restricted=current.hasRole("DORM_MANAGER") && !current.hasRole("ADMIN");
        if (restricted && current.buildingIds().isEmpty()) {
            return new PageResponse<>(List.of(), query.getPage(), query.getSize(), 0, 0);
        }
        Page<StudentListRow> page=new Page<>(query.getPage(),query.getSize());
        IPage<StudentListRow> result=queryMapper.pageStudents(page,escapeLike(query.getKeyword()),status(query.getStatus()),
                List.copyOf(current.buildingIds()),restricted);
        List<StudentVO> records=result.getRecords().stream().map(this::studentVO).toList();
        return PageResponse.from(result,records);
    }

    public StudentVO currentStudent(DormitoryPrincipal current) {
        StudentListRow row=queryMapper.findStudentByUserId(current.userId());
        if(row==null) throw new BusinessException(ErrorCode.USER_40401);
        return studentVO(row,false);
    }

    public PageResponse<ManagerVO> pageManagers(UserQuery query) {
        Page<ManagerListRow> page=new Page<>(query.getPage(),query.getSize());
        IPage<ManagerListRow> result=queryMapper.pageManagers(page,escapeLike(query.getKeyword()),status(query.getStatus()));
        List<ManagerVO> records=result.getRecords().stream().map(this::managerVO).toList();
        return PageResponse.from(result,records);
    }

    public List<RoleVO> roles() {
        return queryMapper.listRoles().stream().map(r->new RoleVO(String.valueOf(r.id()),r.code(),r.name(),r.dataScope(),r.enabled(),r.memberCount())).toList();
    }

    public List<PermissionVO> permissions() {
        return queryMapper.listPermissions().stream().map(p->new PermissionVO(String.valueOf(p.id()),p.code(),p.name(),p.moduleCode())).toList();
    }

    @Transactional(rollbackFor=Exception.class)
    public IdVO createStudent(CreateStudentRequest request,DormitoryPrincipal current,HttpServletRequest servletRequest){
        UserEntity user=newUser(request.studentNo().trim(),request.displayName().trim(),request.phone(),request.initialPassword());
        try {
            userMapper.insert(user);
            StudentProfileEntity profile=new StudentProfileEntity(); profile.setUserId(user.getId());
            profile.setStudentNo(request.studentNo().trim()); profile.setCollege(request.college().trim());
            profile.setMajorClass(request.majorClass().trim()); studentMapper.insert(profile);
            if(queryMapper.assignRole(user.getId(),"STUDENT",time.localNow())!=1) throw new IllegalStateException("role assignment failed");
        } catch(DuplicateKeyException exception){ throw new BusinessException(ErrorCode.USER_40901); }
        auditService.record(current,"USER_STUDENT_CREATED","USER",String.valueOf(user.getId()),"SUCCESS","创建学生账号",servletRequest);
        return IdVO.of(user.getId());
    }

    @Transactional(rollbackFor=Exception.class)
    public void resetStudentPassword(Long id,ResetStudentPasswordRequest request,DormitoryPrincipal current,HttpServletRequest servletRequest){
        UserEntity user=userMapper.selectById(id);
        if(user==null||!userSecurityRoles(id).contains("STUDENT"))throw new BusinessException(ErrorCode.USER_40401);
        user.setPasswordHash(passwordEncoder.encode(request.initialPassword()));
        user.setMustChangePassword(true);
        user.setSecurityVersion(user.getSecurityVersion()+1);
        if(userMapper.updateById(user)!=1)throw new BusinessException(ErrorCode.COMMON_40901);
        auditService.record(current,"USER_STUDENT_PASSWORD_RESET","USER",String.valueOf(id),"SUCCESS","重置学生初始密码",servletRequest);
    }

    @Transactional(rollbackFor=Exception.class)
    public IdVO createManager(CreateManagerRequest request,DormitoryPrincipal current,HttpServletRequest servletRequest){
        UserEntity user=newUser(request.username().trim(),request.displayName().trim(),request.phone(),request.initialPassword());
        try {
            userMapper.insert(user);
            ManagerProfileEntity profile=new ManagerProfileEntity(); profile.setUserId(user.getId());
            profile.setJobNo(request.jobNo().trim()); profile.setShiftName(request.shiftName().trim()); managerMapper.insert(profile);
            if(queryMapper.assignRole(user.getId(),"DORM_MANAGER",time.localNow())!=1) throw new IllegalStateException("role assignment failed");
        } catch(DuplicateKeyException exception){ throw new BusinessException(ErrorCode.USER_40901); }
        auditService.record(current,"USER_MANAGER_CREATED","USER",String.valueOf(user.getId()),"SUCCESS","创建宿管员账号",servletRequest);
        return IdVO.of(user.getId());
    }

    @Transactional(rollbackFor=Exception.class)
    public void updateUser(Long id,UpdateUserRequest request,DormitoryPrincipal current,HttpServletRequest servletRequest){
        UserEntity user=userMapper.selectById(id); if(user==null) throw new BusinessException(ErrorCode.USER_40401);
        user.setDisplayName(request.displayName().trim()); user.setPhone(request.phone());
        if(request.enabled()!=Boolean.TRUE.equals(user.getEnabled())) user.setSecurityVersion(user.getSecurityVersion()+1);
        user.setEnabled(request.enabled()); user.setVersion(request.version());
        if(userMapper.updateById(user)!=1) throw new BusinessException(ErrorCode.COMMON_40901);
        auditService.record(current,"USER_UPDATED","USER",String.valueOf(id),"SUCCESS","更新用户状态或资料",servletRequest);
    }

    @Transactional(rollbackFor=Exception.class)
    public void updateOwnProfile(UpdateOwnProfileRequest request,DormitoryPrincipal current){
        UserEntity user=userMapper.selectById(current.userId()); if(user==null) throw new BusinessException(ErrorCode.USER_40401);
        user.setPhone(request.phone()); user.setEmergencyContact(request.emergencyContact().trim());
        if(userMapper.updateById(user)!=1) throw new BusinessException(ErrorCode.COMMON_40901);
    }

    @Transactional(rollbackFor=Exception.class)
    public void updateAssignments(Long managerId,UpdateBuildingAssignmentsRequest request,DormitoryPrincipal current,HttpServletRequest servletRequest){
        if(queryMapper.countExistingBuildings(request.buildingIds())!=request.buildingIds().stream().distinct().count())
            throw new BusinessException(ErrorCode.DORM_40401);
        if(!userSecurityRoles(managerId).contains("DORM_MANAGER")) throw new BusinessException(ErrorCode.USER_40401);
        queryMapper.deleteBuildingAssignments(managerId);
        for(Long buildingId:request.buildingIds().stream().distinct().toList())
            queryMapper.insertBuildingAssignment(managerId,buildingId,time.localNow(),current.userId());
        UserEntity manager=userMapper.selectById(managerId); manager.setSecurityVersion(manager.getSecurityVersion()+1); userMapper.updateById(manager);
        auditService.record(current,"USER_MANAGER_BUILDINGS_UPDATED","USER",String.valueOf(managerId),"SUCCESS","更新宿管员楼栋授权",servletRequest);
    }

    private List<String> userSecurityRoles(Long id){return userMapper.listRoleCodes(id);}
    private UserEntity newUser(String username,String name,String phone,String password){
        UserEntity user=new UserEntity(); user.setUsername(username); user.setDisplayName(name); user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password)); user.setEnabled(true); user.setMustChangePassword(true); user.setSecurityVersion(1); return user;
    }
    private StudentVO studentVO(StudentListRow r){return studentVO(r,true);}
    private StudentVO studentVO(StudentListRow r,boolean mask){return new StudentVO(String.valueOf(r.getId()),r.getStudentNo(),r.getName(),r.getCollege(),r.getMajorClass(),r.getRoom(),mask?maskPhone(r.getPhone()):r.getPhone(),mask?null:r.getEmergencyContact(),Boolean.TRUE.equals(r.getEnabled())?"ACTIVE":"INACTIVE",r.getVersion());}
    private ManagerVO managerVO(ManagerListRow r){return new ManagerVO(String.valueOf(r.getId()),r.getJobNo(),r.getName(),r.getBuildings(),r.getShiftName(),maskPhone(r.getPhone()),Boolean.TRUE.equals(r.getEnabled())?"ACTIVE":"INACTIVE",r.getVersion());}
    private String maskPhone(String v){return v==null||v.length()<7?"--":v.substring(0,3)+"****"+v.substring(v.length()-4);}
    private Boolean status(String v){if(v==null||v.isBlank())return null; return "ACTIVE".equals(v);}
    private String escapeLike(String value){if(value==null||value.isBlank())return null; String v=value.trim(); if(v.length()>80)throw new BusinessException(ErrorCode.COMMON_40001); return v.replace("\\","\\\\").replace("%","\\%").replace("_","\\_");}
}

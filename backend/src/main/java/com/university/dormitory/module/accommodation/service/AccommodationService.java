package com.university.dormitory.module.accommodation.service;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.common.api.IdVO;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.common.util.BusinessTime;
import com.university.dormitory.module.accommodation.assembler.AccommodationAssembler;
import com.university.dormitory.module.accommodation.dto.AccommodationQuery;
import com.university.dormitory.module.accommodation.dto.ApproveAccommodationApplicationRequest;
import com.university.dormitory.module.accommodation.dto.CreateAccommodationApplicationRequest;
import com.university.dormitory.module.accommodation.dto.RejectAccommodationApplicationRequest;
import com.university.dormitory.module.accommodation.dto.WithdrawAccommodationApplicationRequest;
import com.university.dormitory.module.accommodation.entity.AccommodationApplicationEntity;
import com.university.dormitory.module.accommodation.entity.AccommodationRecordEntity;
import com.university.dormitory.module.accommodation.enums.AccommodationApplicationType;
import com.university.dormitory.module.accommodation.mapper.AccommodationApplicationMapper;
import com.university.dormitory.module.accommodation.mapper.AccommodationApplicationRow;
import com.university.dormitory.module.accommodation.mapper.AccommodationRecordMapper;
import com.university.dormitory.module.accommodation.mapper.AccommodationRecordRow;
import com.university.dormitory.module.accommodation.vo.AccommodationApplicationVO;
import com.university.dormitory.module.accommodation.vo.AccommodationRecordVO;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.dorm.service.DormService;
import com.university.dormitory.module.dorm.service.DormService.AllocationBed;

import jakarta.servlet.http.HttpServletRequest;
@Service public class AccommodationService {
 private static final DateTimeFormatter NUMBER_TIME=DateTimeFormatter.ofPattern("yyyyMMddHHmmss");private final SecureRandom random=new SecureRandom();
 private final AccommodationRecordMapper records;private final AccommodationApplicationMapper applications;private final DormService dorm;private final AccommodationAssembler assembler;private final AuditService audit;private final BusinessTime time;
 public AccommodationService(AccommodationRecordMapper records,AccommodationApplicationMapper applications,DormService dorm,AccommodationAssembler assembler,AuditService audit,BusinessTime time){this.records=records;this.applications=applications;this.dorm=dorm;this.assembler=assembler;this.audit=audit;this.time=time;}
 public PageResponse<AccommodationRecordVO> pageRecords(AccommodationQuery q,DormitoryPrincipal p){if(q.getStatus()!=null&&!Set.of("ACTIVE","ENDED").contains(q.getStatus()))throw new BusinessException(ErrorCode.COMMON_40001);boolean self=p.hasRole("STUDENT")&&!p.hasRole("ADMIN");boolean restricted=managerRestricted(p);if(restricted&&p.buildingIds().isEmpty())return empty(q);Page<AccommodationRecordRow> page=new Page<>(q.getPage(),q.getSize());IPage<AccommodationRecordRow> result=records.pageView(page,self?p.userId():null,escape(q.getKeyword()),List.copyOf(p.buildingIds()),restricted);return PageResponse.from(result,result.getRecords().stream().map(assembler::record).toList());}
 public AccommodationRecordVO current(DormitoryPrincipal p){AccommodationRecordRow row=records.findCurrentView(p.userId());return row==null?null:assembler.record(row);}
 public Long currentRoomId(Long studentId){AccommodationRecordEntity active=records.selectActiveByStudent(studentId);if(active==null)throw new BusinessException(ErrorCode.ACCOMMODATION_40401,"当前没有有效住宿");return dorm.requireBedContext(active.getBedId()).roomId();}
 public Long currentBuildingId(Long studentId){AccommodationRecordEntity active=records.selectActiveByStudent(studentId);if(active==null)throw new BusinessException(ErrorCode.ACCOMMODATION_40401,"当前没有有效住宿");return dorm.requireBedContext(active.getBedId()).buildingId();}
 public Long findCurrentBuildingId(Long studentId){AccommodationRecordEntity active=records.selectActiveByStudent(studentId);return active==null?null:dorm.requireBedContext(active.getBedId()).buildingId();}
 public PageResponse<AccommodationApplicationVO> pageApplications(AccommodationQuery q,DormitoryPrincipal p){boolean self=p.hasRole("STUDENT")&&!p.hasRole("ADMIN");boolean restricted=managerRestricted(p);if(restricted&&p.buildingIds().isEmpty())return empty(q);Page<AccommodationApplicationRow> page=new Page<>(q.getPage(),q.getSize());IPage<AccommodationApplicationRow> result=applications.pageView(page,self?p.userId():null,q.getStatus(),q.getApplicationType(),escape(q.getKeyword()),List.copyOf(p.buildingIds()),restricted);return PageResponse.from(result,result.getRecords().stream().map(assembler::application).toList());}
 @Transactional(rollbackFor=Exception.class) public IdVO create(CreateAccommodationApplicationRequest r,DormitoryPrincipal p,HttpServletRequest request){
  AccommodationRecordEntity active=records.selectActiveByStudent(p.userId());AccommodationStateMachine.validateSubmission(r.applicationType(),active!=null);validateCreateFields(r);AccommodationApplicationEntity existing=applications.findByClientRequest(p.userId(),r.clientRequestId());if(existing!=null){if(same(existing,r))return IdVO.of(existing.getId());throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"幂等请求标识已用于不同申请");}if(applications.countSubmitted(p.userId(),r.applicationType().name())>0)throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"已有同类型申请正在审核");
  AccommodationApplicationEntity e=new AccommodationApplicationEntity();e.setRequestNo(number());e.setClientRequestId(r.clientRequestId());e.setStudentUserId(p.userId());e.setApplicationType(r.applicationType().name());e.setDesiredCampus(trim(r.desiredCampus()));e.setDesiredBuildingId(r.desiredBuildingId());e.setDesiredRoomType(trim(r.desiredRoomType()));e.setPlannedDate(r.plannedDate());e.setReason(trim(r.reason()));e.setStatus("SUBMITTED");
  try{applications.insert(e);}catch(DuplicateKeyException ex){throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"申请重复提交");}audit.record(p,"ACCOMMODATION_APPLICATION_CREATED","ACCOMMODATION_APPLICATION",String.valueOf(e.getId()),"SUCCESS","提交"+r.applicationType().name()+"申请",request);return IdVO.of(e.getId());}
 @Transactional(rollbackFor=Exception.class) public void approve(Long id,ApproveAccommodationApplicationRequest r,DormitoryPrincipal p,HttpServletRequest request){
  AccommodationApplicationEntity app=lockApplication(id);AccommodationStateMachine.requireSubmitted(app.getStatus());AccommodationApplicationType type=AccommodationApplicationType.valueOf(app.getApplicationType());AccommodationRecordEntity active=records.selectActiveByStudentForUpdate(app.getStudentUserId());AccommodationStateMachine.validateSubmission(type,active!=null);assertScope(app,active,p);
  if(AccommodationStateMachine.requiresBed(type)){if(r.bedId()==null)throw new BusinessException(ErrorCode.COMMON_40001,"审批入住或调宿必须选择床位");if(active!=null&&Objects.equals(active.getBedId(),r.bedId()))throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"目标床位不能是当前床位");List<Long> lockIds=new ArrayList<>();lockIds.add(r.bedId());if(active!=null)lockIds.add(active.getBedId());List<AllocationBed> locked=dorm.lockBeds(lockIds,p);AllocationBed target=find(locked,r.bedId());if(app.getDesiredBuildingId()!=null&&!Objects.equals(app.getDesiredBuildingId(),target.buildingId()))throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"所选床位不在意向楼栋");if(app.getDesiredRoomType()!=null&&!app.getDesiredRoomType().equals(target.roomType()))throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"所选床位房型与申请不符");if(active!=null){end(active,app.getPlannedDate(),"调宿申请"+app.getRequestNo());dorm.release(find(locked,active.getBedId()));}createActive(app.getStudentUserId(),r.bedId(),app.getPlannedDate());dorm.occupy(target);app.setAssignedBedId(r.bedId());
  }else{List<AllocationBed> locked=dorm.lockBeds(List.of(active.getBedId()),p);end(active,app.getPlannedDate(),"退宿申请"+app.getRequestNo());dorm.release(locked.get(0));}
  app.setStatus("APPROVED");app.setApproverUserId(p.userId());app.setDecisionReason(trim(r.remark()));app.setDecidedAt(time.localNow());if(applications.updateById(app)!=1)throw new BusinessException(ErrorCode.COMMON_40901);audit.record(p,"ACCOMMODATION_APPLICATION_APPROVED","ACCOMMODATION_APPLICATION",String.valueOf(id),"SUCCESS","审批通过并更新住宿与床位",request);
 }
 @Transactional(rollbackFor=Exception.class) public void reject(Long id,RejectAccommodationApplicationRequest r,DormitoryPrincipal p,HttpServletRequest request){AccommodationApplicationEntity app=lockApplication(id);AccommodationStateMachine.requireSubmitted(app.getStatus());AccommodationRecordEntity active=records.selectActiveByStudentForUpdate(app.getStudentUserId());assertScope(app,active,p);app.setStatus("REJECTED");app.setApproverUserId(p.userId());app.setDecisionReason(r.reason().trim());app.setDecidedAt(time.localNow());applications.updateById(app);audit.record(p,"ACCOMMODATION_APPLICATION_REJECTED","ACCOMMODATION_APPLICATION",String.valueOf(id),"SUCCESS","驳回住宿申请",request);}
 @Transactional(rollbackFor=Exception.class) public void withdraw(Long id,WithdrawAccommodationApplicationRequest r,DormitoryPrincipal p,HttpServletRequest request){AccommodationApplicationEntity app=lockApplication(id);if(!Objects.equals(app.getStudentUserId(),p.userId()))throw new BusinessException(ErrorCode.ACCOMMODATION_40401);AccommodationStateMachine.requireSubmitted(app.getStatus());app.setStatus("WITHDRAWN");app.setDecisionReason(r.reason().trim());app.setDecidedAt(time.localNow());applications.updateById(app);audit.record(p,"ACCOMMODATION_APPLICATION_WITHDRAWN","ACCOMMODATION_APPLICATION",String.valueOf(id),"SUCCESS","学生撤回住宿申请",request);}
 private void validateCreateFields(CreateAccommodationApplicationRequest r){if(r.applicationType()==AccommodationApplicationType.TRANSFER&&r.desiredBuildingId()==null)throw new BusinessException(ErrorCode.COMMON_40001,"调宿申请必须选择意向楼栋");if(r.applicationType()!=AccommodationApplicationType.CHECK_OUT&&(r.desiredRoomType()==null||r.desiredRoomType().isBlank()))throw new BusinessException(ErrorCode.COMMON_40001,"入住或调宿申请必须选择房型");}
 private AccommodationApplicationEntity lockApplication(Long id){AccommodationApplicationEntity e=applications.selectByIdForUpdate(id);if(e==null)throw new BusinessException(ErrorCode.ACCOMMODATION_40401);return e;}
 private void assertScope(AccommodationApplicationEntity app,AccommodationRecordEntity active,DormitoryPrincipal p){if(!managerRestricted(p))return;Long building=app.getDesiredBuildingId();if(building==null&&active!=null)building=dorm.requireBedContext(active.getBedId()).buildingId();if(building==null||!p.buildingIds().contains(building))throw new BusinessException(ErrorCode.ACCOMMODATION_40401);}
 private void createActive(Long student,Long bed,java.time.LocalDate date){AccommodationRecordEntity e=new AccommodationRecordEntity();e.setStudentUserId(student);e.setBedId(bed);e.setStatus("ACTIVE");e.setActiveFlag(1);e.setCheckInDate(date);try{records.insert(e);}catch(DuplicateKeyException ex){throw new BusinessException(ErrorCode.DORM_40901);}}
 private void end(AccommodationRecordEntity e,java.time.LocalDate date,String reason){e.setStatus("ENDED");e.setActiveFlag(null);e.setCheckOutDate(date);e.setEndReason(reason);if(records.updateById(e)!=1)throw new BusinessException(ErrorCode.COMMON_40901);}
 private AllocationBed find(List<AllocationBed> beds,Long id){return beds.stream().filter(b->b.id().equals(id)).findFirst().orElseThrow(()->new BusinessException(ErrorCode.DORM_40401));}
 private boolean managerRestricted(DormitoryPrincipal p){return p.hasRole("DORM_MANAGER")&&!p.hasRole("ADMIN");}
 private <T> PageResponse<T> empty(AccommodationQuery q){return new PageResponse<>(List.of(),q.getPage(),q.getSize(),0,0);}private String escape(String v){return v==null||v.isBlank()?null:v.trim().replace("\\","\\\\").replace("%","\\%").replace("_","\\_");}private String trim(String v){return v==null?null:v.trim();}
 private String number(){return "SQ"+NUMBER_TIME.format(time.localNow())+String.format("%04d",random.nextInt(10000));}
 private boolean same(AccommodationApplicationEntity e,CreateAccommodationApplicationRequest r){return e.getApplicationType().equals(r.applicationType().name())&&Objects.equals(e.getDesiredBuildingId(),r.desiredBuildingId())&&Objects.equals(e.getPlannedDate(),r.plannedDate())&&Objects.equals(e.getReason(),trim(r.reason()));}
}

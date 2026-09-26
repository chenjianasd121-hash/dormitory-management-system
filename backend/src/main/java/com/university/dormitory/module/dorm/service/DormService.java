package com.university.dormitory.module.dorm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.dormitory.common.api.IdVO;
import com.university.dormitory.common.api.PageResponse;
import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.common.error.ErrorCode;
import com.university.dormitory.common.security.DormitoryPrincipal;
import com.university.dormitory.module.audit.service.AuditService;
import com.university.dormitory.module.dorm.dto.CreateBedRequest;
import com.university.dormitory.module.dorm.dto.CreateBuildingRequest;
import com.university.dormitory.module.dorm.dto.CreateRoomRequest;
import com.university.dormitory.module.dorm.dto.DormQuery;
import com.university.dormitory.module.dorm.entity.BedEntity;
import com.university.dormitory.module.dorm.entity.BuildingEntity;
import com.university.dormitory.module.dorm.entity.RoomEntity;
import com.university.dormitory.module.dorm.mapper.BedMapper;
import com.university.dormitory.module.dorm.mapper.BuildingMapper;
import com.university.dormitory.module.dorm.mapper.RoomMapper;
import com.university.dormitory.module.dorm.vo.BedVO;
import com.university.dormitory.module.dorm.vo.BuildingVO;
import com.university.dormitory.module.dorm.vo.RoomVO;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Collection;
import java.util.Comparator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DormService {
 private final BuildingMapper buildings; private final RoomMapper rooms; private final BedMapper beds; private final AuditService audit;
 public DormService(BuildingMapper buildings,RoomMapper rooms,BedMapper beds,AuditService audit){this.buildings=buildings;this.rooms=rooms;this.beds=beds;this.audit=audit;}
 public PageResponse<BuildingVO> pageBuildings(DormQuery q,DormitoryPrincipal p){
  if(emptyRestricted(p))return empty(q); Page<BuildingVO> page=new Page<>(q.getPage(),q.getSize()); IPage<BuildingVO> result=buildings.pageView(page,escape(q.getKeyword()),List.copyOf(p.buildingIds()),restricted(p)); return PageResponse.from(result,result.getRecords());}
 public PageResponse<RoomVO> pageRooms(DormQuery q,DormitoryPrincipal p){
  assertRequestedScope(q.getBuildingId(),p); if(emptyRestricted(p))return empty(q); Page<RoomVO> page=new Page<>(q.getPage(),q.getSize()); IPage<RoomVO> result=rooms.pageView(page,escape(q.getKeyword()),q.getBuildingId(),List.copyOf(p.buildingIds()),restricted(p));return PageResponse.from(result,result.getRecords());}
 public PageResponse<BedVO> pageBeds(DormQuery q,DormitoryPrincipal p){
  assertRequestedScope(q.getBuildingId(),p); if(emptyRestricted(p))return empty(q); Page<BedVO> page=new Page<>(q.getPage(),q.getSize()); IPage<BedVO> result=beds.pageView(page,q.getRoomId(),q.getBuildingId(),q.getStatus(),List.copyOf(p.buildingIds()),restricted(p));return PageResponse.from(result,result.getRecords());}
 @Transactional(rollbackFor=Exception.class) public IdVO createBuilding(CreateBuildingRequest r,DormitoryPrincipal p,HttpServletRequest request){
  BuildingEntity e=new BuildingEntity();e.setCode(r.code().trim());e.setName(r.name().trim());e.setCampus(r.campus().trim());e.setFloorCount(r.floorCount());e.setManagerPhone(r.managerPhone());e.setEnabled(true);
  try{buildings.insert(e);}catch(DuplicateKeyException ex){throw new BusinessException(ErrorCode.COMMON_40901,"楼栋编码已存在");}
  audit.record(p,"DORM_BUILDING_CREATED","BUILDING",String.valueOf(e.getId()),"SUCCESS","创建楼栋",request);return IdVO.of(e.getId());}
 @Transactional(rollbackFor=Exception.class) public IdVO createRoom(CreateRoomRequest r,DormitoryPrincipal p,HttpServletRequest request){
  BuildingEntity b=buildings.selectById(r.buildingId());if(b==null)throw new BusinessException(ErrorCode.DORM_40401);
  RoomEntity e=new RoomEntity();e.setBuildingId(r.buildingId());e.setRoomNo(r.roomNo().trim());e.setFloorNo(r.floorNo());e.setRoomType(r.roomType().trim());e.setCapacity(r.capacity());e.setFacilities(r.facilities());e.setEnabled(true);
  try{rooms.insert(e);for(int i=1;i<=r.capacity();i++){BedEntity bed=new BedEntity();bed.setRoomId(e.getId());bed.setBedNo(String.valueOf(i));bed.setStatus("AVAILABLE");beds.insert(bed);}}catch(DuplicateKeyException ex){throw new BusinessException(ErrorCode.COMMON_40901,"房间号或床位号已存在");}
  audit.record(p,"DORM_ROOM_CREATED","ROOM",String.valueOf(e.getId()),"SUCCESS","创建房间及床位",request);return IdVO.of(e.getId());}
 @Transactional(rollbackFor=Exception.class) public IdVO createBed(CreateBedRequest r,DormitoryPrincipal p,HttpServletRequest request){
  RoomEntity room=rooms.selectById(r.roomId());if(room==null)throw new BusinessException(ErrorCode.DORM_40401);BedEntity e=new BedEntity();e.setRoomId(r.roomId());e.setBedNo(r.bedNo().trim());e.setStatus("AVAILABLE");
  try{beds.insert(e);}catch(DuplicateKeyException ex){throw new BusinessException(ErrorCode.COMMON_40901,"床位号已存在");}
  audit.record(p,"DORM_BED_CREATED","BED",String.valueOf(e.getId()),"SUCCESS","创建床位",request);return IdVO.of(e.getId());}
 public BedMapper.BedContext requireBedContext(Long id){BedMapper.BedContext c=beds.findContext(id);if(c==null)throw new BusinessException(ErrorCode.DORM_40401);return c;}
 public Long requireRoomBuilding(Long roomId){RoomEntity room=rooms.selectById(roomId);if(room==null)throw new BusinessException(ErrorCode.DORM_40401);return room.getBuildingId();}
 public List<AllocationBed> lockBeds(Collection<Long> ids,DormitoryPrincipal principal){return ids.stream().distinct().sorted(Comparator.naturalOrder()).map(id->{BedMapper.BedContext c=requireBedContext(id);assertBuildingAccess(c.buildingId(),principal);BedEntity e=beds.selectByIdForUpdate(id);if(e==null)throw new BusinessException(ErrorCode.DORM_40401);return new AllocationBed(e.getId(),e.getRoomId(),c.buildingId(),c.roomType(),e.getStatus(),e.getVersion());}).toList();}
 public void occupy(AllocationBed locked){if(!"AVAILABLE".equals(locked.status()))throw new BusinessException(ErrorCode.DORM_40901);BedEntity e=new BedEntity();e.setId(locked.id());e.setVersion(locked.version());e.setStatus("OCCUPIED");if(beds.updateById(e)!=1)throw new BusinessException(ErrorCode.DORM_40901);}
 public void release(AllocationBed locked){if(!"OCCUPIED".equals(locked.status()))throw new BusinessException(ErrorCode.DORM_40901);BedEntity e=new BedEntity();e.setId(locked.id());e.setVersion(locked.version());e.setStatus("AVAILABLE");if(beds.updateById(e)!=1)throw new BusinessException(ErrorCode.DORM_40901);}
 public record AllocationBed(Long id,Long roomId,Long buildingId,String roomType,String status,int version){}
 public void assertBuildingAccess(Long id,DormitoryPrincipal p){if(restricted(p)&&!p.buildingIds().contains(id))throw new BusinessException(ErrorCode.DORM_40401);}
 private void assertRequestedScope(Long id,DormitoryPrincipal p){if(id!=null)assertBuildingAccess(id,p);}
 private boolean restricted(DormitoryPrincipal p){return p.hasRole("DORM_MANAGER")&&!p.hasRole("ADMIN");}
 private boolean emptyRestricted(DormitoryPrincipal p){return restricted(p)&&p.buildingIds().isEmpty();}
 private <T> PageResponse<T> empty(DormQuery q){return new PageResponse<>(List.of(),q.getPage(),q.getSize(),0,0);}
 private String escape(String v){if(v==null||v.isBlank())return null;return v.trim().replace("\\","\\\\").replace("%","\\%").replace("_","\\_");}
}

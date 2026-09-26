package com.university.dormitory.module.accommodation.service;
import com.university.dormitory.common.error.*;import com.university.dormitory.module.accommodation.enums.AccommodationApplicationType;
public final class AccommodationStateMachine {private AccommodationStateMachine(){}
 public static void requireSubmitted(String status){if(!"SUBMITTED".equals(status))throw new BusinessException(ErrorCode.ACCOMMODATION_40901);}
 public static void validateSubmission(AccommodationApplicationType type,boolean hasActive){if(type==AccommodationApplicationType.CHECK_IN&&hasActive)throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"已有有效住宿，不能申请入住");if(type!=AccommodationApplicationType.CHECK_IN&&!hasActive)throw new BusinessException(ErrorCode.ACCOMMODATION_40901,"当前没有有效住宿");}
 public static boolean requiresBed(AccommodationApplicationType type){return type!=AccommodationApplicationType.CHECK_OUT;}
}

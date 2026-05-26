package com.larst.portal.mapper;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.dto.UserGetDto;
import com.larst.portal.models.Request;
import com.larst.portal.models.User;

public class Mapper {

    public static RequestGetDto mapToRequestGetDto(Request request) {
        return new RequestGetDto(
            request.getReferenceNumber(),
            request.getCategory().name(),
            request.getSubject(),
            request.getDescription(),
            request.getStatus().name(),
            request.getPriority(),
            request.getSubmittedAt()
        );
    }

    public static UserGetDto mapToUserGetDto(User user) {
        return new UserGetDto(
            user.getEmail(),
            user.getFullName(),
            user.getPhoneNumber(),
            user.getIsActive(),
            user.getCreatedAt()
        );
    }

}

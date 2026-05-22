package com.larst.portal.mapper;

import org.springframework.stereotype.Component;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.models.Request;

@Component
public class Mapper {

    public static RequestGetDto mapToRequestGetDto(Request request) {
        return new RequestGetDto(
            request.getReferenceNumber(),
            request.getCategory().name(),
            request.getSubject(),
            request.getDescription(),
            request.getStatus().name()
        );
    }

}

package com.larst.portal.services;

import java.time.Year;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.dto.RequestPatchDto;
import com.larst.portal.dto.RequestPostDto;
import com.larst.portal.enums.RequestCategory;
import com.larst.portal.enums.RequestStatus;
import com.larst.portal.exceptions.InvalidEnumValueException;
import com.larst.portal.exceptions.ResourceNotFoundException;
import com.larst.portal.mapper.Mapper;
import com.larst.portal.models.Request;
import com.larst.portal.models.User;
import com.larst.portal.repositories.RequestRepository;
import com.larst.portal.repositories.UserRepository;

@Service
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    public List<RequestGetDto> getAllRequests() {
        return requestRepository.findAll()
            .stream()
            .map(Mapper::mapToRequestGetDto)
            .toList();
    }

    public RequestGetDto getRequestById(Long requestId) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));
        return Mapper.mapToRequestGetDto(request);
    }

    @Transactional
    public RequestGetDto createRequest(Long userId, RequestPostDto dto) {
        long count = requestRepository.count();
        String referenceNumber = String.format("REQ-%d-%05d", Year.now().getValue(), count + 1);
        User resident = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        RequestCategory category;

        try {
            category = RequestCategory.valueOf(dto.getCategory());
        } catch (IllegalArgumentException e) {
            throw new InvalidEnumValueException("Invalid category value: " + dto.getCategory());
        }

        Request request = new Request(
            referenceNumber,
            resident,
            category,
            dto.getSubject(),
            dto.getDescription()
        );

        return Mapper.mapToRequestGetDto(requestRepository.save(request));
    }

    @Transactional
    public RequestGetDto updateRequest(Long requestId, RequestPatchDto dto) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));
        
        if (dto.getCategory() != null && !dto.getCategory().isBlank()) {
            RequestCategory category;

            try {
                category = RequestCategory.valueOf(dto.getCategory());
            } catch (IllegalArgumentException e) {
                throw new InvalidEnumValueException("Invalid category value: " + dto.getCategory());
            }

            request.setCategory(category);
        }

        if (dto.getSubject() != null && !dto.getSubject().isBlank()) {
            request.setSubject(dto.getSubject());
        }

        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            request.setDescription(dto.getDescription());
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            RequestStatus status;

            try {
                status = RequestStatus.valueOf(dto.getStatus());
            } catch (IllegalArgumentException e) {
                throw new InvalidEnumValueException("Invalid status value: " + dto.getStatus());
            }

            request.setStatus(status);
        }

        if (dto.getPriority() != null) {
            request.setPriority(dto.getPriority().shortValue());
        }

        if (dto.getResolvedAt() != null) {
            request.setResolvedAt(dto.getResolvedAt());
        }

        return Mapper.mapToRequestGetDto(requestRepository.save(request));
    }

    @Transactional
    public void deleteRequest(Long requestId) {
        Request request = requestRepository.findById(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));
        request.setIsDeleted(true);
        requestRepository.save(request);
    }

}

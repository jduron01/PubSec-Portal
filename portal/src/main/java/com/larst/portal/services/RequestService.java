package com.larst.portal.services;

import java.time.Year;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larst.portal.dto.RequestGetDto;
import com.larst.portal.dto.RequestPatchDto;
import com.larst.portal.dto.RequestPostDto;
import com.larst.portal.enums.RequestCategory;
import com.larst.portal.enums.RequestStatus;
import com.larst.portal.enums.UserRole;
import com.larst.portal.exceptions.InvalidEnumValueException;
import com.larst.portal.exceptions.ResourceNotFoundException;
import com.larst.portal.exceptions.UserNotAuthorizedException;
import com.larst.portal.mapper.Mapper;
import com.larst.portal.models.Request;
import com.larst.portal.models.User;
import com.larst.portal.repositories.RequestRepository;

@Service
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    public List<RequestGetDto> getAllRequests() {
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();

        if (currentUser.getRole() == UserRole.RESIDENT) {
            return requestRepository.findByResidentAndIsDeletedFalse(currentUser)
                .stream()
                .map(Mapper::mapToRequestGetDto)
                .toList();
        }

        return requestRepository.findByIsDeletedFalse()
            .stream()
            .map(Mapper::mapToRequestGetDto)
            .toList();
    }

    public RequestGetDto getRequestById(Long requestId) {
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();
        Request request = requestRepository.findByIdAndIsDeletedFalse(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));

        if (currentUser.getRole() == UserRole.RESIDENT && !request.getResident().getId().equals(currentUser.getId())) {
            throw new UserNotAuthorizedException("You are not authorized to view this request");
        }

        return Mapper.mapToRequestGetDto(request);
    }

    @Transactional
    public RequestGetDto createRequest(RequestPostDto dto) {
        long count = requestRepository.count();
        String referenceNumber = String.format("REQ-%d-%05d", Year.now().getValue(), count + 1);
        User resident = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();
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
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication().getPrincipal();
        Request request = requestRepository.findByIdAndIsDeletedFalse(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));

        if (currentUser.getRole() == UserRole.RESIDENT && !request.getResident().getId().equals(currentUser.getId())) {
            throw new UserNotAuthorizedException("You are not authorized to modify this request");
        }
        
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
        User currentUser = (User) SecurityContextHolder.getContext()
            .getAuthentication()
            .getPrincipal();
        Request request = requestRepository.findByIdAndIsDeletedFalse(requestId)
            .orElseThrow(() -> new ResourceNotFoundException("Request not found with ID: " + requestId));

        if (currentUser.getRole() == UserRole.RESIDENT && !request.getResident().getId().equals(currentUser.getId())) {
            throw new UserNotAuthorizedException("You are not authorized to delete this request");
        }

        request.setIsDeleted(true);
        requestRepository.save(request);
    }

}

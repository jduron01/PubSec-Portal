package com.larst.portal.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.larst.portal.models.Request;
import com.larst.portal.models.User;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    public Request findByReferenceNumber(String referenceNumber);

    public List<Request> findByResidentAndIsDeletedFalse(User resident);

    public List<Request> findByIsDeletedFalse();

    public Optional<Request> findByIdAndIsDeletedFalse(Long id);

}

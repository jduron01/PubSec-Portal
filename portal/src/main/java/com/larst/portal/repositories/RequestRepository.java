package com.larst.portal.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.larst.portal.models.Request;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    public Request findByReferenceNumber(String referenceNumber);

}

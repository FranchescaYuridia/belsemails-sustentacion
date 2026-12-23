package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.notFound.SalesAdvisorNotFoundException;
import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import com.belsemerch.mailing.persistence.repository.SalesAdvisorRepository;
import com.belsemerch.mailing.service.dto.SalesAdvisorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesAdvisorService {
    private final SalesAdvisorRepository salesAdvisorRepository;

    @Transactional(readOnly = true)
    public List<SalesAdvisorResponse> getAll() {
        return salesAdvisorRepository.findAll().stream()
                .map(SalesAdvisorService::toResponse)
                .sorted(Comparator.comparing(
                        SalesAdvisorResponse::userName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public SalesAdvisor findById(Integer id) {
        return salesAdvisorRepository.findById(id)
                .orElseThrow(() -> new SalesAdvisorNotFoundException(
                        "Sales advisor doesn't exist, id: " + id
                ));
    }

    @Transactional(readOnly = true)
    public String emailOf(Integer id) {
        return findById(id).getUser().getEmail();
    }

    @Transactional(readOnly = true)
    public SalesAdvisor findByUserEmail(String email) {
        return salesAdvisorRepository.findByUser_EmailIgnoreCase(email)
                .orElseThrow(() -> new SalesAdvisorNotFoundException(
                        "No hay un asesor comercial para esta cuenta."
                ));
    }

    static SalesAdvisorResponse toResponse(SalesAdvisor advisor) {
        return new SalesAdvisorResponse(
                advisor.getSalesAdvisorId(),
                advisor.getUser().getUserName(),
                advisor.getCommercialEmail()
        );
    }
}

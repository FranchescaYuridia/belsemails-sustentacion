package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.service.dto.VariableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VariableService {
    private final VariableRepository variableRepository;

    public List<VariableResponse> getAll() {
        return variableRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VariableResponse toResponse(Variable variable) {
        return new VariableResponse(
                variable.getVariableId(),
                variable.getVariableName()
        );
    }
}

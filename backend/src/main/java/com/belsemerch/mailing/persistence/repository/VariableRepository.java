package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface VariableRepository extends JpaRepository<Variable,Integer> {
    Set<Variable> findAllByVariableNameIn(Set<String> variableNames);
}

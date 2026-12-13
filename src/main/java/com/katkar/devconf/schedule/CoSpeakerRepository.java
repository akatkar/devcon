package com.katkar.devconf.schedule;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Collection;
import java.util.List;

public interface CoSpeakerRepository extends ListCrudRepository<CoSpeaker, Long> {
    List<CoSpeaker> findBySubmissionIdInOrderById(Collection<Long> submissionIds);
}

package com.katkar.devconf.schedule;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface SessionRepository extends ListCrudRepository<Session, Long> {

	List<Session> findByConferenceIdOrderByStartsAt(Long conferenceId);

}
